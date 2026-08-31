package rs.ac.bg.fon.backend.services.impl;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import rs.ac.bg.fon.backend.dto.MailContent;
import rs.ac.bg.fon.backend.entities.Mail;
import rs.ac.bg.fon.backend.services.MailContentFactory;
import rs.ac.bg.fon.backend.services.MailProcessingService;
import rs.ac.bg.fon.backend.services.MailSenderService;
import rs.ac.bg.fon.backend.services.MailService;

import java.time.Instant;
import java.util.List;

@Service
public class MailProcessingServiceImpl implements MailProcessingService {
    private static final Logger LOGGER = LoggerFactory.getLogger(MailProcessingServiceImpl.class);

    private final MailService mailService;
    private final MailContentFactory mailContentFactory;
    private final MailSenderService mailSenderService;

    public MailProcessingServiceImpl(
            MailService mailService,
            MailContentFactory mailContentFactory,
            MailSenderService mailSenderService
    ) {
        this.mailService = mailService;
        this.mailContentFactory = mailContentFactory;
        this.mailSenderService = mailSenderService;
    }

    @Override
    public void processPendingMails() {
        List<Mail> pendingMails = mailService.findPendingMails();

        if (pendingMails.isEmpty()) {
            return;
        }

        LOGGER.info("Processing {} pending mail(s).", pendingMails.size());

        for (Mail mail : pendingMails) {
            processMail(mail);
        }
    }

    private void processMail(Mail mail) {
        try {
            MailContent content = mailContentFactory.createContent(mail);
            mailSenderService.send(mail, content);
            mailService.markAsSent(mail, Instant.now());
            LOGGER.info("Mail {} sent successfully.", mail.getId());
        } catch (Exception exception) {
            LOGGER.warn("Mail {} could not be sent.", mail.getId(), exception);
            markAsFailed(mail);
        }
    }

    private void markAsFailed(Mail mail) {
        try {
            mailService.markAsFailed(mail);
        } catch (Exception exception) {
            LOGGER.error("Mail {} failed and its status could not be updated.", mail.getId(), exception);
        }
    }
}
