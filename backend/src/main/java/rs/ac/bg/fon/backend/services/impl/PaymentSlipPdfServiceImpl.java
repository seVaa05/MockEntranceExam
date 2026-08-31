package rs.ac.bg.fon.backend.services.impl;

import org.springframework.stereotype.Service;
import rs.ac.bg.fon.backend.entities.Payment;
import rs.ac.bg.fon.backend.entities.Registration;
import rs.ac.bg.fon.backend.entities.RegistrationItem;
import rs.ac.bg.fon.backend.entities.Term;
import rs.ac.bg.fon.backend.services.PaymentSlipPdfService;
import rs.ac.bg.fon.backend.services.pdf.SimplePdfRenderer;

import java.math.BigDecimal;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

@Service
public class PaymentSlipPdfServiceImpl  implements PaymentSlipPdfService {
    private static final DateTimeFormatter DATE_TIME_FORMATTER = DateTimeFormatter
            .ofPattern("yyyy-MM-dd HH:mm")
            .withZone(ZoneId.systemDefault());

    private final SimplePdfRenderer simplePdfRenderer;

    public PaymentSlipPdfServiceImpl(SimplePdfRenderer simplePdfRenderer) {
        this.simplePdfRenderer = simplePdfRenderer;
    }

    @Override
    public byte[] generate(Payment payment, List<RegistrationItem> registrationItems) {
        Registration registration = payment.getRegistration();
        List<String> lines = new ArrayList<>();

        lines.add("PAYMENT SLIP");
        lines.add("");
        lines.add("Registration ID: " + registration.getId());
        lines.add("Candidate: " + registration.getCandidate().getFirstName() + " "
                + registration.getCandidate().getLastName());
        lines.add("Candidate email: " + registration.getCandidate().getEmail());
        lines.add("Amount: " + formatAmount(payment.getAmount()));
        lines.add("Payment deadline: " + DATE_TIME_FORMATTER.format(payment.getDeadline()));
        lines.add("Recorded at: " + DATE_TIME_FORMATTER.format(payment.getRecordedAt()));
        lines.add("");
        lines.add("Terms:");

        if (registrationItems.isEmpty()) {
            lines.add("- No registration items found.");
        } else {
            for (RegistrationItem registrationItem : registrationItems) {
                Term term = registrationItem.getTerm();
                lines.add("- Term #" + term.getId()
                        + ", exam: " + term.getExam()
                        + ", starts at: " + DATE_TIME_FORMATTER.format(term.getStartsAt())
                        + ", address: " + term.getAddress()
                        + ", price: " + formatAmount(registrationItem.getPrice()));
            }
        }

        return simplePdfRenderer.renderLines(lines, 12);
    }

    private String formatAmount(BigDecimal amount) {
        return amount == null ? "0.00" : amount.toPlainString();
    }
}
