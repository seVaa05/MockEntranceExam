package rs.ac.bg.fon.backend.services.impl;

import jakarta.persistence.EntityNotFoundException;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import rs.ac.bg.fon.backend.dto.RegistrationDto;
import rs.ac.bg.fon.backend.entities.Candidate;
import rs.ac.bg.fon.backend.entities.Registration;
import rs.ac.bg.fon.backend.enumeration.RegistrationStatus;
import rs.ac.bg.fon.backend.mapper.RegistrationMapper;
import rs.ac.bg.fon.backend.repository.CandidateRepository;
import rs.ac.bg.fon.backend.repository.RegistrationRepository;
import rs.ac.bg.fon.backend.services.CurrentUserProvider;
import rs.ac.bg.fon.backend.services.MailService;
import rs.ac.bg.fon.backend.services.RegistrationExpirationService;
import rs.ac.bg.fon.backend.services.RegistrationService;

import java.util.List;

@Service
public class RegistrationServiceImpl implements RegistrationService {

    private final RegistrationRepository registrationRepository;
    private final CandidateRepository candidateRepository;
    private final RegistrationExpirationService registrationExpirationService;
    private final CurrentUserProvider currentUserProvider;
    private final MailService mailService;

    public RegistrationServiceImpl(
            RegistrationRepository registrationRepository,
            CandidateRepository candidateRepository,
            RegistrationExpirationService registrationExpirationService,
            CurrentUserProvider currentUserProvider,
            MailService mailService
    ) {
        this.registrationRepository = registrationRepository;
        this.candidateRepository = candidateRepository;
        this.registrationExpirationService = registrationExpirationService;
        this.currentUserProvider = currentUserProvider;
        this.mailService = mailService;
    }

    @Override
    @Transactional
    public RegistrationDto createRegistration(RegistrationDto registrationDto) {
        Candidate candidate = getCandidate(registrationDto.getCandidateId());
        ensureCandidateCanAccess(candidate);
        if (registrationDto.getActive() == null) {
            registrationDto.setActive(true);
        }
        Registration savedRegistration = registrationRepository.save(
                RegistrationMapper.mapToRegistration(registrationDto, candidate));
        mailService.createRegistrationVerificationMail(savedRegistration);
        return RegistrationMapper.mapToRegistrationDto(savedRegistration);
    }

    @Override
    @Transactional
    public RegistrationDto getRegistrationById(Long registrationId) {
        registrationExpirationService.expireOverdueRegistrations();
        Registration registration = getRegistration(registrationId);
        ensureCandidateCanAccess(registration.getCandidate());
        ensureActiveOrCurrentCandidate(registration);
        return RegistrationMapper.mapToRegistrationDto(registration);
    }

    @Override
    @Transactional
    public List<RegistrationDto> getAllRegistrations() {
        registrationExpirationService.expireOverdueRegistrations();
        return registrationRepository.findByActiveTrue()
                .stream()
                .map(RegistrationMapper::mapToRegistrationDto)
                .toList();
    }

    @Override
    @Transactional
    public List<RegistrationDto> getCurrentCandidateRegistrations() {
        registrationExpirationService.expireOverdueRegistrations();
        return registrationRepository.findByCandidateEmail(currentUserProvider.getEmail())
                .stream()
                .map(RegistrationMapper::mapToRegistrationDto)
                .toList();
    }

    @Override
    @Transactional
    public RegistrationDto updateRegistration(Long registrationId, RegistrationDto updatedRegistration) {
        Registration existingRegistration = getRegistration(registrationId);

        updatedRegistration.setId(registrationId);
        if (updatedRegistration.getActive() == null) {
            updatedRegistration.setActive(existingRegistration.isActive());
        }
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

        if (registration.getStatus() == RegistrationStatus.PAID || registration.getStatus() == RegistrationStatus.EXPIRED) {
            throw new AccessDeniedException("Paid or expired registrations cannot be cancelled.");
        }

        registration.setActive(false);
        registration.setStatus(RegistrationStatus.CANCELLED);
        registrationRepository.save(registration);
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
        if (currentUserProvider.hasRole("CANDIDATE")
                && !candidate.getEmail().equals(currentUserProvider.getEmail())) {
            throw new AccessDeniedException("Candidates can access only their own registrations.");
        }
    }

    private void ensureActiveOrCurrentCandidate(Registration registration) {
        if (registration.isActive()) {
            return;
        }

        if (!currentUserProvider.hasRole("CANDIDATE")
                || !registration.getCandidate().getEmail().equals(currentUserProvider.getEmail())) {
            throw new AccessDeniedException("Inactive registrations are not accessible.");
        }
    }
}
