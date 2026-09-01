package rs.ac.bg.fon.backend.services.impl;

import jakarta.persistence.EntityNotFoundException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.access.AccessDeniedException;
import rs.ac.bg.fon.backend.dto.RegistrationDto;
import rs.ac.bg.fon.backend.entities.Candidate;
import rs.ac.bg.fon.backend.entities.Registration;
import rs.ac.bg.fon.backend.enumeration.RegistrationStatus;
import rs.ac.bg.fon.backend.exception.RegistrationPaymentStatusException;
import rs.ac.bg.fon.backend.repository.AdministratorRepository;
import rs.ac.bg.fon.backend.repository.PaymentRepository;
import rs.ac.bg.fon.backend.repository.RegistrationRepository;
import rs.ac.bg.fon.backend.services.CurrentUserProvider;
import rs.ac.bg.fon.backend.services.PaymentSlipDeliveryService;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class PaymentServiceImplTest {

    private static final String CURRENT_CANDIDATE_EMAIL = "candidate@example.com";
    private static final Long REGISTRATION_ID = 10L;

    @Mock
    private PaymentRepository paymentRepository;

    @Mock
    private RegistrationRepository registrationRepository;

    @Mock
    private AdministratorRepository administratorRepository;

    @Mock
    private PaymentSlipDeliveryService paymentSlipDeliveryService;

    @Mock
    private CurrentUserProvider currentUserProvider;

    @InjectMocks
    private PaymentServiceImpl paymentService;

    @Test
    void simulateSuccessfulPaymentChangesWaitingForPaymentToPaid() {
        authenticateCurrentCandidate();
        Registration registration = registration(RegistrationStatus.WAITING_FOR_PAYMENT, candidate(CURRENT_CANDIDATE_EMAIL));
        when(registrationRepository.findById(REGISTRATION_ID)).thenReturn(Optional.of(registration));
        when(registrationRepository.save(registration)).thenAnswer(invocation -> invocation.getArgument(0));

        RegistrationDto result = paymentService.simulateSuccessfulPayment(REGISTRATION_ID);

        assertEquals(RegistrationStatus.PAID, result.getStatus());
    }

    @Test
    void simulateSuccessfulPaymentPersistsPaidStatusWithRepositorySave() {
        authenticateCurrentCandidate();
        Registration registration = registration(RegistrationStatus.WAITING_FOR_PAYMENT, candidate(CURRENT_CANDIDATE_EMAIL));
        when(registrationRepository.findById(REGISTRATION_ID)).thenReturn(Optional.of(registration));
        when(registrationRepository.save(any(Registration.class))).thenAnswer(invocation -> invocation.getArgument(0));

        paymentService.simulateSuccessfulPayment(REGISTRATION_ID);

        ArgumentCaptor<Registration> savedRegistration = ArgumentCaptor.forClass(Registration.class);
        verify(registrationRepository).save(savedRegistration.capture());
        assertEquals(RegistrationStatus.PAID, savedRegistration.getValue().getStatus());
    }

    @Test
    void simulateSuccessfulPaymentRejectsAnotherCandidatesRegistration() {
        authenticateCurrentCandidate();
        Registration registration = registration(RegistrationStatus.WAITING_FOR_PAYMENT, candidate("other@example.com"));
        when(registrationRepository.findById(REGISTRATION_ID)).thenReturn(Optional.of(registration));

        assertThrows(AccessDeniedException.class, () -> paymentService.simulateSuccessfulPayment(REGISTRATION_ID));

        verify(registrationRepository, never()).save(any(Registration.class));
    }

    @Test
    void simulateSuccessfulPaymentRejectsAlreadyPaidRegistration() {
        authenticateCurrentCandidate();
        Registration registration = registration(RegistrationStatus.PAID, candidate(CURRENT_CANDIDATE_EMAIL));
        when(registrationRepository.findById(REGISTRATION_ID)).thenReturn(Optional.of(registration));

        assertThrows(RegistrationPaymentStatusException.class, () -> paymentService.simulateSuccessfulPayment(REGISTRATION_ID));

        verify(registrationRepository, never()).save(any(Registration.class));
    }

    @ParameterizedTest
    @EnumSource(value = RegistrationStatus.class, names = {"CANCELLED", "EXPIRED"})
    void simulateSuccessfulPaymentRejectsCancelledOrExpiredRegistration(RegistrationStatus status) {
        authenticateCurrentCandidate();
        Registration registration = registration(status, candidate(CURRENT_CANDIDATE_EMAIL));
        when(registrationRepository.findById(REGISTRATION_ID)).thenReturn(Optional.of(registration));

        assertThrows(RegistrationPaymentStatusException.class, () -> paymentService.simulateSuccessfulPayment(REGISTRATION_ID));

        verify(registrationRepository, never()).save(any(Registration.class));
    }

    @Test
    void simulateSuccessfulPaymentRejectsMissingRegistration() {
        when(currentUserProvider.hasRole("CANDIDATE")).thenReturn(true);
        when(registrationRepository.findById(REGISTRATION_ID)).thenReturn(Optional.empty());

        assertThrows(EntityNotFoundException.class, () -> paymentService.simulateSuccessfulPayment(REGISTRATION_ID));

        verify(registrationRepository, never()).save(any(Registration.class));
    }

    private void authenticateCurrentCandidate() {
        when(currentUserProvider.hasRole("CANDIDATE")).thenReturn(true);
        when(currentUserProvider.getEmail()).thenReturn(CURRENT_CANDIDATE_EMAIL);
    }

    private Registration registration(RegistrationStatus status, Candidate candidate) {
        return new Registration(
                REGISTRATION_ID,
                candidate,
                Instant.parse("2026-09-01T10:00:00Z"),
                BigDecimal.valueOf(12000, 2),
                status,
                Instant.parse("2026-10-01T10:00:00Z"),
                true
        );
    }

    private Candidate candidate(String email) {
        Candidate candidate = new Candidate();
        candidate.setId(1L);
        candidate.setFirstName("Test");
        candidate.setLastName("Candidate");
        candidate.setEmail(email);
        candidate.setPassword("password");
        candidate.setJmbg("0101000710000");
        candidate.setPhone("0600000000");
        candidate.setAddress("Test address");
        return candidate;
    }
}
