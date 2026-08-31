package rs.ac.bg.fon.backend.mapper;

import rs.ac.bg.fon.backend.dto.CandidateDto;
import rs.ac.bg.fon.backend.entities.Candidate;

public class CandidateMapper {
    public static CandidateDto mapToCandidateDto(Candidate candidate){
        return new CandidateDto(
            candidate.getId(),
            candidate.getFirstName(),
            candidate.getLastName(),
            candidate.getEmail(),
            candidate.getPassword(),
            candidate.getJmbg(),
            candidate.getPhone(),
            candidate.getAddress());
    }

    public static Candidate mapToCandidate(CandidateDto candidateDto){
        Candidate c = new Candidate(
            candidateDto.getId(),
            candidateDto.getFirstName(),
            candidateDto.getLastName(),
            candidateDto.getEmail(),
            candidateDto.getPassword(),
            candidateDto.getJmbg(),
            candidateDto.getPhone(),
            candidateDto.getAddress());
        // new users are initially unverified and inactive
        c.setEmailVerified(false);
        c.setActive(false);
        return c;
    }
}
