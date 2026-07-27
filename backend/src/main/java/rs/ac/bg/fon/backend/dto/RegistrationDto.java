package rs.ac.bg.fon.backend.dto;

import lombok.Getter;
import lombok.Setter;
import rs.ac.bg.fon.backend.enumeration.RegistrationStatus;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.Instant;

@Getter
@Setter
public class RegistrationDto implements Serializable {
    private static final long serialVersionUID = 1L;

    private Long id;
    private Long candidateId;
    private Instant createdAt;
    private BigDecimal totalCost;
    private RegistrationStatus status;
    private Instant cancellationDate;
    private Boolean active;

    public RegistrationDto() {
    }

    public RegistrationDto(Long id, Long candidateId, Instant createdAt, BigDecimal totalCost,
                           RegistrationStatus status, Instant cancellationDate, Boolean active) {
        this.id = id;
        this.candidateId = candidateId;
        this.createdAt = createdAt;
        this.totalCost = totalCost;
        this.status = status;
        this.cancellationDate = cancellationDate;
        this.active = active;
    }
}
