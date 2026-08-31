package rs.ac.bg.fon.backend.services.impl;

import org.junit.jupiter.api.Test;
import rs.ac.bg.fon.backend.config.MailDeliveryProperties;
import rs.ac.bg.fon.backend.entities.Candidate;
import rs.ac.bg.fon.backend.entities.Mail;
import rs.ac.bg.fon.backend.entities.Registration;
import rs.ac.bg.fon.backend.enumeration.MailStatus;
import rs.ac.bg.fon.backend.enumeration.MailType;
import rs.ac.bg.fon.backend.enumeration.RegistrationStatus;
import rs.ac.bg.fon.backend.repository.MailRepository;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class MailServiceImplTest {

    private final MailRepository mailRepository = mock(MailRepository.class);
    private final MailDeliveryProperties mailDeliveryProperties =
            new MailDeliveryProperties("app@example.com", true, "test@example.com");
    private final MailServiceImpl mailService = new MailServiceImpl(mailRepository, mailDeliveryProperties);

    @Test
    void createRegistrationVerificationMailCreatesPendingMail() {
        Registration registration = registration();
        when(mailRepository.findByRegistrationIdAndType(registration.getId(), MailType.REGISTRATION_VERIFICATION))
                .thenReturn(Optional.empty());
        when(mailRepository.save(any(Mail.class))).thenAnswer(invocation -> invocation.getArgument(0));

        Mail mail = mailService.createRegistrationVerificationMail(registration);

        assertEquals("app@example.com", mail.getSender());
        assertEquals("candidate@example.com", mail.getRecipient());
        assertEquals(MailType.REGISTRATION_VERIFICATION, mail.getType());
        assertEquals(MailStatus.PENDING, mail.getStatus());
        assertNotNull(mail.getCreatedAt());
        assertEquals(registration, mail.getRegistration());
    }

    @Test
    void createPaymentConfirmedMailCreatesPendingMail() {
        Registration registration = registration();
        when(mailRepository.findByRegistrationIdAndType(registration.getId(), MailType.PAYMENT_CONFIRMED))
                .thenReturn(Optional.empty());
        when(mailRepository.save(any(Mail.class))).thenAnswer(invocation -> invocation.getArgument(0));

        Mail mail = mailService.createPaymentConfirmedMail(registration);

        assertEquals("app@example.com", mail.getSender());
        assertEquals("candidate@example.com", mail.getRecipient());
        assertEquals(MailType.PAYMENT_CONFIRMED, mail.getType());
        assertEquals(MailStatus.PENDING, mail.getStatus());
        assertNotNull(mail.getCreatedAt());
        assertEquals(registration, mail.getRegistration());
    }

    @Test
    void createPaymentConfirmedMailReturnsExistingMailWhenAlreadyCreated() {
        Registration registration = registration();
        Mail existingMail = new Mail(
                5L,
                "app@example.com",
                "candidate@example.com",
                MailType.PAYMENT_CONFIRMED,
                MailStatus.PENDING,
                Instant.now(),
                null,
                registration
        );
        when(mailRepository.findByRegistrationIdAndType(registration.getId(), MailType.PAYMENT_CONFIRMED))
                .thenReturn(Optional.of(existingMail));

        Mail mail = mailService.createPaymentConfirmedMail(registration);

        assertEquals(existingMail, mail);
        verify(mailRepository, never()).save(any(Mail.class));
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
                RegistrationStatus.WAITING_FOR_PAYMENT,
                Instant.now().plusSeconds(3600),
                true
        );
    }
}
