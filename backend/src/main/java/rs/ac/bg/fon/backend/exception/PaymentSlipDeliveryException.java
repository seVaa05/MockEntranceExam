package rs.ac.bg.fon.backend.exception;

public class PaymentSlipDeliveryException extends RuntimeException {
    public PaymentSlipDeliveryException(Long registrationId, Throwable cause) {
        super("Payment slip for registration with id " + registrationId + " could not be sent.", cause);
    }
}
