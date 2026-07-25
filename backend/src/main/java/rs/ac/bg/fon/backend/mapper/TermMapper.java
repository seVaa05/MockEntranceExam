package rs.ac.bg.fon.backend.mapper;

import rs.ac.bg.fon.backend.dto.TermDto;
import rs.ac.bg.fon.backend.entities.Exam;
import rs.ac.bg.fon.backend.entities.Term;

public class TermMapper {
    public static TermDto mapToTermDto(Term term){
        return new TermDto(
                term.getId(),
                term.getExam().getId(),
                term.getStartsAt(),
                term.getAddress(),
                term.getCapacity(),
                term.getRegistrationDeadline(),
                term.getStatus());
    }

    public static Term mapToTerm(TermDto termDto, Exam exam){
        return new Term(
                termDto.getId(),
                exam,
                termDto.getStartsAt(),
                termDto.getAddress(),
                termDto.getCapacity(),
                termDto.getRegistrationDeadline(),
                termDto.getStatus());
    }
}
