package rs.ac.bg.fon.backend.services.impl;

import jakarta.persistence.EntityNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import rs.ac.bg.fon.backend.dto.ExamDto;
import rs.ac.bg.fon.backend.entities.Exam;
import rs.ac.bg.fon.backend.mapper.ExamMapper;
import rs.ac.bg.fon.backend.repository.ExamRepository;
import rs.ac.bg.fon.backend.services.ExamService;

import java.util.List;

@Service
public class ExamServiceImpl implements ExamService {

    private final ExamRepository examRepository;

    public ExamServiceImpl(ExamRepository examRepository) {
        this.examRepository = examRepository;
    }

    @Override
    @Transactional
    public ExamDto createExam(ExamDto examDto) {
        Exam savedExam = examRepository.save(ExamMapper.mapToExam(examDto));
        return ExamMapper.mapToExamDto(savedExam);
    }

    @Override
    @Transactional(readOnly = true)
    public ExamDto getExamById(Long examId) {
        return examRepository.findById(examId)
                .map(ExamMapper::mapToExamDto)
                .orElseThrow(() -> new EntityNotFoundException("Exam not found with id: " + examId));
    }

    @Override
    @Transactional(readOnly = true)
    public List<ExamDto> getAllExams() {
        return examRepository.findAll()
                .stream()
                .map(ExamMapper::mapToExamDto)
                .toList();
    }

    @Override
    @Transactional
    public ExamDto updateExam(Long examId, ExamDto updatedExam) {
        if (!examRepository.existsById(examId)) {
            throw new EntityNotFoundException("Exam not found with id: " + examId);
        }
        updatedExam.setId(examId);
        Exam savedExam = examRepository.save(ExamMapper.mapToExam(updatedExam));
        return ExamMapper.mapToExamDto(savedExam);
    }

    @Override
    @Transactional
    public void deleteExam(Long examId) {
        if (!examRepository.existsById(examId)) {
            throw new EntityNotFoundException("Exam not found with id: " + examId);
        }
        examRepository.deleteById(examId);
    }
}
