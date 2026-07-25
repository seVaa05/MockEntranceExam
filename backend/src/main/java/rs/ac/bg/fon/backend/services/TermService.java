package rs.ac.bg.fon.backend.services;

import rs.ac.bg.fon.backend.dto.TermDto;

import java.util.List;

public interface TermService {
    TermDto createTerm(TermDto termDto);
    TermDto getTermById(Long termId);
    List<TermDto> getAllTerms();
    TermDto updateTerm(Long termId, TermDto updatedTerm);
    void deleteTerm(Long termId);
}
