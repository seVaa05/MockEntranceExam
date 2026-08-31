package rs.ac.bg.fon.backend.services;

import rs.ac.bg.fon.backend.entities.Payment;

public interface PaymentSlipEmailService {
    void sendPaymentSlip(Payment payment, byte[] pdf);
}
