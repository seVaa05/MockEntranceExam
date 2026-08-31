package rs.ac.bg.fon.backend.exception;

public class PaymentAlreadyCompletedException extends RuntimeException {
    public PaymentAlreadyCompletedException(Long registrationId) {
        super("Payment is already completed for registration with id: " + registrationId + ".");
    }
}
