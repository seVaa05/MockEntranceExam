package rs.ac.bg.fon.backend.entities;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import rs.ac.bg.fon.backend.enumeration.PaymentProviderType;
import rs.ac.bg.fon.backend.enumeration.PaymentStatus;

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

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "administrator_id")
    private Administrator administrator;

    @Column(name = "amount", nullable = false, precision = 10, scale = 2)
    private BigDecimal amount;

    @Column(name = "currency", length = 3)
    private String currency;

    @Enumerated(EnumType.STRING)
    @Column(name = "payment_status", nullable = false, length = 30)
    private PaymentStatus paymentStatus;

    @Enumerated(EnumType.STRING)
    @Column(name = "payment_provider", nullable = false, length = 30)
    private PaymentProviderType paymentProvider;

    @Column(name = "paypal_order_id", unique = true, length = 100)
    private String paypalOrderId;

    @Column(name = "paypal_capture_id", unique = true, length = 100)
    private String paypalCaptureId;

    @Column(name = "deadline", nullable = false)
    private Instant deadline;

    @Column(name = "recorded_at", nullable = false)
    private Instant recordedAt;

    @Column(name = "completed_at")
    private Instant completedAt;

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
        this.paymentStatus = PaymentStatus.COMPLETED;
        this.paymentProvider = PaymentProviderType.ADMINISTRATIVE;
        this.completedAt = recordedAt;
    }

    public Payment(Long id, Registration registration, Administrator administrator, BigDecimal amount, String currency,
                   PaymentStatus paymentStatus, PaymentProviderType paymentProvider, String paypalOrderId,
                   String paypalCaptureId, Instant deadline, Instant recordedAt, Instant completedAt) {
        this.id = id;
        this.registration = registration;
        this.administrator = administrator;
        this.amount = amount;
        this.currency = currency;
        this.paymentStatus = paymentStatus;
        this.paymentProvider = paymentProvider;
        this.paypalOrderId = paypalOrderId;
        this.paypalCaptureId = paypalCaptureId;
        this.deadline = deadline;
        this.recordedAt = recordedAt;
        this.completedAt = completedAt;
    }
}
