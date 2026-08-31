package rs.ac.bg.fon.backend.services.impl;

import org.junit.jupiter.api.Test;
import rs.ac.bg.fon.backend.dto.MailContent;
import rs.ac.bg.fon.backend.entities.Candidate;
import rs.ac.bg.fon.backend.entities.Mail;
import rs.ac.bg.fon.backend.entities.Payment;
import rs.ac.bg.fon.backend.entities.Registration;
import rs.ac.bg.fon.backend.enumeration.MailStatus;
import rs.ac.bg.fon.backend.enumeration.MailType;
import rs.ac.bg.fon.backend.enumeration.PaymentProviderType;
import rs.ac.bg.fon.backend.enumeration.PaymentStatus;
import rs.ac.bg.fon.backend.enumeration.RegistrationStatus;
import rs.ac.bg.fon.backend.exception.MailDeliveryException;
import rs.ac.bg.fon.backend.repository.PaymentRepository;
import rs.ac.bg.fon.backend.services.MailContentFactory;
import rs.ac.bg.fon.backend.services.MailSenderService;
import rs.ac.bg.fon.backend.services.MailService;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class MailProcessingServiceImplTest {

    private final MailService mailService = mock(MailService.class);
    private final MailContentFactory mailContentFactory = mock(MailContentFactory.class);
    private final MailSenderService mailSenderService = mock(MailSenderService.class);
    private final MailProcessingServiceImpl mailProcessingService =
            new MailProcessingServiceImpl(mailService, mailContentFactory, mailSenderService);

    @Test
    void processPendingMailsMarksSuccessfulMailAsSentAndFailedMailAsFailed() {
        Mail successfulMail = mail(1L);
        Mail failedMail = mail(2L);
        MailContent content = new MailContent("Subject", "Body");

        when(mailService.findPendingMails()).thenReturn(List.of(successfulMail, failedMail));
        when(mailContentFactory.createContent(successfulMail)).thenReturn(content);
        when(mailContentFactory.createContent(failedMail)).thenReturn(content);
        doThrow(new MailDeliveryException(2L, new RuntimeException("SMTP failed")))
                .when(mailSenderService).send(eq(failedMail), eq(content));

        mailProcessingService.processPendingMails();

        verify(mailService).markAsSent(eq(successfulMail), any(Instant.class));
        verify(mailService).markAsFailed(failedMail);
    }

    @Test
    void processPendingMailsProcessesPaymentConfirmedMail() {
        Payment payment = completedPayPalPayment();
        Mail paymentConfirmedMail = paymentConfirmedMail(3L, payment.getRegistration());
        PaymentRepository paymentRepository = mock(PaymentRepository.class);
        MailProcessingServiceImpl processingService = new MailProcessingServiceImpl(
                mailService,
                new MailContentFactoryImpl(paymentRepository),
                mailSenderService
        );

        when(mailService.findPendingMails()).thenReturn(List.of(paymentConfirmedMail));
        when(paymentRepository.findByRegistrationId(payment.getRegistration().getId())).thenReturn(Optional.of(payment));

        processingService.processPendingMails();

        verify(mailSenderService).send(eq(paymentConfirmedMail), any(MailContent.class));
        verify(mailService).markAsSent(eq(paymentConfirmedMail), any(Instant.class));
    }

    @Test
    void processPendingMailsMarksFailedPaymentConfirmedMailAsFailedWithoutChangingPayment() {
        Payment payment = completedPayPalPayment();
        Mail paymentConfirmedMail = paymentConfirmedMail(4L, payment.getRegistration());
        PaymentRepository paymentRepository = mock(PaymentRepository.class);
        MailProcessingServiceImpl processingService = new MailProcessingServiceImpl(
                mailService,
                new MailContentFactoryImpl(paymentRepository),
                mailSenderService
        );

        when(mailService.findPendingMails()).thenReturn(List.of(paymentConfirmedMail));
        when(paymentRepository.findByRegistrationId(payment.getRegistration().getId())).thenReturn(Optional.of(payment));
        doThrow(new MailDeliveryException(paymentConfirmedMail.getId(), new RuntimeException("SMTP failed")))
                .when(mailSenderService).send(eq(paymentConfirmedMail), any(MailContent.class));

        processingService.processPendingMails();

        assertEquals(PaymentStatus.COMPLETED, payment.getPaymentStatus());
        assertEquals(RegistrationStatus.PAID, payment.getRegistration().getStatus());
        verify(mailService).markAsFailed(paymentConfirmedMail);
    }

    private Mail mail(Long id) {
        Mail mail = new Mail();
        mail.setId(id);
        return mail;
    }

    private Mail paymentConfirmedMail(Long id, Registration registration) {
        return new Mail(
                id,
                "app@example.com",
                "candidate@example.com",
                MailType.PAYMENT_CONFIRMED,
                MailStatus.PENDING,
                Instant.now(),
                null,
                registration
        );
    }

    private Payment completedPayPalPayment() {
        Registration registration = registration();
        return new Payment(
                7L,
                registration,
                null,
                new BigDecimal("100.00"),
                "USD",
                PaymentStatus.COMPLETED,
                PaymentProviderType.PAYPAL_SANDBOX,
                "ORDER-1",
                "CAPTURE-1",
                registration.getCancellationDate(),
                Instant.now(),
                Instant.now()
        );
    }

    private Registration registration() {
        Candidate candidate = new Candidate(
                1L,
                "Ana",
                "Anic",
                "candidate@example.com",
                "password",
                "0101000710006",
                "060000000",
                "Address"
        );
        return new Registration(
                10L,
                candidate,
                Instant.now(),
                new BigDecimal("100.00"),
                RegistrationStatus.PAID,
                Instant.now().plusSeconds(3600),
                true
        );
    }
}
