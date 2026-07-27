package rs.ac.bg.fon.backend.services.impl;

import jakarta.persistence.EntityNotFoundException;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import rs.ac.bg.fon.backend.dto.RegistrationDto;
import rs.ac.bg.fon.backend.entities.Candidate;
import rs.ac.bg.fon.backend.entities.Registration;
import rs.ac.bg.fon.backend.mapper.RegistrationMapper;
import rs.ac.bg.fon.backend.repository.CandidateRepository;
import rs.ac.bg.fon.backend.repository.RegistrationRepository;
import rs.ac.bg.fon.backend.services.RegistrationService;

import java.util.List;

@Service
public class RegistrationServiceImpl implements RegistrationService {

    private final RegistrationRepository registrationRepository;
    private final CandidateRepository candidateRepository;

    public RegistrationServiceImpl(RegistrationRepository registrationRepository, CandidateRepository candidateRepository) {
        this.registrationRepository = registrationRepository;
        this.candidateRepository = candidateRepository;
    }

    @Override
    @Transactional
    public RegistrationDto createRegistration(RegistrationDto registrationDto) {
        Candidate candidate = getCandidate(registrationDto.getCandidateId());
        ensureCandidateCanAccess(candidate);
        Registration savedRegistration = registrationRepository.save(
                RegistrationMapper.mapToRegistration(registrationDto, candidate));
        return RegistrationMapper.mapToRegistrationDto(savedRegistration);
    }

    @Override
    @Transactional(readOnly = true)
    public RegistrationDto getRegistrationById(Long registrationId) {
        Registration registration = getRegistration(registrationId);
        ensureCandidateCanAccess(registration.getCandidate());
        return RegistrationMapper.mapToRegistrationDto(registration);
    }

    @Override
    @Transactional(readOnly = true)
    public List<RegistrationDto> getAllRegistrations() {
        return registrationRepository.findAll()
                .stream()
                .map(RegistrationMapper::mapToRegistrationDto)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<RegistrationDto> getCurrentCandidateRegistrations() {
        return registrationRepository.findByCandidateEmail(getCurrentUserEmail())
                .stream()
                .map(RegistrationMapper::mapToRegistrationDto)
                .toList();
    }

    @Override
    @Transactional
    public RegistrationDto updateRegistration(Long registrationId, RegistrationDto updatedRegistration) {
        if (!registrationRepository.existsById(registrationId)) {
            throw new EntityNotFoundException("Registration not found with id: " + registrationId);
        }

        updatedRegistration.setId(registrationId);
        Candidate candidate = getCandidate(updatedRegistration.getCandidateId());
        Registration savedRegistration = registrationRepository.save(
                RegistrationMapper.mapToRegistration(updatedRegistration, candidate));
        return RegistrationMapper.mapToRegistrationDto(savedRegistration);
    }

    @Override
    @Transactional
    public void deleteRegistration(Long registrationId) {
        Registration registration = getRegistration(registrationId);
        ensureCandidateCanAccess(registration.getCandidate());
        registrationRepository.deleteById(registrationId);
    }

    private Candidate getCandidate(Long candidateId) {
        return candidateRepository.findById(candidateId)
                .orElseThrow(() -> new EntityNotFoundException("Candidate not found with id: " + candidateId));
    }

    private Registration getRegistration(Long registrationId) {
        return registrationRepository.findById(registrationId)
                .orElseThrow(() -> new EntityNotFoundException("Registration not found with id: " + registrationId));
    }

    private void ensureCandidateCanAccess(Candidate candidate) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null) {
            throw new AccessDeniedException("Access denied.");
        }

        boolean currentUserIsCandidate = authentication.getAuthorities()
                .stream()
                .anyMatch(authority -> "ROLE_CANDIDATE".equals(authority.getAuthority()));

        if (currentUserIsCandidate && !candidate.getEmail().equals(authentication.getName())) {
            throw new AccessDeniedException("Candidates can access only their own registrations.");
        }
    }

    private String getCurrentUserEmail() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null) {
            throw new AccessDeniedException("Access denied.");
        }
        return authentication.getName();
    }
}
