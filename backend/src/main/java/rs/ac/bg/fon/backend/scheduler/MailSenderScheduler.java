package rs.ac.bg.fon.backend.scheduler;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import rs.ac.bg.fon.backend.entities.Mail;
import rs.ac.bg.fon.backend.entities.Payment;
import rs.ac.bg.fon.backend.enumeration.MailStatus;
import rs.ac.bg.fon.backend.enumeration.MailType;
import rs.ac.bg.fon.backend.repository.MailRepository;
import rs.ac.bg.fon.backend.repository.PaymentRepository;
import rs.ac.bg.fon.backend.repository.RegistrationItemRepository;
import rs.ac.bg.fon.backend.services.PaymentSlipPdfService;

import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;
import java.time.Instant;
import java.util.List;

@Component
public class MailSenderScheduler {

    private final MailRepository mailRepository;
    private final JavaMailSender mailSender;
    private final String overrideRecipient;
    private final String from;
    private final PaymentRepository paymentRepository;
    private final RegistrationItemRepository registrationItemRepository;
    private final PaymentSlipPdfService paymentSlipPdfService;

    public MailSenderScheduler(
            MailRepository mailRepository,
            JavaMailSender mailSender,
            @Value("${APP_MAIL_OVERRIDE_RECIPIENT:}") String overrideRecipient,
            @Value("${app.mail.from}") String from,
            PaymentRepository paymentRepository,
            RegistrationItemRepository registrationItemRepository,
            PaymentSlipPdfService paymentSlipPdfService
    ) {
        this.mailRepository = mailRepository;
        this.mailSender = mailSender;
        this.overrideRecipient = overrideRecipient == null ? "" : overrideRecipient.trim();
        this.from = from;
        this.paymentRepository = paymentRepository;
        this.registrationItemRepository = registrationItemRepository;
        this.paymentSlipPdfService = paymentSlipPdfService;
    }

    @Scheduled(fixedDelayString = "${app.mail.sender-fixed-delay-ms:30000}")
    public void sendPendingMails() {
        List<Mail> pending = mailRepository.findTop20ByStatusOrderByCreatedAt(MailStatus.PENDING);
        for (Mail mail : pending) {
            // try to atomically claim
            int updated = mailRepository.updateStatusIfEquals(mail.getId(), MailStatus.PENDING, MailStatus.SENDING);
            if (updated != 1) continue; // already claimed

            try {
                sendMail(mail);
                mail.setStatus(MailStatus.SENT);
                mail.setSentAt(Instant.now());
                mailRepository.save(mail);
            } catch (Exception ex) {
                mail.setStatus(MailStatus.FAILED);
                mailRepository.save(mail);
            }
        }
    }

    private void sendMail(Mail mail) throws MessagingException {
        String physicalRecipient = overrideRecipient.isEmpty() ? mail.getRecipient() : overrideRecipient;

        MimeMessage message = mailSender.createMimeMessage();
        MimeMessageHelper helper = new MimeMessageHelper(message, true);
        helper.setFrom(from);
        helper.setTo(physicalRecipient);

        if (mail.getType() == MailType.EMAIL_VERIFICATION) {
            String token = mail.getEmailVerificationToken().getToken();
            String verifyLink = "http://localhost:8080/api/auth/verify-email?token=" + token;
            helper.setSubject("Verify your email address");
            helper.setText("Dear candidate,\n\nPlease verify your email by clicking the link: " + verifyLink + "\n\nKind regards,\nMock Entrance Exam");
            mailSender.send(message);

        } else if (mail.getType() == MailType.PAYMENT_SLIP) {
            // try to find payment and attach PDF
            if (mail.getRegistrationId() == null) return;
            Payment payment = paymentRepository.findByRegistrationId(mail.getRegistrationId()).orElse(null);
            if (payment == null) return;
            var items = registrationItemRepository.findByRegistrationId(payment.getRegistration().getId());
            byte[] pdf = paymentSlipPdfService.generate(payment, items);
            helper.setSubject("Payment slip for registration #" + payment.getRegistration().getId());
            helper.setText("Dear candidate,\n\nYour payment slip is attached to this email.\n\nKind regards,\nMock Entrance Exam");
            helper.addAttachment("payment-slip-registration-" + payment.getRegistration().getId() + ".pdf", new org.springframework.core.io.ByteArrayResource(pdf));
            mailSender.send(message);
        }
    }
}
