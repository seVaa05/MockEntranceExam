package rs.ac.bg.fon.backend.services;

import rs.ac.bg.fon.backend.dto.MailContent;
import rs.ac.bg.fon.backend.entities.Mail;

public interface MailSenderService {
    void send(Mail mail, MailContent content);
}
