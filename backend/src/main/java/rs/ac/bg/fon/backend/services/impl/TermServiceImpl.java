package rs.ac.bg.fon.backend.services.impl;

import jakarta.persistence.EntityNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import rs.ac.bg.fon.backend.dto.TermDto;
import rs.ac.bg.fon.backend.entities.Exam;
import rs.ac.bg.fon.backend.entities.Term;
import rs.ac.bg.fon.backend.mapper.TermMapper;
import rs.ac.bg.fon.backend.repository.ExamRepository;
import rs.ac.bg.fon.backend.repository.TermRepository;
import rs.ac.bg.fon.backend.services.TermService;

import java.util.List;

@Service
public class TermServiceImpl implements TermService {

    private final TermRepository termRepository;
    private final ExamRepository examRepository;

    public TermServiceImpl(TermRepository termRepository, ExamRepository examRepository) {
        this.termRepository = termRepository;
        this.examRepository = examRepository;
    }

    @Override
    @Transactional
    public TermDto createTerm(TermDto termDto) {
        Exam exam = getExam(termDto.getExamId());
        Term savedTerm = termRepository.save(TermMapper.mapToTerm(termDto, exam));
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
    @Transactional
    public TermDto updateTerm(Long termId, TermDto updatedTerm) {
        if (!termRepository.existsById(termId)) {
            throw new EntityNotFoundException("Term not found with id: " + termId);
        }

        updatedTerm.setId(termId);
        Exam exam = getExam(updatedTerm.getExamId());
        Term savedTerm = termRepository.save(TermMapper.mapToTerm(updatedTerm, exam));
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

    private Exam getExam(Long examId) {
        return examRepository.findById(examId)
                .orElseThrow(() -> new EntityNotFoundException("Exam not found with id: " + examId));
    }
}
