package rs.ac.bg.fon.backend.services.impl;

import org.springframework.stereotype.Service;
import rs.ac.bg.fon.backend.dto.MailContent;
import rs.ac.bg.fon.backend.entities.Candidate;
import rs.ac.bg.fon.backend.entities.Mail;
import rs.ac.bg.fon.backend.entities.Payment;
import rs.ac.bg.fon.backend.entities.Registration;
import rs.ac.bg.fon.backend.repository.PaymentRepository;
import rs.ac.bg.fon.backend.services.MailContentFactory;

import java.math.BigDecimal;
import java.util.Optional;

@Service
public class MailContentFactoryImpl implements MailContentFactory {
    private final PaymentRepository paymentRepository;

    public MailContentFactoryImpl(PaymentRepository paymentRepository) {
        this.paymentRepository = paymentRepository;
    }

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
        Optional<Payment> payment = findPayment(registration);
        String paypalOrderLine = payment
                .map(Payment::getPaypalOrderId)
                .filter(paypalOrderId -> !paypalOrderId.isBlank())
                .map(paypalOrderId -> "\nPayPal order ID: " + paypalOrderId)
                .orElse("");

        String body = """
                Poštovani %s,

                Vaša uplata za prijavu na probni prijemni ispit je uspešno evidentirana.

                Broj prijave: %s
                Iznos: %s
                Status: UPLAĆENO%s

                Hvala Vam na prijavi.

                Mock Entrance Exam
                """.formatted(
                formatCandidateName(candidate),
                registration.getId(),
                formatPaymentAmount(registration, payment),
                paypalOrderLine
        );

        return new MailContent("Uspešna uplata - Mock Entrance Exam", body);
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

    private Optional<Payment> findPayment(Registration registration) {
        if (registration.getId() == null) {
            return Optional.empty();
        }
        return paymentRepository.findByRegistrationId(registration.getId());
    }

    private String formatPaymentAmount(Registration registration, Optional<Payment> payment) {
        BigDecimal amount = payment
                .map(Payment::getAmount)
                .orElse(registration.getTotalCost());
        String currency = payment
                .map(Payment::getCurrency)
                .filter(value -> !value.isBlank())
                .orElse(null);

        String formattedAmount = amount == null ? "Nije dostupno" : amount.toPlainString();
        return currency == null ? formattedAmount : formattedAmount + " " + currency;
    }
}
