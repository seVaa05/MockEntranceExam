package rs.ac.bg.fon.backend.services.impl;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import rs.ac.bg.fon.backend.entities.Candidate;
import rs.ac.bg.fon.backend.entities.RegistrationItem;
import rs.ac.bg.fon.backend.entities.Term;
import rs.ac.bg.fon.backend.repository.RegistrationItemRepository;
import rs.ac.bg.fon.backend.services.TermCandidateListPdfService;
import rs.ac.bg.fon.backend.services.pdf.SimplePdfRenderer;

import java.math.BigDecimal;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

@Service
public class TermCandidateListPdfServiceImpl implements TermCandidateListPdfService {
    private static final DateTimeFormatter DATE_TIME_FORMATTER = DateTimeFormatter
            .ofPattern("yyyy-MM-dd HH:mm")
            .withZone(ZoneId.systemDefault());

    private final RegistrationItemRepository registrationItemRepository;
    private final SimplePdfRenderer simplePdfRenderer;

    public TermCandidateListPdfServiceImpl(
            RegistrationItemRepository registrationItemRepository,
            SimplePdfRenderer simplePdfRenderer
    ) {
        this.registrationItemRepository = registrationItemRepository;
        this.simplePdfRenderer = simplePdfRenderer;
    }

    @Override
    @Transactional(readOnly = true)
    public byte[] generate() {
        List<RegistrationItem> registrationItems = registrationItemRepository.findAllActiveWithTermAndCandidate();
        List<String> lines = new ArrayList<>();

        lines.add("CANDIDATE LIST FOR ALL TERMS");
        lines.add("");
        lines.add("Total records: " + registrationItems.size());
        lines.add("");

        if (registrationItems.isEmpty()) {
            lines.add("No candidates registered for any term.");
        } else {
            for (int index = 0; index < registrationItems.size(); index++) {
                RegistrationItem registrationItem = registrationItems.get(index);
                Candidate candidate = registrationItem.getRegistration().getCandidate();
                Term term = registrationItem.getTerm();

                lines.add("Candidate " + (index + 1));
                lines.add("Candidate ID: " + candidate.getId());
                lines.add("Full name: " + candidate.getFirstName() + " " + candidate.getLastName());
                lines.add("Email: " + candidate.getEmail());
                lines.add("Exam: " + term.getExam());
                lines.add("Term date: " + DATE_TIME_FORMATTER.format(term.getStartsAt()));
                lines.add("Location: " + term.getAddress());
                lines.add("Term price: " + formatAmount(term.getPrice()));
                lines.add("");
            }
        }

        return simplePdfRenderer.renderLines(lines, 11);
    }

    private String formatAmount(BigDecimal amount) {
        return amount == null ? "0.00" : amount.toPlainString();
    }
}
