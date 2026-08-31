package rs.ac.bg.fon.backend.services.impl;

import jakarta.mail.Message;
import jakarta.mail.Session;
import jakarta.mail.internet.InternetAddress;
import jakarta.mail.internet.MimeMessage;
import org.junit.jupiter.api.Test;
import org.springframework.mail.javamail.JavaMailSender;
import rs.ac.bg.fon.backend.config.MailDeliveryProperties;
import rs.ac.bg.fon.backend.dto.MailContent;
import rs.ac.bg.fon.backend.entities.Mail;
import rs.ac.bg.fon.backend.enumeration.MailStatus;
import rs.ac.bg.fon.backend.enumeration.MailType;

import java.util.Properties;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class SmtpMailSenderServiceTest {

    @Test
    void sendUsesConfiguredTestRecipientWhenTestModeIsEnabled() throws Exception {
        JavaMailSender javaMailSender = mock(JavaMailSender.class);
        MimeMessage mimeMessage = new MimeMessage(Session.getInstance(new Properties()));
        MailDeliveryProperties mailDeliveryProperties =
                new MailDeliveryProperties("app@example.com", true, "test-recipient@example.com");
        SmtpMailSenderService smtpMailSenderService =
                new SmtpMailSenderService(javaMailSender, mailDeliveryProperties);

        when(javaMailSender.createMimeMessage()).thenReturn(mimeMessage);

        Mail mail = new Mail(
                1L,
                "app@example.com",
                "logical-recipient@example.com",
                MailType.REGISTRATION_VERIFICATION,
                MailStatus.PENDING,
                null,
                null,
                null
        );
        MailContent content = new MailContent("Subject", "Original recipient: logical-recipient@example.com");

        smtpMailSenderService.send(mail, content);

        InternetAddress recipient = (InternetAddress) mimeMessage.getRecipients(Message.RecipientType.TO)[0];
        assertEquals("test-recipient@example.com", recipient.getAddress());
        verify(javaMailSender).send(mimeMessage);
    }
}
