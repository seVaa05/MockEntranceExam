package rs.ac.bg.fon.backend.dto;

import lombok.Getter;
import lombok.Setter;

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
    private Instant paymentDate;
    private Instant recordedAt;
    private String transactionReference;
    private String note;

    public PaymentDto() {
    }

    public PaymentDto(Long id, Long registrationId, Long administratorId, BigDecimal amount,
                      Instant paymentDate, Instant recordedAt, String transactionReference, String note) {
        this.id = id;
        this.registrationId = registrationId;
        this.administratorId = administratorId;
        this.amount = amount;
        this.paymentDate = paymentDate;
        this.recordedAt = recordedAt;
        this.transactionReference = transactionReference;
        this.note = note;
    }
}
