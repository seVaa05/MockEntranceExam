package rs.ac.bg.fon.backend.services.impl;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import rs.ac.bg.fon.backend.dto.CreateRegistrationRequestDto;
import rs.ac.bg.fon.backend.dto.RegistrationDto;
import rs.ac.bg.fon.backend.dto.RegistrationItemDto;
import rs.ac.bg.fon.backend.entities.Administrator;
import rs.ac.bg.fon.backend.entities.Candidate;
import rs.ac.bg.fon.backend.entities.Registration;
import rs.ac.bg.fon.backend.entities.Term;
import rs.ac.bg.fon.backend.enumeration.Exam;
import rs.ac.bg.fon.backend.enumeration.RegistrationStatus;
import rs.ac.bg.fon.backend.repository.CandidateRepository;
import rs.ac.bg.fon.backend.repository.RegistrationItemRepository;
import rs.ac.bg.fon.backend.repository.RegistrationRepository;
import rs.ac.bg.fon.backend.repository.TermRepository;
import rs.ac.bg.fon.backend.services.CurrentUserProvider;
import rs.ac.bg.fon.backend.services.MailService;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class RegistrationCreationServiceImplTest {

    private final RegistrationRepository registrationRepository = mock(RegistrationRepository.class);
    private final CandidateRepository candidateRepository = mock(CandidateRepository.class);
    private final RegistrationItemRepository registrationItemRepository = mock(RegistrationItemRepository.class);
    private final TermRepository termRepository = mock(TermRepository.class);
    private final CurrentUserProvider currentUserProvider = mock(CurrentUserProvider.class);
    private final MailService mailService = mock(MailService.class);
    private RegistrationCreationServiceImpl registrationCreationService;

    @BeforeEach
    void setUp() {
        registrationCreationService = new RegistrationCreationServiceImpl(
                registrationRepository,
                candidateRepository,
                registrationItemRepository,
                termRepository,
                currentUserProvider,
                mailService
        );
    }

    @Test
    void createRegistrationWithItemsCreatesRegistrationAndVerificationMail() {
        Candidate candidate = candidate();
        Term term = term();
        CreateRegistrationRequestDto requestDto = new CreateRegistrationRequestDto(
                candidate.getId(),
                List.of(new RegistrationItemDto(null, term.getId(), null, null))
        );

        when(candidateRepository.findById(candidate.getId())).thenReturn(Optional.of(candidate));
        when(currentUserProvider.hasRole("CANDIDATE")).thenReturn(true);
        when(currentUserProvider.getEmail()).thenReturn(candidate.getEmail());
        when(termRepository.findById(term.getId())).thenReturn(Optional.of(term));
        when(registrationItemRepository.existsActiveRegistrationItemByCandidateIdAndTermId(candidate.getId(), term.getId()))
                .thenReturn(false);
        when(registrationRepository.save(any(Registration.class))).thenAnswer(invocation -> {
            Registration registration = invocation.getArgument(0);
            registration.setId(99L);
            return registration;
        });

        RegistrationDto savedRegistration = registrationCreationService.createRegistrationWithItems(requestDto);

        assertEquals(99L, savedRegistration.getId());
        assertEquals(RegistrationStatus.WAITING_FOR_PAYMENT, savedRegistration.getStatus());
        verify(mailService).createRegistrationVerificationMail(any(Registration.class));
    }

    private Candidate candidate() {
        return new Candidate(
                1L,
                "Ana",
                "Anic",
                "candidate@example.com",
                "password",
                "0101000710006",
                "060000000",
                "Address"
        );
    }

    private Term term() {
        Administrator administrator = new Administrator(
                2L,
                "Admin",
                "User",
                "admin@example.com",
                "password",
                1000L
        );
        return new Term(
                10L,
                administrator,
                Instant.now().plusSeconds(3600),
                "Exam address",
                Exam.MATH,
                new BigDecimal("100.00")
        );
    }
}
