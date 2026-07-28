package rs.ac.bg.fon.backend.services;

import rs.ac.bg.fon.backend.entities.Payment;

public interface PaymentSlipEmailService {
    public void sendPaymentSlip(Payment payment, byte[] pdf);
}
