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
import rs.ac.bg.fon.backend.repository.PaymentRepository;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class MailContentFactoryImplTest {

    private final PaymentRepository paymentRepository = mock(PaymentRepository.class);
    private final MailContentFactoryImpl mailContentFactory = new MailContentFactoryImpl(paymentRepository);

    @Test
    void createContentCreatesSerbianPaymentConfirmedContentWithPaymentDetails() {
        Registration registration = registration();
        Payment payment = completedPayPalPayment(registration);
        Mail mail = paymentConfirmedMail(registration);

        when(paymentRepository.findByRegistrationId(registration.getId())).thenReturn(Optional.of(payment));

        MailContent content = mailContentFactory.createContent(mail);

        assertEquals("Uspešna uplata - Mock Entrance Exam", content.getSubject());
        assertTrue(content.getBody().contains("Poštovani Ana Anic,"));
        assertTrue(content.getBody().contains("Broj prijave: 10"));
        assertTrue(content.getBody().contains("Iznos: 100.00 USD"));
        assertTrue(content.getBody().contains("Status: UPLAĆENO"));
        assertTrue(content.getBody().contains("PayPal order ID: ORDER-1"));
    }

    private Mail paymentConfirmedMail(Registration registration) {
        return new Mail(
                1L,
                "app@example.com",
                "candidate@example.com",
                MailType.PAYMENT_CONFIRMED,
                MailStatus.PENDING,
                Instant.now(),
                null,
                registration
        );
    }

    private Payment completedPayPalPayment(Registration registration) {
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
