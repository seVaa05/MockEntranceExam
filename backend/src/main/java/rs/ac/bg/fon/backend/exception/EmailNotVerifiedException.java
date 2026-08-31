package rs.ac.bg.fon.backend.exception;

public class EmailNotVerifiedException extends RuntimeException {
    public EmailNotVerifiedException(String email) {
        super("Email address " + email + " is not verified.");
    }
}
