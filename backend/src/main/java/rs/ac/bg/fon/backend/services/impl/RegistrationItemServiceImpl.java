package rs.ac.bg.fon.backend.services.impl;

import jakarta.persistence.EntityNotFoundException;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import rs.ac.bg.fon.backend.dto.RegistrationItemDto;
import rs.ac.bg.fon.backend.entities.Registration;
import rs.ac.bg.fon.backend.entities.RegistrationItem;
import rs.ac.bg.fon.backend.entities.RegistrationItemId;
import rs.ac.bg.fon.backend.entities.Term;
import rs.ac.bg.fon.backend.exception.CandidateAlreadyRegisteredForTermException;
import rs.ac.bg.fon.backend.mapper.RegistrationItemMapper;
import rs.ac.bg.fon.backend.repository.RegistrationItemRepository;
import rs.ac.bg.fon.backend.repository.RegistrationRepository;
import rs.ac.bg.fon.backend.repository.TermRepository;
import rs.ac.bg.fon.backend.services.RegistrationItemService;

import java.util.List;

@Service
public class RegistrationItemServiceImpl implements RegistrationItemService {

    private final RegistrationItemRepository registrationItemRepository;
    private final RegistrationRepository registrationRepository;
    private final TermRepository termRepository;

    public RegistrationItemServiceImpl(
            RegistrationItemRepository registrationItemRepository,
            RegistrationRepository registrationRepository,
            TermRepository termRepository
    ) {
        this.registrationItemRepository = registrationItemRepository;
        this.registrationRepository = registrationRepository;
        this.termRepository = termRepository;
    }

    @Override
    @Transactional
    public RegistrationItemDto createRegistrationItem(RegistrationItemDto registrationItemDto) {
        Registration registration = getRegistration(registrationItemDto.getRegistrationId());
        ensureCandidateCanAccess(registration);
        Term term = getTerm(registrationItemDto.getTermId());
        ensureCandidateIsNotRegisteredForTerm(registration, term);
        RegistrationItem savedRegistrationItem = registrationItemRepository.save(
                RegistrationItemMapper.mapToRegistrationItem(registrationItemDto, registration, term));
        return RegistrationItemMapper.mapToRegistrationItemDto(savedRegistrationItem);
    }

    @Override
    @Transactional(readOnly = true)
    public RegistrationItemDto getRegistrationItemById(Long registrationId, Long termId) {
        Registration registration = getRegistration(registrationId);
        ensureCandidateCanAccess(registration);
        ensureActiveOrCurrentCandidate(registration);

        return registrationItemRepository.findById(newId(registrationId, termId))
                .map(RegistrationItemMapper::mapToRegistrationItemDto)
                .orElseThrow(() -> new EntityNotFoundException(
                        "Registration item not found with registrationId: " + registrationId + " and termId: " + termId));
    }

    @Override
    @Transactional(readOnly = true)
    public List<RegistrationItemDto> getRegistrationItemsByRegistrationId(Long registrationId) {
        Registration registration = getRegistration(registrationId);
        ensureCandidateCanAccess(registration);
        ensureActiveOrCurrentCandidate(registration);

        return registrationItemRepository.findByRegistrationId(registrationId)
                .stream()
                .map(RegistrationItemMapper::mapToRegistrationItemDto)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<RegistrationItemDto> getAllRegistrationItems() {
        return registrationItemRepository.findAll()
                .stream()
                .map(RegistrationItemMapper::mapToRegistrationItemDto)
                .toList();
    }

    @Override
    @Transactional
    public RegistrationItemDto updateRegistrationItem(
            Long registrationId,
            Long termId,
            RegistrationItemDto updatedRegistrationItem
    ) {
        RegistrationItemId id = newId(registrationId, termId);
        if (!registrationItemRepository.existsById(id)) {
            throw new EntityNotFoundException(
                    "Registration item not found with registrationId: " + registrationId + " and termId: " + termId);
        }

        updatedRegistrationItem.setRegistrationId(registrationId);
        updatedRegistrationItem.setTermId(termId);
        Registration registration = getRegistration(registrationId);
        Term term = getTerm(termId);
        RegistrationItem savedRegistrationItem = registrationItemRepository.save(
                RegistrationItemMapper.mapToRegistrationItem(updatedRegistrationItem, registration, term));
        return RegistrationItemMapper.mapToRegistrationItemDto(savedRegistrationItem);
    }

    @Override
    @Transactional
    public void deleteRegistrationItem(Long registrationId, Long termId) {
        RegistrationItemId id = newId(registrationId, termId);
        if (!registrationItemRepository.existsById(id)) {
            throw new EntityNotFoundException(
                    "Registration item not found with registrationId: " + registrationId + " and termId: " + termId);
        }
        registrationItemRepository.deleteById(id);
    }

    private Registration getRegistration(Long registrationId) {
        return registrationRepository.findById(registrationId)
                .orElseThrow(() -> new EntityNotFoundException("Registration not found with id: " + registrationId));
    }

    private Term getTerm(Long termId) {
        return termRepository.findById(termId)
                .orElseThrow(() -> new EntityNotFoundException("Term not found with id: " + termId));
    }

    private void ensureCandidateIsNotRegisteredForTerm(Registration registration, Term term) {
        Long candidateId = registration.getCandidate().getId();
        Long termId = term.getId();

        if (registrationItemRepository.existsActiveRegistrationItemByCandidateIdAndTermId(candidateId, termId)) {
            throw new CandidateAlreadyRegisteredForTermException(candidateId, termId);
        }
    }

    private void ensureCandidateCanAccess(Registration registration) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null) {
            throw new AccessDeniedException("Access denied.");
        }

        boolean currentUserIsCandidate = authentication.getAuthorities()
                .stream()
                .anyMatch(authority -> "ROLE_CANDIDATE".equals(authority.getAuthority()));

        if (currentUserIsCandidate && !registration.getCandidate().getEmail().equals(authentication.getName())) {
            throw new AccessDeniedException("Candidates can access only their own registration items.");
        }
    }

    private void ensureActiveOrCurrentCandidate(Registration registration) {
        if (registration.isActive()) {
            return;
        }

        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        boolean currentUserIsCandidate = authentication != null && authentication.getAuthorities()
                .stream()
                .anyMatch(authority -> "ROLE_CANDIDATE".equals(authority.getAuthority()));

        if (!currentUserIsCandidate || !registration.getCandidate().getEmail().equals(authentication.getName())) {
            throw new AccessDeniedException("Inactive registration items are not accessible.");
        }
    }

    private RegistrationItemId newId(Long registrationId, Long termId) {
        RegistrationItemId id = new RegistrationItemId();
        id.setRegistrationId(registrationId);
        id.setTermId(termId);
        return id;
    }
}
