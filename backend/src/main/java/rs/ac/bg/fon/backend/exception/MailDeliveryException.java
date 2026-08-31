package rs.ac.bg.fon.backend.exception;

public class MailDeliveryException extends RuntimeException {
    public MailDeliveryException(Long mailId, Throwable cause) {
        super("Mail could not be delivered" + (mailId == null ? "." : " with id: " + mailId + "."), cause);
    }
}
