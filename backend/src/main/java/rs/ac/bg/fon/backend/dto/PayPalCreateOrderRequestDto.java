package rs.ac.bg.fon.backend.dto;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class PayPalCreateOrderRequestDto {
    private Long registrationId;

    public PayPalCreateOrderRequestDto() {
    }

    public PayPalCreateOrderRequestDto(Long registrationId) {
        this.registrationId = registrationId;
    }
}
