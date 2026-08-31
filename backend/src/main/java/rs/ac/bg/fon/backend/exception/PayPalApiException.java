package rs.ac.bg.fon.backend.exception;

public class PayPalApiException extends RuntimeException {
    public PayPalApiException(String message, Throwable cause) {
        super(message, cause);
    }

    public PayPalApiException(String message) {
        super(message);
    }
}
