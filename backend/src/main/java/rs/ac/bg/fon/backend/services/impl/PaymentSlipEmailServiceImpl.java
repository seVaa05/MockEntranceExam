package rs.ac.bg.fon.backend.services.impl;

import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.mail.MailException;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;
import rs.ac.bg.fon.backend.config.MailDeliveryProperties;
import rs.ac.bg.fon.backend.entities.Payment;
import rs.ac.bg.fon.backend.exception.PaymentSlipDeliveryException;
import rs.ac.bg.fon.backend.services.PaymentSlipEmailService;

@Service
public class PaymentSlipEmailServiceImpl implements PaymentSlipEmailService {
    private final JavaMailSender mailSender;
    private final MailDeliveryProperties mailDeliveryProperties;

    public PaymentSlipEmailServiceImpl(
            JavaMailSender mailSender,
            MailDeliveryProperties mailDeliveryProperties
    ) {
        this.mailSender = mailSender;
        this.mailDeliveryProperties = mailDeliveryProperties;
    }

    @Override
    public void sendPaymentSlip(Payment payment, byte[] pdf) {
        try {
            String logicalRecipient = payment.getRegistration().getCandidate().getEmail();
            MimeMessage message = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, true);
            helper.setFrom(mailDeliveryProperties.getFrom());
            helper.setTo(mailDeliveryProperties.resolveActualRecipient(logicalRecipient));
            helper.setSubject("Payment slip for registration #" + payment.getRegistration().getId());
            helper.setText("""
                    Dear candidate,

                    Your payment slip is attached to this email.

                    Original recipient: %s

                    Kind regards,
                    Mock Entrance Exam
                    """.formatted(logicalRecipient));
            helper.addAttachment(
                    "payment-slip-registration-" + payment.getRegistration().getId() + ".pdf",
                    new ByteArrayResource(pdf),
                    "application/pdf"
            );
            mailSender.send(message);
        } catch (MessagingException | MailException exception) {
            throw new PaymentSlipDeliveryException(payment.getRegistration().getId(), exception);
        }
    }
}
