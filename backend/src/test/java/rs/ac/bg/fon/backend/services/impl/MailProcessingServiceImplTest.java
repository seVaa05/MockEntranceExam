package rs.ac.bg.fon.backend.services.impl;

import org.junit.jupiter.api.Test;
import rs.ac.bg.fon.backend.dto.MailContent;
import rs.ac.bg.fon.backend.entities.Mail;
import rs.ac.bg.fon.backend.exception.MailDeliveryException;
import rs.ac.bg.fon.backend.services.MailContentFactory;
import rs.ac.bg.fon.backend.services.MailSenderService;
import rs.ac.bg.fon.backend.services.MailService;

import java.time.Instant;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class MailProcessingServiceImplTest {

    private final MailService mailService = mock(MailService.class);
    private final MailContentFactory mailContentFactory = mock(MailContentFactory.class);
    private final MailSenderService mailSenderService = mock(MailSenderService.class);
    private final MailProcessingServiceImpl mailProcessingService =
            new MailProcessingServiceImpl(mailService, mailContentFactory, mailSenderService);

    @Test
    void processPendingMailsMarksSuccessfulMailAsSentAndFailedMailAsFailed() {
        Mail successfulMail = mail(1L);
        Mail failedMail = mail(2L);
        MailContent content = new MailContent("Subject", "Body");

        when(mailService.findPendingMails()).thenReturn(List.of(successfulMail, failedMail));
        when(mailContentFactory.createContent(successfulMail)).thenReturn(content);
        when(mailContentFactory.createContent(failedMail)).thenReturn(content);
        doThrow(new MailDeliveryException(2L, new RuntimeException("SMTP failed")))
                .when(mailSenderService).send(eq(failedMail), eq(content));

        mailProcessingService.processPendingMails();

        verify(mailService).markAsSent(eq(successfulMail), any(Instant.class));
        verify(mailService).markAsFailed(failedMail);
    }

    private Mail mail(Long id) {
        Mail mail = new Mail();
        mail.setId(id);
        return mail;
    }
}
