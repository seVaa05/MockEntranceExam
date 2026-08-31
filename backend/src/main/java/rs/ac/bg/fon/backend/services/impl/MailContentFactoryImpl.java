package rs.ac.bg.fon.backend.services.impl;

import org.springframework.stereotype.Service;
import rs.ac.bg.fon.backend.dto.MailContent;
import rs.ac.bg.fon.backend.entities.Candidate;
import rs.ac.bg.fon.backend.entities.Mail;
import rs.ac.bg.fon.backend.entities.Registration;
import rs.ac.bg.fon.backend.services.MailContentFactory;

@Service
public class MailContentFactoryImpl implements MailContentFactory {

    @Override
    public MailContent createContent(Mail mail) {
        return switch (mail.getType()) {
            case REGISTRATION_VERIFICATION -> createRegistrationVerificationContent(mail);
            case PAYMENT_CONFIRMED -> createPaymentConfirmedContent(mail);
        };
    }

    private MailContent createRegistrationVerificationContent(Mail mail) {
        Registration registration = requireRegistration(mail);
        Candidate candidate = registration.getCandidate();
        String candidateName = formatCandidateName(candidate);

        String body = """
                Hello %s,

                Your registration for the Mock Entrance Exam has been successfully created.

                Registration ID: %s
                Status: %s

                Original recipient: %s

                This is an automatically generated message.
                """.formatted(candidateName, registration.getId(), registration.getStatus(), mail.getRecipient());

        return new MailContent("Mock Entrance Exam - Registration confirmation", body);
    }

    private MailContent createPaymentConfirmedContent(Mail mail) {
        Registration registration = requireRegistration(mail);
        Candidate candidate = registration.getCandidate();
        String candidateName = formatCandidateName(candidate);

        String body = """
                Hello %s,

                Your PayPal Sandbox payment for the Mock Entrance Exam has been confirmed.

                Registration ID: %s
                Status: %s
                Amount: %s

                Original recipient: %s

                This is an automatically generated message.
                """.formatted(
                candidateName,
                registration.getId(),
                registration.getStatus(),
                registration.getTotalCost(),
                mail.getRecipient()
        );

        return new MailContent("Mock Entrance Exam - Payment confirmation", body);
    }

    private Registration requireRegistration(Mail mail) {
        if (mail.getRegistration() == null) {
            throw new IllegalArgumentException("Registration is required for mail type " + mail.getType() + ".");
        }
        return mail.getRegistration();
    }

    private String formatCandidateName(Candidate candidate) {
        String fullName = String.join(" ",
                candidate.getFirstName() == null ? "" : candidate.getFirstName(),
                candidate.getLastName() == null ? "" : candidate.getLastName()
        ).trim();
        return fullName.isBlank() ? "candidate" : fullName;
    }
}
