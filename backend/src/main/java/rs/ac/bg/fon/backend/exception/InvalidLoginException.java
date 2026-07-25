package rs.ac.bg.fon.backend.exception;

public class InvalidLoginException extends RuntimeException {

    public InvalidLoginException() {
        super("Invalid email or password.");
    }
}
