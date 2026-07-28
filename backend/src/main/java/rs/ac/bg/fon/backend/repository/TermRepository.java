package rs.ac.bg.fon.backend.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import rs.ac.bg.fon.backend.dto.TermCandidateCountDto;
import rs.ac.bg.fon.backend.entities.Term;

import java.util.List;

public interface TermRepository extends JpaRepository<Term, Long> {
    @Query("""
            select new rs.ac.bg.fon.backend.dto.TermCandidateCountDto(
                term.id,
                term.startsAt,
                term.address,
                term.exam,
                count(distinct registrationItem.registration.candidate.id)
            )
            from Term term
            left join RegistrationItem registrationItem
                on registrationItem.term.id = term.id
                and registrationItem.registration.active = true
            group by term.id, term.startsAt, term.address, term.exam
            order by term.startsAt asc
            """)
    List<TermCandidateCountDto> countActiveCandidatesByTerm();
}
