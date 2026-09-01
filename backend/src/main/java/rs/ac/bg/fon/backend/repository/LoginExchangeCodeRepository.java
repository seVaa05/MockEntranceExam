package rs.ac.bg.fon.backend.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.transaction.annotation.Transactional;
import rs.ac.bg.fon.backend.entities.LoginExchangeCode;

import java.time.Instant;
import java.util.Optional;

public interface LoginExchangeCodeRepository extends JpaRepository<LoginExchangeCode, Long> {
    Optional<LoginExchangeCode> findByCodeHash(String codeHash);

    @Modifying
    @Transactional
    @Query("update LoginExchangeCode l set l.used = true, l.usedAt = :now where l.id = :id and l.used = false and l.expiresAt > :now")
    int consumeIfUnused(@Param("id") Long id, @Param("now") Instant now);

    @Modifying
    @Transactional
    @Query("delete from LoginExchangeCode l where (l.used = true and l.usedAt < :before) or (l.expiresAt < :before)")
    int deleteExpiredOrUsedBefore(@Param("before") Instant before);
}
