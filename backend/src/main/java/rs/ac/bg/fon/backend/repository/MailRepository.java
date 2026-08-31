package rs.ac.bg.fon.backend.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.transaction.annotation.Transactional;
import rs.ac.bg.fon.backend.entities.Mail;
import rs.ac.bg.fon.backend.enumeration.MailStatus;

import java.util.List;

public interface MailRepository extends JpaRepository<Mail, Long> {
    List<Mail> findTop20ByStatusOrderByCreatedAt(MailStatus status);

    @Modifying
    @Transactional
    @Query("update Mail m set m.status = :newStatus where m.id = :id and m.status = :expected")
    int updateStatusIfEquals(@Param("id") Long id, @Param("expected") MailStatus expected, @Param("newStatus") MailStatus newStatus);

    // find mail associated with a given email verification token id
    java.util.Optional<Mail> findByEmailVerificationToken_Id(Long tokenId);
}
