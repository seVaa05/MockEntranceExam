package rs.ac.bg.fon.backend.services;

import rs.ac.bg.fon.backend.dto.TermDto;
import rs.ac.bg.fon.backend.dto.TermCandidateCountDto;

import java.util.List;

public interface TermService {
    TermDto createTerm(TermDto termDto);
    TermDto getTermById(Long termId);
    List<TermDto> getAllTerms();
    List<TermCandidateCountDto> getCandidateCountsByTerm();
    TermDto updateTerm(Long termId, TermDto updatedTerm);
    void deleteTerm(Long termId);
}
