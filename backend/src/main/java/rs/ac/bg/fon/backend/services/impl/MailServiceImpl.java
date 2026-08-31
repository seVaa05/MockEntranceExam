package rs.ac.bg.fon.backend.services.impl;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import rs.ac.bg.fon.backend.entities.EmailVerificationToken;
import rs.ac.bg.fon.backend.entities.Mail;
import rs.ac.bg.fon.backend.enumeration.MailStatus;
import rs.ac.bg.fon.backend.enumeration.MailType;
import rs.ac.bg.fon.backend.repository.MailRepository;
import rs.ac.bg.fon.backend.services.MailService;

import java.time.Instant;

@Service
public class MailServiceImpl implements MailService {

    private final MailRepository mailRepository;
    private final String from;

    public MailServiceImpl(MailRepository mailRepository, @Value("${app.mail.from}") String from) {
        this.mailRepository = mailRepository;
        this.from = from;
    }

    @Override
    @Transactional
    public void queueVerificationEmail(Long userId, String recipient, String token) {
        Mail mail = new Mail();
        mail.setSender(from);
        mail.setRecipient(recipient);
        mail.setType(MailType.EMAIL_VERIFICATION);
        mail.setStatus(MailStatus.PENDING);
        mail.setCreatedAt(Instant.now());
        // link token association is set by caller after token entity is created; we accept token string as placeholder
        // The EmailVerificationService will set the emailVerificationToken relationship when both saved.
        mailRepository.save(mail);
    }

    @Override
    @Transactional
    public void queuePaymentSlipEmail(Long registrationId, String recipient) {
        Mail mail = new Mail();
        mail.setSender(from);
        mail.setRecipient(recipient);
        mail.setType(MailType.PAYMENT_SLIP);
        mail.setStatus(MailStatus.PENDING);
        mail.setCreatedAt(Instant.now());
        mail.setRegistrationId(registrationId);
        mailRepository.save(mail);
    }
}
