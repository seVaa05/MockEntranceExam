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

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class MailServiceImplTest {

    private final MailRepository mailRepository = mock(MailRepository.class);
    private final MailDeliveryProperties mailDeliveryProperties =
            new MailDeliveryProperties("app@example.com", true, "test@example.com");
    private final MailServiceImpl mailService = new MailServiceImpl(mailRepository, mailDeliveryProperties);

    @Test
    void createRegistrationVerificationMailCreatesPendingMail() {
        Registration registration = registration();
        when(mailRepository.save(any(Mail.class))).thenAnswer(invocation -> invocation.getArgument(0));

        Mail mail = mailService.createRegistrationVerificationMail(registration);

        assertEquals("app@example.com", mail.getSender());
        assertEquals("candidate@example.com", mail.getRecipient());
        assertEquals(MailType.REGISTRATION_VERIFICATION, mail.getType());
        assertEquals(MailStatus.PENDING, mail.getStatus());
        assertNotNull(mail.getCreatedAt());
        assertEquals(registration, mail.getRegistration());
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
