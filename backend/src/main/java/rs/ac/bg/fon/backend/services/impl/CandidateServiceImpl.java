package rs.ac.bg.fon.backend.services.impl;

import jakarta.persistence.EntityManager;
import org.springframework.stereotype.Service;
import rs.ac.bg.fon.backend.dto.CandidateDto;
import rs.ac.bg.fon.backend.entities.Candidate;
import rs.ac.bg.fon.backend.exception.InvalidJmbgException;
import rs.ac.bg.fon.backend.mapper.CandidateMapper;
import rs.ac.bg.fon.backend.repository.CandidateRepository;
import rs.ac.bg.fon.backend.repository.UserRepository;
import rs.ac.bg.fon.backend.validation.JmbgValidator;


@Service
public class CandidateServiceImpl extends UserServiceImpl<Candidate,CandidateDto>{

    private final UserRepository userRepository;
    private final rs.ac.bg.fon.backend.services.EmailVerificationService emailVerificationService;

    public CandidateServiceImpl(
            CandidateRepository candidateRepository,
            UserRepository userRepository,
            EntityManager entityManager,
            rs.ac.bg.fon.backend.services.EmailVerificationService emailVerificationService
    ) {
        super(
                candidateRepository,
                userRepository,
                entityManager,
                CandidateMapper::mapToCandidateDto,
                CandidateMapper::mapToCandidate
        );
        this.userRepository = userRepository;
        this.emailVerificationService = emailVerificationService;
    }

    @Override
    public CandidateDto createUserDto(CandidateDto userDto) {
        validateJmbg(userDto);
        CandidateDto saved = super.createUserDto(userDto);
        // create verification token and queue verification email
        userRepository.findById(saved.getId()).ifPresent(user -> {
            emailVerificationService.createTokenForUser(user);
        });
        return saved;
    }

    @Override
    public CandidateDto updateUser(Long userId, CandidateDto updatedUser) {
        validateJmbg(updatedUser);
        return super.updateUser(userId, updatedUser);
    }

    private void validateJmbg(CandidateDto candidateDto) {
        if (candidateDto == null || !JmbgValidator.isValid(candidateDto.getJmbg())) {
            throw new InvalidJmbgException();
        }
    }
}

