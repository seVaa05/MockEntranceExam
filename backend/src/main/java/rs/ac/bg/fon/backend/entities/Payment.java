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

    @Column(name = "payment_date", nullable = false)
    private Instant paymentDate;

    @Column(name = "recorded_at", nullable = false)
    private Instant recordedAt;

    @Column(name = "transaction_reference", length = 100)
    private String transactionReference;

    @Column(name = "note", length = 100)
    private String note;

    public Payment() {
    }

    public Payment(Long id, Registration registration, Administrator administrator, BigDecimal amount,
                   Instant paymentDate, Instant recordedAt, String transactionReference, String note) {
        this.id = id;
        this.registration = registration;
        this.administrator = administrator;
        this.amount = amount;
        this.paymentDate = paymentDate;
        this.recordedAt = recordedAt;
        this.transactionReference = transactionReference;
        this.note = note;
    }
}
