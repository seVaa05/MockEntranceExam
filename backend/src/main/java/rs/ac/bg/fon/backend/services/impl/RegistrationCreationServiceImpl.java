package rs.ac.bg.fon.backend.services.impl;

import jakarta.persistence.EntityNotFoundException;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import rs.ac.bg.fon.backend.dto.CreateRegistrationRequestDto;
import rs.ac.bg.fon.backend.dto.RegistrationDto;
import rs.ac.bg.fon.backend.dto.RegistrationItemDto;
import rs.ac.bg.fon.backend.entities.Candidate;
import rs.ac.bg.fon.backend.entities.Registration;
import rs.ac.bg.fon.backend.entities.RegistrationItem;
import rs.ac.bg.fon.backend.entities.Term;
import rs.ac.bg.fon.backend.enumeration.RegistrationStatus;
import rs.ac.bg.fon.backend.exception.CandidateAlreadyRegisteredForTermException;
import rs.ac.bg.fon.backend.mapper.RegistrationItemMapper;
import rs.ac.bg.fon.backend.mapper.RegistrationMapper;
import rs.ac.bg.fon.backend.repository.CandidateRepository;
import rs.ac.bg.fon.backend.repository.RegistrationItemRepository;
import rs.ac.bg.fon.backend.repository.RegistrationRepository;
import rs.ac.bg.fon.backend.repository.TermRepository;
import rs.ac.bg.fon.backend.services.CurrentUserProvider;
import rs.ac.bg.fon.backend.services.MailService;
import rs.ac.bg.fon.backend.services.RegistrationCreationService;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Service
public class RegistrationCreationServiceImpl implements RegistrationCreationService {

    private final RegistrationRepository registrationRepository;
    private final CandidateRepository candidateRepository;
    private final RegistrationItemRepository registrationItemRepository;
    private final TermRepository termRepository;
    private final CurrentUserProvider currentUserProvider;
    private final MailService mailService;

    public RegistrationCreationServiceImpl(
            RegistrationRepository registrationRepository,
            CandidateRepository candidateRepository,
            RegistrationItemRepository registrationItemRepository,
            TermRepository termRepository,
            CurrentUserProvider currentUserProvider,
            MailService mailService
    ) {
        this.registrationRepository = registrationRepository;
        this.candidateRepository = candidateRepository;
        this.registrationItemRepository = registrationItemRepository;
        this.termRepository = termRepository;
        this.currentUserProvider = currentUserProvider;
        this.mailService = mailService;
    }

    @Override
    @Transactional
    public RegistrationDto createRegistrationWithItems(CreateRegistrationRequestDto registrationRequestDto) {
        if (registrationRequestDto == null) {
            throw new IllegalArgumentException("Registration request is required.");
        }

        List<RegistrationItemDto> itemDtos = registrationRequestDto.getItems();
        if (itemDtos == null || itemDtos.isEmpty()) {
            throw new IllegalArgumentException("Registration must contain at least one item.");
        }

        Candidate candidate = getCandidate(registrationRequestDto.getCandidateId());
        ensureCandidateCanAccess(candidate);

        List<Term> selectedTerms = getSelectedTerms(candidate, itemDtos);
        BigDecimal totalCost = selectedTerms.stream()
                .map(term -> term.getPrice() == null ? BigDecimal.ZERO : term.getPrice())
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        Instant createdAt = Instant.now();
        Instant cancellationDate = defaultPaymentDeadline(createdAt);

        Registration savedRegistration = registrationRepository.save(new Registration(
                null,
                candidate,
                createdAt,
                totalCost,
                RegistrationStatus.WAITING_FOR_PAYMENT,
                cancellationDate,
                true
        ));

        List<RegistrationItem> registrationItems = new ArrayList<>();
        for (int index = 0; index < selectedTerms.size(); index++) {
            Term term = selectedTerms.get(index);
            BigDecimal price = term.getPrice() == null ? BigDecimal.ZERO : term.getPrice();
            RegistrationItemDto itemDto = new RegistrationItemDto(
                    savedRegistration.getId(),
                    term.getId(),
                    price,
                    (long) index + 1
            );
            registrationItems.add(RegistrationItemMapper.mapToRegistrationItem(itemDto, savedRegistration, term));
        }
        registrationItemRepository.saveAll(registrationItems);
        mailService.createRegistrationVerificationMail(savedRegistration);

        return RegistrationMapper.mapToRegistrationDto(savedRegistration);
    }

    private Candidate getCandidate(Long candidateId) {
        return candidateRepository.findById(candidateId)
                .orElseThrow(() -> new EntityNotFoundException("Candidate not found with id: " + candidateId));
    }

    private Term getTerm(Long termId) {
        return termRepository.findById(termId)
                .orElseThrow(() -> new EntityNotFoundException("Term not found with id: " + termId));
    }

    private List<Term> getSelectedTerms(Candidate candidate, List<RegistrationItemDto> itemDtos) {
        Set<Long> selectedTermIds = new HashSet<>();
        List<Term> selectedTerms = new ArrayList<>();

        for (RegistrationItemDto itemDto : itemDtos) {
            if (itemDto.getTermId() == null) {
                throw new IllegalArgumentException("Registration item term id is required.");
            }

            if (!selectedTermIds.add(itemDto.getTermId())) {
                throw new IllegalArgumentException("Each exam term can be selected only once.");
            }

            Term term = getTerm(itemDto.getTermId());
            ensureCandidateIsNotRegisteredForTerm(candidate, term);
            selectedTerms.add(term);
        }

        return selectedTerms;
    }

    private void ensureCandidateIsNotRegisteredForTerm(Candidate candidate, Term term) {
        Long candidateId = candidate.getId();
        Long termId = term.getId();

        if (registrationItemRepository.existsActiveRegistrationItemByCandidateIdAndTermId(candidateId, termId)) {
            throw new CandidateAlreadyRegisteredForTermException(candidateId, termId);
        }
    }

    private Instant defaultPaymentDeadline(Instant createdAt) {
        return createdAt.atZone(ZoneId.systemDefault())
                .plusMonths(1)
                .toInstant();
    }

    private void ensureCandidateCanAccess(Candidate candidate) {
        if (currentUserProvider.hasRole("CANDIDATE")
                && !candidate.getEmail().equals(currentUserProvider.getEmail())) {
            throw new AccessDeniedException("Candidates can access only their own registrations.");
        }
    }
}
