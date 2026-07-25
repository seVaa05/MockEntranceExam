package rs.ac.bg.fon.backend.mapper;

import rs.ac.bg.fon.backend.dto.ExamDto;
import rs.ac.bg.fon.backend.entities.Exam;

public class ExamMapper {
    public static ExamDto mapToExamDto(Exam exam){
        return new ExamDto(
                exam.getId(),
                exam.getName(),
                exam.getDescription());
    }

    public static Exam mapToExam(ExamDto examDto){
        return new Exam(
                examDto.getId(),
                examDto.getName(),
                examDto.getDescription());
    }
}
