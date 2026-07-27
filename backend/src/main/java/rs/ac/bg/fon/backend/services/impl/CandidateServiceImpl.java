package rs.ac.bg.fon.backend.services.impl;

import jakarta.persistence.EntityManager;
import org.springframework.stereotype.Service;
import rs.ac.bg.fon.backend.dto.CandidateDto;
import rs.ac.bg.fon.backend.entities.Candidate;
import rs.ac.bg.fon.backend.mapper.CandidateMapper;
import rs.ac.bg.fon.backend.repository.CandidateRepository;


@Service
public class CandidateServiceImpl extends UserServiceImpl<Candidate,CandidateDto>{
    public CandidateServiceImpl(CandidateRepository candidateRepository, EntityManager entityManager) {
        super(
                candidateRepository,
                entityManager,
                CandidateMapper::mapToCandidateDto,
                CandidateMapper::mapToCandidate
        );
    }
}
