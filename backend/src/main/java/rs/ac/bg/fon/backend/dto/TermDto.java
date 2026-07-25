package rs.ac.bg.fon.backend.dto;

import lombok.Getter;
import lombok.Setter;
import rs.ac.bg.fon.backend.enumeration.TermStatus;

import java.io.Serializable;
import java.time.Instant;

@Getter
@Setter
public class TermDto implements Serializable {
    private static final long serialVersionUID = 1L;

    private Long id;
    private Long examId;
    private Instant startsAt;
    private String address;
    private Integer capacity;
    private Instant registrationDeadline;
    private TermStatus status;

    public TermDto() {
    }

    public TermDto(Long id, Long examId, Instant startsAt, String address,
                   Integer capacity, Instant registrationDeadline, TermStatus status) {
        this.id = id;
        this.examId = examId;
        this.startsAt = startsAt;
        this.address = address;
        this.capacity = capacity;
        this.registrationDeadline = registrationDeadline;
        this.status = status;
    }
}
