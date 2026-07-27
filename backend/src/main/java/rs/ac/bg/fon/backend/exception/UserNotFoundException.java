package rs.ac.bg.fon.backend.exception;

public class UserNotFoundException extends RuntimeException {

    public UserNotFoundException() {
        super("User does not exist in the system.");
    }
}
