package rs.ac.bg.fon.backend.services.impl;

import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.mail.MailException;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;
import rs.ac.bg.fon.backend.entities.Payment;
import rs.ac.bg.fon.backend.exception.PaymentSlipDeliveryException;
import rs.ac.bg.fon.backend.services.PaymentSlipEmailService;

@Service
public class PaymentSlipEmailServiceImpl implements PaymentSlipEmailService {
    private final JavaMailSender mailSender;
    private final String from;

    public PaymentSlipEmailServiceImpl(
            JavaMailSender mailSender,
            @Value("${app.mail.from}") String from
    ) {
        this.mailSender = mailSender;
        this.from = from;
    }

    @Override
    public void sendPaymentSlip(Payment payment, byte[] pdf) {
        try {
            MimeMessage message = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, true);
            helper.setFrom(from);
            helper.setTo(payment.getRegistration().getCandidate().getEmail());
            helper.setSubject("Payment slip for registration #" + payment.getRegistration().getId());
            helper.setText("""
                    Dear candidate,

                    Your payment slip is attached to this email.

                    Kind regards,
                    Mock Entrance Exam
                    """);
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
