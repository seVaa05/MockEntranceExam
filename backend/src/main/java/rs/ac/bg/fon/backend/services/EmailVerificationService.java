package rs.ac.bg.fon.backend.services;

import rs.ac.bg.fon.backend.entities.User;

public interface EmailVerificationService {
    String createTokenForUser(User user);
    String verifyToken(String token);
}
