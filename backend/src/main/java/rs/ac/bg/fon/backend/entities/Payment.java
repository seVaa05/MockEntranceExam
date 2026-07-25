package rs.ac.bg.fon.backend.entities;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.Instant;

@Getter
@Setter
@Entity
@Table(name = "payment")
public class Payment {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id", nullable = false)
    private Long id;

    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "registration_id", nullable = false)
    private Registration registration;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "administrator_id", nullable = false)
    private Administrator administrator;

    @Column(name = "amount", nullable = false, precision = 10, scale = 2)
    private BigDecimal amount;

    @Column(name = "deadline", nullable = false)
    private Instant deadline;

    @Column(name = "recorded_at", nullable = false)
    private Instant recordedAt;

    public Payment() {
    }

    public Payment(Long id, Registration registration, Administrator administrator, BigDecimal amount,
                   Instant deadline, Instant recordedAt) {
        this.id = id;
        this.registration = registration;
        this.administrator = administrator;
        this.amount = amount;
        this.deadline = deadline;
        this.recordedAt = recordedAt;
    }
}
