package rs.ac.bg.fon.backend.services;

import rs.ac.bg.fon.backend.enumeration.MailType;

public interface MailService {
    void queueVerificationEmail(Long userId, String recipient, String token);
    void queuePaymentSlipEmail(Long registrationId, String recipient);
}
