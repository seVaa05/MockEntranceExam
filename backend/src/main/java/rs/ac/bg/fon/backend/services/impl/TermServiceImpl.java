package rs.ac.bg.fon.backend.services.impl;

import jakarta.persistence.EntityNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import rs.ac.bg.fon.backend.dto.TermCandidateCountDto;
import rs.ac.bg.fon.backend.dto.TermDto;
import rs.ac.bg.fon.backend.entities.Administrator;
import rs.ac.bg.fon.backend.entities.Term;
import rs.ac.bg.fon.backend.mapper.TermMapper;
import rs.ac.bg.fon.backend.repository.AdministratorRepository;
import rs.ac.bg.fon.backend.repository.TermRepository;
import rs.ac.bg.fon.backend.services.TermService;

import java.util.List;

@Service
public class TermServiceImpl implements TermService {

    private final TermRepository termRepository;
    private final AdministratorRepository administratorRepository;

    public TermServiceImpl(TermRepository termRepository, AdministratorRepository administratorRepository) {
        this.termRepository = termRepository;
        this.administratorRepository = administratorRepository;
    }

    @Override
    @Transactional
    public TermDto createTerm(TermDto termDto) {
        Administrator administrator = getAdministrator(termDto.getAdministratorId());
        Term savedTerm = termRepository.save(TermMapper.mapToTerm(termDto, administrator));
        return TermMapper.mapToTermDto(savedTerm);
    }

    @Override
    @Transactional(readOnly = true)
    public TermDto getTermById(Long termId) {
        return termRepository.findById(termId)
                .map(TermMapper::mapToTermDto)
                .orElseThrow(() -> new EntityNotFoundException("Term not found with id: " + termId));
    }

    @Override
    @Transactional(readOnly = true)
    public List<TermDto> getAllTerms() {
        return termRepository.findAll()
                .stream()
                .map(TermMapper::mapToTermDto)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<TermCandidateCountDto> getCandidateCountsByTerm() {
        return termRepository.countActiveCandidatesByTerm();
    }

    @Override
    @Transactional
    public TermDto updateTerm(Long termId, TermDto updatedTerm) {
        if (!termRepository.existsById(termId)) {
            throw new EntityNotFoundException("Term not found with id: " + termId);
        }

        updatedTerm.setId(termId);
        Administrator administrator = getAdministrator(updatedTerm.getAdministratorId());
        Term savedTerm = termRepository.save(TermMapper.mapToTerm(updatedTerm, administrator));
        return TermMapper.mapToTermDto(savedTerm);
    }

    @Override
    @Transactional
    public void deleteTerm(Long termId) {
        if (!termRepository.existsById(termId)) {
            throw new EntityNotFoundException("Term not found with id: " + termId);
        }
        termRepository.deleteById(termId);
    }

    private Administrator getAdministrator(Long administratorId) {
        return administratorRepository.findById(administratorId)
                .orElseThrow(() -> new EntityNotFoundException("Administrator not found with id: " + administratorId));
    }
}
