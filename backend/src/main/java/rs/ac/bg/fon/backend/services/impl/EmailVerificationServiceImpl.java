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
import rs.ac.bg.fon.backend.repository.LoginExchangeCodeRepository;

import java.security.SecureRandom;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Base64;
import java.util.Optional;

@Service
public class EmailVerificationServiceImpl implements EmailVerificationService {

    private static final org.slf4j.Logger log = org.slf4j.LoggerFactory.getLogger(EmailVerificationServiceImpl.class);

    private final EmailVerificationTokenRepository tokenRepository;
    private final MailRepository mailRepository;
    private final UserRepository userRepository;
    private final MailService mailService;
    private final LoginExchangeCodeRepository loginExchangeCodeRepository;
    private final long tokenTtlSeconds;
    private final SecureRandom secureRandom = new SecureRandom();
    private final String from;

    public EmailVerificationServiceImpl(
            EmailVerificationTokenRepository tokenRepository,
            MailRepository mailRepository,
            UserRepository userRepository,
            MailService mailService,
            LoginExchangeCodeRepository loginExchangeCodeRepository,
            @Value("${app.mail.verification-token-ttl-seconds:86400}") long tokenTtlSeconds,
            @Value("${app.mail.from}") String from
    ) {
        this.tokenRepository = tokenRepository;
        this.mailRepository = mailRepository;
        this.userRepository = userRepository;
        this.mailService = mailService;
        this.loginExchangeCodeRepository = loginExchangeCodeRepository;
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
    public String verifyToken(String token) {
        log.info("verifyToken: entered for token (masked)");
        Optional<EmailVerificationToken> maybe = tokenRepository.findByToken(token);
        EmailVerificationToken verificationToken = maybe.orElseThrow(() -> new IllegalArgumentException("Invalid verification token."));

        if (verificationToken.isUsed()) {
            log.info("verifyToken: token already used");
            throw new IllegalArgumentException("Verification token already used.");
        }
        if (verificationToken.getExpiresAt().isBefore(Instant.now())) {
            log.info("verifyToken: token expired");
            throw new IllegalArgumentException("Verification token expired.");
        }

        User user = verificationToken.getUser();
        // mark user as verified and active
        user.setEmailVerified(true);
        user.setActive(true);
        userRepository.save(user);
        log.info("verifyToken: user marked verified and saved (user id={})", user.getId());

        verificationToken.setUsed(true);
        verificationToken.setUsedAt(Instant.now());
        tokenRepository.save(verificationToken);
        log.info("verifyToken: token marked used (token id={})", verificationToken.getId());

        // update the corresponding verification mail to VERIFIED if it was already SENT
        java.util.Optional<Mail> maybeMail = mailRepository.findByEmailVerificationToken_Id(verificationToken.getId());
        if (maybeMail.isPresent()) {
            Mail m = maybeMail.get();
            log.info("verifyToken: found mail id={} with status={}", m.getId(), m.getStatus());
            if (m.getStatus() == MailStatus.SENT) {
                m.setStatus(MailStatus.VERIFIED);
                // keep sentAt as-is; mark verified by updating record
                mailRepository.save(m);
                log.info("verifyToken: mail id={} updated to VERIFIED", m.getId());
            } else {
                log.info("verifyToken: mail id={} not in SENT state, not marking VERIFIED", m.getId());
            }
        } else {
            log.info("verifyToken: no mail found for token id={}", verificationToken.getId());
        }

        // create a one-time login exchange code (raw code returned only to caller)
        // generate secure random raw code
        byte[] raw = new byte[48];
        secureRandom.nextBytes(raw);
        String rawCode = Base64.getUrlEncoder().withoutPadding().encodeToString(raw);

        // compute hash (sha-256 hex)
        String codeHash = sha256Hex(rawCode);

        // create LoginExchangeCode entity
        rs.ac.bg.fon.backend.entities.LoginExchangeCode lec = new rs.ac.bg.fon.backend.entities.LoginExchangeCode();
        lec.setCodeHash(codeHash);
        lec.setUser(user);
        lec.setCreatedAt(Instant.now());
        lec.setExpiresAt(Instant.now().plus(90, ChronoUnit.SECONDS)); // default TTL 90s
        lec.setUsed(false);
        // save
        loginExchangeCodeRepository.save(lec);
        log.info("verifyToken: login exchange code persisted for user id={}, lec id maybe={}", user.getId(), lec.getId());

        log.info("verifyToken: completed successfully for token id={}", verificationToken.getId());
        return rawCode;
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

