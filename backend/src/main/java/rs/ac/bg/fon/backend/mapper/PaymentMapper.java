package rs.ac.bg.fon.backend.mapper;

import rs.ac.bg.fon.backend.dto.PaymentDto;
import rs.ac.bg.fon.backend.entities.Administrator;
import rs.ac.bg.fon.backend.entities.Payment;
import rs.ac.bg.fon.backend.entities.Registration;

public class PaymentMapper {
    public static PaymentDto mapToPaymentDto(Payment payment){
        Long registrationId = null;
        Long administratorId = null;

        if (payment.getRegistration() != null) {
            registrationId = payment.getRegistration().getId();
        }
        if (payment.getAdministrator() != null) {
            administratorId = payment.getAdministrator().getId();
        }

        return new PaymentDto(
                payment.getId(),
                registrationId,
                administratorId,
                payment.getAmount(),
                payment.getDeadline(),
                payment.getRecordedAt());
    }

    public static Payment mapToPayment(PaymentDto paymentDto, Registration registration, Administrator administrator){
        return new Payment(
                paymentDto.getId(),
                registration,
                administrator,
                paymentDto.getAmount(),
                paymentDto.getDeadline(),
                paymentDto.getRecordedAt());
    }
}
