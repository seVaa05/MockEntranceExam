package rs.ac.bg.fon.backend.exception;

public class PayPalOrderNotFoundException extends RuntimeException {
    public PayPalOrderNotFoundException(String orderId) {
        super("PayPal order was not found: " + orderId + ".");
    }
}
