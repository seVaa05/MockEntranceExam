package rs.ac.bg.fon.backend.services.impl;

import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import rs.ac.bg.fon.backend.services.MailProcessingService;

@Component
public class MailScheduler {
    private final MailProcessingService mailProcessingService;

    public MailScheduler(MailProcessingService mailProcessingService) {
        this.mailProcessingService = mailProcessingService;
    }

    @Scheduled(cron = "${app.mail.cron}")
    public void sendPendingMails() {
        mailProcessingService.processPendingMails();
    }
}
