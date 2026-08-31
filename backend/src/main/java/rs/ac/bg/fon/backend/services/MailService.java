package rs.ac.bg.fon.backend.services;

import rs.ac.bg.fon.backend.entities.Mail;
import rs.ac.bg.fon.backend.entities.Registration;

import java.time.Instant;
import java.util.List;

public interface MailService {
    Mail createRegistrationVerificationMail(Registration registration);

    Mail createPaymentConfirmedMail(Registration registration);

    List<Mail> findPendingMails();

    void markAsSent(Mail mail, Instant sentAt);

    void markAsFailed(Mail mail);
}
