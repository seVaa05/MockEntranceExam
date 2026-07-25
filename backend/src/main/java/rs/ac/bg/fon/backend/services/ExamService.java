package rs.ac.bg.fon.backend.services;

import rs.ac.bg.fon.backend.dto.ExamDto;

import java.util.List;

public interface ExamService {
    ExamDto createExam(ExamDto examDto);
    ExamDto getExamById(Long examId);
    List<ExamDto> getAllExams();
    ExamDto updateExam(Long examId, ExamDto updatedExam);
    void deleteExam(Long examId);
}
