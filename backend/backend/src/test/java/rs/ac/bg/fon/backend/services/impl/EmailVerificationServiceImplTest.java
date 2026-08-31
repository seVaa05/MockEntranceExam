package rs.ac.bg.fon.backend.services.impl;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import rs.ac.bg.fon.backend.entities.EmailVerificationToken;
import rs.ac.bg.fon.backend.entities.Mail;
import rs.ac.bg.fon.backend.entities.User;
import rs.ac.bg.fon.backend.enumeration.MailStatus;
import rs.ac.bg.fon.backend.repository.EmailVerificationTokenRepository;
import rs.ac.bg.fon.backend.repository.MailRepository;
import rs.ac.bg.fon.backend.repository.UserRepository;
import rs.ac.bg.fon.backend.services.MailService;

import java.time.Instant;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class EmailVerificationServiceImplTest {

    private EmailVerificationTokenRepository tokenRepository;
    private MailRepository mailRepository;
    private UserRepository userRepository;
    private MailService mailService;

    private EmailVerificationServiceImpl service;

    @BeforeEach
    void setUp() {
        tokenRepository = mock(EmailVerificationTokenRepository.class);
        mailRepository = mock(MailRepository.class);
        userRepository = mock(UserRepository.class);
        mailService = mock(MailService.class);

        service = new EmailVerificationServiceImpl(tokenRepository, mailRepository, userRepository, mailService, 86400, "from@example.com");
    }

    @Test
    void verifyToken_setsUserVerified_and_marksMailVerified_whenMailWasSent() {
        // arrange
        User user = new User();
        user.setId(10L);
        user.setEmail("example@example.com");
        user.setEmailVerified(false);
        user.setActive(false);

        EmailVerificationToken token = new EmailVerificationToken();
        token.setId(1L);
        token.setToken("tok");
        token.setUser(user);
        token.setExpiresAt(Instant.now().plusSeconds(3600));
        token.setUsed(false);

        Mail mail = new Mail();
        mail.setId(2L);
        mail.setStatus(MailStatus.SENT);
        mail.setEmailVerificationToken(token);

        when(tokenRepository.findByToken("tok")).thenReturn(Optional.of(token));
        when(mailRepository.findByEmailVerificationToken_Id(1L)).thenReturn(Optional.of(mail));

        // act
        service.verifyToken("tok");

        // assert
        assertTrue(user.isEmailVerified());
        assertTrue(user.isActive());
        verify(userRepository).save(user);

        ArgumentCaptor<Mail> mailCaptor = ArgumentCaptor.forClass(Mail.class);
        verify(mailRepository).save(mailCaptor.capture());
        Mail saved = mailCaptor.getValue();
        assertEquals(MailStatus.VERIFIED, saved.getStatus());

        ArgumentCaptor<EmailVerificationToken> tokenCaptor = ArgumentCaptor.forClass(EmailVerificationToken.class);
        verify(tokenRepository).save(tokenCaptor.capture());
        assertTrue(tokenCaptor.getValue().isUsed());
    }

    @Test
    void verifyToken_doesNotMarkMailVerified_ifMailNotSentYet() {
        User user = new User();
        user.setId(11L);
        user.setEmail("a@b.com");
        user.setEmailVerified(false);
        user.setActive(false);

        EmailVerificationToken token = new EmailVerificationToken();
        token.setId(2L);
        token.setToken("tok2");
        token.setUser(user);
        token.setExpiresAt(Instant.now().plusSeconds(3600));
        token.setUsed(false);

        Mail mail = new Mail();
        mail.setId(3L);
        mail.setStatus(MailStatus.PENDING);
        mail.setEmailVerificationToken(token);

        when(tokenRepository.findByToken("tok2")).thenReturn(Optional.of(token));
        when(mailRepository.findByEmailVerificationToken_Id(2L)).thenReturn(Optional.of(mail));

        service.verifyToken("tok2");

        // user updated
        assertTrue(user.isEmailVerified());
        assertTrue(user.isActive());
        verify(userRepository).save(user);

        // mail should not be marked VERIFIED because it wasn't SENT
        verify(mailRepository, never()).save(argThat(m -> m.getStatus() == MailStatus.VERIFIED));
    }
}
