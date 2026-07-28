package rs.ac.bg.fon.backend.exception;

public class InvalidJmbgException extends RuntimeException {
    public InvalidJmbgException() {
        super("JMBG must contain exactly 13 digits and start with a valid birth date in ddMMyyy format.");
    }
}
