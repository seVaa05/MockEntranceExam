package rs.ac.bg.fon.backend.services;

import rs.ac.bg.fon.backend.dto.PaymentDto;
import rs.ac.bg.fon.backend.dto.RegistrationDto;

import java.util.List;

public interface PaymentService {
    PaymentDto createPayment(PaymentDto paymentDto);
    PaymentDto getPaymentById(Long paymentId);
    List<PaymentDto> getAllPayments();
    PaymentDto updatePayment(Long paymentId, PaymentDto updatedPayment);
    void deletePayment(Long paymentId);
    RegistrationDto simulateSuccessfulPayment(Long registrationId);
}
