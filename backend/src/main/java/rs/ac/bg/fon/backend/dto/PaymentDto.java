package rs.ac.bg.fon.backend.dto;

import lombok.Getter;
import lombok.Setter;
import rs.ac.bg.fon.backend.enumeration.PaymentProviderType;
import rs.ac.bg.fon.backend.enumeration.PaymentStatus;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.Instant;

@Getter
@Setter
public class PaymentDto implements Serializable {
    private static final long serialVersionUID = 1L;

    private Long id;
    private Long registrationId;
    private Long administratorId;
    private BigDecimal amount;
    private String currency;
    private PaymentStatus paymentStatus;
    private PaymentProviderType paymentProvider;
    private String paypalOrderId;
    private String paypalCaptureId;
    private Instant deadline;
    private Instant recordedAt;
    private Instant completedAt;

    public PaymentDto() {
    }

    public PaymentDto(Long id, Long registrationId, Long administratorId, BigDecimal amount,
                      Instant deadline, Instant recordedAt) {
        this(id, registrationId, administratorId, amount, null, null, null, null, null, deadline, recordedAt, null);
    }

    public PaymentDto(Long id, Long registrationId, Long administratorId, BigDecimal amount, String currency,
                      PaymentStatus paymentStatus, PaymentProviderType paymentProvider, String paypalOrderId,
                      String paypalCaptureId, Instant deadline, Instant recordedAt, Instant completedAt) {
        this.id = id;
        this.registrationId = registrationId;
        this.administratorId = administratorId;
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
