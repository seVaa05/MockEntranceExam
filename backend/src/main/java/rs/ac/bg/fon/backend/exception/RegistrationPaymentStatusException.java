package rs.ac.bg.fon.backend.exception;

import rs.ac.bg.fon.backend.enumeration.RegistrationStatus;

public class RegistrationPaymentStatusException extends RuntimeException {
    public RegistrationPaymentStatusException(Long registrationId, RegistrationStatus status) {
        super("Registration with id " + registrationId + " cannot be paid from status " + status + ".");
    }
}
