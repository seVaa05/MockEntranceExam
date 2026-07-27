package rs.ac.bg.fon.backend.entities;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import rs.ac.bg.fon.backend.enumeration.RegistrationStatus;

import java.math.BigDecimal;
import java.time.Instant;

@Getter
@Setter
@Entity
@Table(name = "registration")
public class Registration {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id", nullable = false)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "candidate_id", nullable = false)
    private Candidate candidate;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt;

    @Column(name = "total_cost", nullable = false, precision = 10, scale = 2)
    private BigDecimal totalCost;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 30)
    private RegistrationStatus status;

    @Column(name = "cancellation_date")
    private Instant cancellationDate;

    @Column(name = "active", nullable = false)
    private boolean active;

    public Registration() {
    }

    public Registration(Long id, Candidate candidate, Instant createdAt, BigDecimal totalCost,
                        RegistrationStatus status, Instant cancellationDate, boolean active) {
        this.id = id;
        this.candidate = candidate;
        this.createdAt = createdAt;
        this.totalCost = totalCost;
        this.status = status;
        this.cancellationDate = cancellationDate;
        this.active = active;
    }
}
