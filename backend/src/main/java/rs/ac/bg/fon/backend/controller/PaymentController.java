package rs.ac.bg.fon.backend.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import rs.ac.bg.fon.backend.dto.PaymentDto;
import rs.ac.bg.fon.backend.dto.PayPalCaptureOrderResponseDto;
import rs.ac.bg.fon.backend.dto.PayPalCreateOrderRequestDto;
import rs.ac.bg.fon.backend.dto.PayPalCreateOrderResponseDto;
import rs.ac.bg.fon.backend.services.PaymentService;
import rs.ac.bg.fon.backend.services.PayPalPaymentService;

import java.net.URI;
import java.util.List;

@CrossOrigin("*")
@RestController
@RequestMapping("/api/payments")
public class PaymentController {

    private final PaymentService paymentService;
    private final PayPalPaymentService payPalPaymentService;

    public PaymentController(PaymentService paymentService, PayPalPaymentService payPalPaymentService) {
        this.paymentService = paymentService;
        this.payPalPaymentService = payPalPaymentService;
    }

    @PostMapping("/paypal/create-order")
    public ResponseEntity<PayPalCreateOrderResponseDto> createPayPalOrder(
            @RequestBody PayPalCreateOrderRequestDto requestDto
    ) {
        return ResponseEntity.ok(payPalPaymentService.createOrder(requestDto));
    }

    @PostMapping("/paypal/{orderId}/capture")
    public ResponseEntity<PayPalCaptureOrderResponseDto> capturePayPalOrder(@PathVariable String orderId) {
        return ResponseEntity.ok(payPalPaymentService.captureOrder(orderId));
    }

    @PostMapping
    public ResponseEntity<PaymentDto> createPayment(@RequestBody PaymentDto paymentDto) {
        PaymentDto savedPayment = paymentService.createPayment(paymentDto);
        return ResponseEntity.created(URI.create("/api/payments/" + savedPayment.getId())).body(savedPayment);
    }

    @GetMapping("/{id}")
    public ResponseEntity<PaymentDto> getPaymentById(@PathVariable Long id) {
        return ResponseEntity.ok(paymentService.getPaymentById(id));
    }

    @GetMapping
    public ResponseEntity<List<PaymentDto>> getAllPayments() {
        return ResponseEntity.ok(paymentService.getAllPayments());
    }

    @PutMapping("/{id}")
    public ResponseEntity<PaymentDto> updatePayment(@PathVariable Long id, @RequestBody PaymentDto paymentDto) {
        return ResponseEntity.ok(paymentService.updatePayment(id, paymentDto));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deletePayment(@PathVariable Long id) {
        paymentService.deletePayment(id);
        return ResponseEntity.noContent().build();
    }
}
