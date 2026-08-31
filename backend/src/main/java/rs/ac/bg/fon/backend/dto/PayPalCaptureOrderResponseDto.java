package rs.ac.bg.fon.backend.dto;

import lombok.Getter;
import lombok.Setter;
import rs.ac.bg.fon.backend.enumeration.PaymentStatus;
import rs.ac.bg.fon.backend.enumeration.RegistrationStatus;

@Getter
@Setter
public class PayPalCaptureOrderResponseDto {
    private Long paymentId;
    private Long registrationId;
    private String orderId;
    private String captureId;
    private PaymentStatus paymentStatus;
    private RegistrationStatus registrationStatus;

    public PayPalCaptureOrderResponseDto() {
    }

    public PayPalCaptureOrderResponseDto(Long paymentId, Long registrationId, String orderId, String captureId,
                                         PaymentStatus paymentStatus, RegistrationStatus registrationStatus) {
        this.paymentId = paymentId;
        this.registrationId = registrationId;
        this.orderId = orderId;
        this.captureId = captureId;
        this.paymentStatus = paymentStatus;
        this.registrationStatus = registrationStatus;
    }
}
