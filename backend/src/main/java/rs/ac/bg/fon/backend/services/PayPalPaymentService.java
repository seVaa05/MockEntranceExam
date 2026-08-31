package rs.ac.bg.fon.backend.services;

import rs.ac.bg.fon.backend.dto.PayPalCaptureOrderResponseDto;
import rs.ac.bg.fon.backend.dto.PayPalCreateOrderRequestDto;
import rs.ac.bg.fon.backend.dto.PayPalCreateOrderResponseDto;

public interface PayPalPaymentService {
    PayPalCreateOrderResponseDto createOrder(PayPalCreateOrderRequestDto requestDto);

    PayPalCaptureOrderResponseDto captureOrder(String orderId);
}
