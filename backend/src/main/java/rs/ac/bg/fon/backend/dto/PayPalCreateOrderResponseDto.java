package rs.ac.bg.fon.backend.dto;

import lombok.Getter;
import lombok.Setter;
import rs.ac.bg.fon.backend.enumeration.PaymentStatus;

@Getter
@Setter
public class PayPalCreateOrderResponseDto {
    private Long paymentId;
    private Long registrationId;
    private String orderId;
    private String approvalUrl;
    private PaymentStatus paymentStatus;

    public PayPalCreateOrderResponseDto() {
    }

    public PayPalCreateOrderResponseDto(Long paymentId, Long registrationId, String orderId, String approvalUrl,
                                        PaymentStatus paymentStatus) {
        this.paymentId = paymentId;
        this.registrationId = registrationId;
        this.orderId = orderId;
        this.approvalUrl = approvalUrl;
        this.paymentStatus = paymentStatus;
    }
}
