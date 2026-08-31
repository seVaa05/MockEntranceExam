package rs.ac.bg.fon.backend.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import rs.ac.bg.fon.backend.entities.Mail;
import rs.ac.bg.fon.backend.enumeration.MailStatus;
import rs.ac.bg.fon.backend.enumeration.MailType;

import java.util.List;
import java.util.Optional;

public interface MailRepository extends JpaRepository<Mail, Long> {

    @Query("""
            select mail
            from Mail mail
            left join fetch mail.registration registration
            left join fetch registration.candidate
            where mail.status = :status
            order by mail.createdAt asc
            """)
    List<Mail> findByStatusWithRegistration(@Param("status") MailStatus status);

    Optional<Mail> findByRegistrationIdAndType(Long registrationId, MailType type);
}
