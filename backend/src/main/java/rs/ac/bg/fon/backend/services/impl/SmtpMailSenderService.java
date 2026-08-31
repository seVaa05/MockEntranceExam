package rs.ac.bg.fon.backend.services.impl;

import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;
import org.springframework.mail.MailException;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;
import rs.ac.bg.fon.backend.config.MailDeliveryProperties;
import rs.ac.bg.fon.backend.dto.MailContent;
import rs.ac.bg.fon.backend.entities.Mail;
import rs.ac.bg.fon.backend.exception.MailDeliveryException;
import rs.ac.bg.fon.backend.services.MailSenderService;

@Service
public class SmtpMailSenderService implements MailSenderService {
    private final JavaMailSender mailSender;
    private final MailDeliveryProperties mailDeliveryProperties;

    public SmtpMailSenderService(JavaMailSender mailSender, MailDeliveryProperties mailDeliveryProperties) {
        this.mailSender = mailSender;
        this.mailDeliveryProperties = mailDeliveryProperties;
    }

    @Override
    public void send(Mail mail, MailContent content) {
        try {
            MimeMessage message = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, false);
            helper.setFrom(mail.getSender());
            helper.setTo(mailDeliveryProperties.resolveActualRecipient(mail.getRecipient()));
            helper.setSubject(content.getSubject());
            helper.setText(content.getBody());
            mailSender.send(message);
        } catch (MessagingException | MailException exception) {
            throw new MailDeliveryException(mail.getId(), exception);
        }
    }
}
