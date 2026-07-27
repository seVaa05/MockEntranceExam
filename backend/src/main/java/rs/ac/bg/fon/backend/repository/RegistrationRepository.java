package rs.ac.bg.fon.backend.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import rs.ac.bg.fon.backend.entities.Registration;
import rs.ac.bg.fon.backend.enumeration.RegistrationStatus;

import java.time.Instant;
import java.util.List;

public interface RegistrationRepository extends JpaRepository<Registration, Long> {
    List<Registration> findByCandidateEmail(String email);
    List<Registration> findByActiveTrue();
    List<Registration> findByActiveTrueAndCancellationDateBeforeAndStatusNot(Instant cancellationDate, RegistrationStatus status);
}
