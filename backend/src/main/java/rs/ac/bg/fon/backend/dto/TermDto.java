package rs.ac.bg.fon.backend.dto;

import lombok.Getter;
import lombok.Setter;
import rs.ac.bg.fon.backend.enumeration.Exam;

import java.io.Serializable;
import java.time.Instant;

@Getter
@Setter
public class TermDto implements Serializable {
    private static final long serialVersionUID = 1L;

    private Long id;
    private Long administratorId;
    private Instant startsAt;
    private String address;
    private Exam exam;

    public TermDto() {
    }

    public TermDto(Long id, Long administratorId, Instant startsAt, String address, Exam exam) {
        this.id = id;
        this.administratorId = administratorId;
        this.startsAt = startsAt;
        this.address = address;
        this.exam = exam;
    }
}
