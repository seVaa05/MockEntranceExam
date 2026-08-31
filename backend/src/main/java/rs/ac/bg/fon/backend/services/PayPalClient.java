package rs.ac.bg.fon.backend.services;

import rs.ac.bg.fon.backend.dto.PayPalOrderResult;

import java.math.BigDecimal;

public interface PayPalClient {
    PayPalOrderResult createOrder(Long registrationId, BigDecimal amount, String currency);

    PayPalOrderResult captureOrder(String orderId);
}
