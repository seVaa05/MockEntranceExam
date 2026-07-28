package rs.ac.bg.fon.backend.dto;

import lombok.Getter;
import lombok.Setter;
import rs.ac.bg.fon.backend.enumeration.Exam;

import java.io.Serializable;
import java.time.Instant;

@Getter
@Setter
public class TermCandidateCountDto implements Serializable {
    private static final long serialVersionUID = 1L;

    private Long termId;
    private Instant startsAt;
    private String address;
    private Exam exam;
    private Long candidateCount;

    public TermCandidateCountDto() {
    }

    public TermCandidateCountDto(Long termId, Instant startsAt, String address, Exam exam, Long candidateCount) {
        this.termId = termId;
        this.startsAt = startsAt;
        this.address = address;
        this.exam = exam;
        this.candidateCount = candidateCount;
    }
}
