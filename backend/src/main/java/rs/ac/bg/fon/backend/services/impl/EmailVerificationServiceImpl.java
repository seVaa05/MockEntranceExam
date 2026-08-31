package rs.ac.bg.fon.backend.services.impl;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import rs.ac.bg.fon.backend.entities.EmailVerificationToken;
import rs.ac.bg.fon.backend.entities.Mail;
import rs.ac.bg.fon.backend.entities.User;
import rs.ac.bg.fon.backend.enumeration.MailStatus;
import rs.ac.bg.fon.backend.repository.EmailVerificationTokenRepository;
import rs.ac.bg.fon.backend.repository.MailRepository;
import rs.ac.bg.fon.backend.repository.UserRepository;
import rs.ac.bg.fon.backend.services.EmailVerificationService;
import rs.ac.bg.fon.backend.services.MailService;

import java.security.SecureRandom;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Base64;
import java.util.Optional;

@Service
public class EmailVerificationServiceImpl implements EmailVerificationService {

    private final EmailVerificationTokenRepository tokenRepository;
    private final MailRepository mailRepository;
    private final UserRepository userRepository;
    private final MailService mailService;
    private final long tokenTtlSeconds;
    private final SecureRandom secureRandom = new SecureRandom();
    private final String from;

    public EmailVerificationServiceImpl(
            EmailVerificationTokenRepository tokenRepository,
            MailRepository mailRepository,
            UserRepository userRepository,
            MailService mailService,
            @Value("${app.mail.verification-token-ttl-seconds:86400}") long tokenTtlSeconds,
            @Value("${app.mail.from}") String from
    ) {
        this.tokenRepository = tokenRepository;
        this.mailRepository = mailRepository;
        this.userRepository = userRepository;
        this.mailService = mailService;
        this.tokenTtlSeconds = tokenTtlSeconds;
        this.from = from;
    }

    @Override
    @Transactional
    public String createTokenForUser(User user) {
        // generate secure random token
        byte[] random = new byte[48];
        secureRandom.nextBytes(random);
        String token = Base64.getUrlEncoder().withoutPadding().encodeToString(random);

        EmailVerificationToken verificationToken = new EmailVerificationToken();
        verificationToken.setToken(token);
        verificationToken.setUser(user);
        verificationToken.setExpiresAt(Instant.now().plus(tokenTtlSeconds, ChronoUnit.SECONDS));
        verificationToken.setUsed(false);

        EmailVerificationToken saved = tokenRepository.save(verificationToken);

        // create mail record and associate
        Mail mail = new Mail();
        mail.setSender(from);
        mail.setRecipient(user.getEmail());
        mail.setType(rs.ac.bg.fon.backend.enumeration.MailType.EMAIL_VERIFICATION);
        mail.setStatus(MailStatus.PENDING);
        mail.setCreatedAt(Instant.now());
        mail.setEmailVerificationToken(saved);
        mailRepository.save(mail);

        return token;
    }

    @Override
    @Transactional
    public void verifyToken(String token) {
        Optional<EmailVerificationToken> maybe = tokenRepository.findByToken(token);
        EmailVerificationToken verificationToken = maybe.orElseThrow(() -> new IllegalArgumentException("Invalid verification token."));

        if (verificationToken.isUsed()) {
            throw new IllegalArgumentException("Verification token already used.");
        }
        if (verificationToken.getExpiresAt().isBefore(Instant.now())) {
            throw new IllegalArgumentException("Verification token expired.");
        }

        User user = verificationToken.getUser();
        // mark user as verified and active
        user.setEmailVerified(true);
        user.setActive(true);
        userRepository.save(user);

        verificationToken.setUsed(true);
        verificationToken.setUsedAt(Instant.now());
        tokenRepository.save(verificationToken);

        // update the corresponding verification mail to VERIFIED if it was already SENT
        mailRepository.findByEmailVerificationToken_Id(verificationToken.getId())
                .ifPresent(m -> {
                    if (m.getStatus() == MailStatus.SENT) {
                        m.setStatus(MailStatus.VERIFIED);
                        // keep sentAt as-is; mark verified by updating record
                        mailRepository.save(m);
                    }
                });
    }
}

