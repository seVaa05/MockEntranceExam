package rs.ac.bg.fon.backend.services.impl;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import rs.ac.bg.fon.backend.dto.LoginResponseDto;
import rs.ac.bg.fon.backend.entities.LoginExchangeCode;
import rs.ac.bg.fon.backend.entities.User;
import rs.ac.bg.fon.backend.repository.LoginExchangeCodeRepository;
import rs.ac.bg.fon.backend.repository.UserRepository;
import rs.ac.bg.fon.backend.security.JwtService;
import rs.ac.bg.fon.backend.services.LoginExchangeService;

import java.time.Instant;
import java.util.Optional;

@Service
public class LoginExchangeServiceImpl implements LoginExchangeService {

    private final LoginExchangeCodeRepository repo;
    private final UserRepository userRepository;
    private final JwtService jwtService;

    public LoginExchangeServiceImpl(LoginExchangeCodeRepository repo, UserRepository userRepository, JwtService jwtService) {
        this.repo = repo;
        this.userRepository = userRepository;
        this.jwtService = jwtService;
    }

    @Override
    @Transactional
    public synchronized LoginResponseDto exchangeCode(String rawCode) {
        String codeHash = sha256Hex(rawCode);
        Optional<LoginExchangeCode> maybe = repo.findByCodeHash(codeHash);
        LoginExchangeCode lec = maybe.orElseThrow(() -> new IllegalArgumentException("Invalid exchange code."));

        if (lec.isUsed()) throw new IllegalArgumentException("Exchange code already used.");
        if (lec.getExpiresAt().isBefore(Instant.now())) throw new IllegalArgumentException("Exchange code expired.");

        User user = userRepository.findById(lec.getUser().getId()).orElseThrow(() -> new IllegalArgumentException("User not found for exchange code."));
        if (!user.isEmailVerified() || !user.isActive()) throw new IllegalArgumentException("User not verified or inactive.");

        // atomic consume
        int updated = repo.consumeIfUnused(lec.getId(), Instant.now());
        if (updated != 1) throw new IllegalArgumentException("Exchange code could not be consumed.");

        String token = jwtService.generateToken(user);

        return new LoginResponseDto(user.getId(), user.getFirstName(), user.getLastName(), user.getEmail(), user.getClassName(), token);
    }

    private String sha256Hex(String raw) {
        try {
            java.security.MessageDigest md = java.security.MessageDigest.getInstance("SHA-256");
            byte[] digest = md.digest(raw.getBytes(java.nio.charset.StandardCharsets.UTF_8));
            StringBuilder sb = new StringBuilder();
            for (byte b : digest) sb.append(String.format("%02x", b));
            return sb.toString();
        } catch (Exception ex) {
            throw new RuntimeException("Failed to hash code", ex);
        }
    }
}
