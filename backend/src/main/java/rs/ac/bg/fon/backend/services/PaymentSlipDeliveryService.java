package rs.ac.bg.fon.backend.services;

import rs.ac.bg.fon.backend.entities.Payment;

public interface PaymentSlipDeliveryService {
    void deliverPaymentSlip(Payment payment);
}
