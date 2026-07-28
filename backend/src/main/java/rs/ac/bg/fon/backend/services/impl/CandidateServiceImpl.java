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
    public CandidateServiceImpl(
            CandidateRepository candidateRepository,
            UserRepository userRepository,
            EntityManager entityManager
    ) {
        super(
                candidateRepository,
                userRepository,
                entityManager,
                CandidateMapper::mapToCandidateDto,
                CandidateMapper::mapToCandidate
        );
    }

    @Override
    public CandidateDto createUserDto(CandidateDto userDto) {
        validateJmbg(userDto);
        return super.createUserDto(userDto);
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
