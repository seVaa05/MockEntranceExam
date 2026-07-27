package rs.ac.bg.fon.backend.mapper;

import rs.ac.bg.fon.backend.dto.TermDto;
import rs.ac.bg.fon.backend.entities.Administrator;
import rs.ac.bg.fon.backend.entities.Term;

public class TermMapper {
    public static TermDto mapToTermDto(Term term){
        return new TermDto(
                term.getId(),
                term.getAdministrator().getId(),
                term.getStartsAt(),
                term.getAddress(),
                term.getExam(),
                term.getPrice());
    }

    public static Term mapToTerm(TermDto termDto, Administrator administrator){
        return new Term(
                termDto.getId(),
                administrator,
                termDto.getStartsAt(),
                termDto.getAddress(),
                termDto.getExam(),
                termDto.getPrice());
    }
}
