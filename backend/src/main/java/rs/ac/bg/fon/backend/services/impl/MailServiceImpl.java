package rs.ac.bg.fon.backend.services.impl;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import rs.ac.bg.fon.backend.config.MailDeliveryProperties;
import rs.ac.bg.fon.backend.entities.Mail;
import rs.ac.bg.fon.backend.entities.Registration;
import rs.ac.bg.fon.backend.enumeration.MailStatus;
import rs.ac.bg.fon.backend.enumeration.MailType;
import rs.ac.bg.fon.backend.exception.MailConfigurationException;
import rs.ac.bg.fon.backend.repository.MailRepository;
import rs.ac.bg.fon.backend.services.MailService;

import java.time.Instant;
import java.util.List;

@Service
public class MailServiceImpl implements MailService {
    private final MailRepository mailRepository;
    private final MailDeliveryProperties mailDeliveryProperties;

    public MailServiceImpl(MailRepository mailRepository, MailDeliveryProperties mailDeliveryProperties) {
        this.mailRepository = mailRepository;
        this.mailDeliveryProperties = mailDeliveryProperties;
    }

    @Override
    @Transactional
    public Mail createRegistrationVerificationMail(Registration registration) {
        return createMailIfMissing(registration, MailType.REGISTRATION_VERIFICATION);
    }

    @Override
    @Transactional
    public Mail createPaymentConfirmedMail(Registration registration) {
        return createMailIfMissing(registration, MailType.PAYMENT_CONFIRMED);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Mail> findPendingMails() {
        return mailRepository.findByStatusWithRegistration(MailStatus.PENDING);
    }

    @Override
    @Transactional
    public void markAsSent(Mail mail, Instant sentAt) {
        mail.setStatus(MailStatus.SENT);
        mail.setSentAt(sentAt);
        mailRepository.save(mail);
    }

    @Override
    @Transactional
    public void markAsFailed(Mail mail) {
        mail.setStatus(MailStatus.FAILED);
        mail.setSentAt(null);
        mailRepository.save(mail);
    }

    private Mail createMailIfMissing(Registration registration, MailType type) {
        validateRegistration(registration);
        return mailRepository.findByRegistrationIdAndType(registration.getId(), type)
                .orElseGet(() -> createMail(registration, type));
    }

    private Mail createMail(Registration registration, MailType type) {
        String sender = mailDeliveryProperties.getFrom();

        if (sender == null || sender.isBlank()) {
            throw new MailConfigurationException("app.mail.from is required.");
        }

        Mail mail = new Mail(
                null,
                sender,
                registration.getCandidate().getEmail(),
                type,
                MailStatus.PENDING,
                Instant.now(),
                null,
                registration
        );

        return mailRepository.save(mail);
    }

    private void validateRegistration(Registration registration) {
        if (registration == null || registration.getCandidate() == null
                || registration.getCandidate().getEmail() == null
                || registration.getCandidate().getEmail().isBlank()) {
            throw new IllegalArgumentException("Registration with candidate email is required for mail creation.");
        }

        if (registration.getId() == null) {
            throw new IllegalArgumentException("Registration id is required for mail creation.");
        }
    }
}
