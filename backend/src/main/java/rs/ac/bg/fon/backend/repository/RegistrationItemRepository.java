package rs.ac.bg.fon.backend.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import rs.ac.bg.fon.backend.entities.RegistrationItem;
import rs.ac.bg.fon.backend.entities.RegistrationItemId;

import java.util.List;

public interface RegistrationItemRepository extends JpaRepository<RegistrationItem, RegistrationItemId> {
    List<RegistrationItem> findByRegistrationId(Long registrationId);

    @Query("""
            select registrationItem
            from RegistrationItem registrationItem
            join fetch registrationItem.registration registration
            join fetch registration.candidate candidate
            join fetch registrationItem.term term
            where registration.active = true
            order by term.startsAt asc, candidate.id asc
            """)
    List<RegistrationItem> findAllActiveWithTermAndCandidate();

    @Query("""
            select case when count(registrationItem) > 0 then true else false end
            from RegistrationItem registrationItem
            where registrationItem.registration.candidate.id = :candidateId
              and registrationItem.term.id = :termId
              and registrationItem.registration.active = true
            """)
    boolean existsActiveRegistrationItemByCandidateIdAndTermId(
            @Param("candidateId") Long candidateId,
            @Param("termId") Long termId
    );
}
