package rs.ac.bg.fon.backend.mapper;

import rs.ac.bg.fon.backend.dto.PaymentDto;
import rs.ac.bg.fon.backend.entities.Administrator;
import rs.ac.bg.fon.backend.entities.Payment;
import rs.ac.bg.fon.backend.entities.Registration;

public class PaymentMapper {
    public static PaymentDto mapToPaymentDto(Payment payment){
        return new PaymentDto(
                payment.getId(),
                payment.getRegistration().getId(),
                payment.getAdministrator().getId(),
                payment.getAmount(),
                payment.getPaymentDate(),
                payment.getRecordedAt(),
                payment.getTransactionReference(),
                payment.getNote());
    }

    public static Payment mapToPayment(PaymentDto paymentDto, Registration registration, Administrator administrator){
        return new Payment(
                paymentDto.getId(),
                registration,
                administrator,
                paymentDto.getAmount(),
                paymentDto.getPaymentDate(),
                paymentDto.getRecordedAt(),
                paymentDto.getTransactionReference(),
                paymentDto.getNote());
    }
}
