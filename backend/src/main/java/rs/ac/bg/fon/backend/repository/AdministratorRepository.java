package rs.ac.bg.fon.backend.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import rs.ac.bg.fon.backend.entities.Administrator;

import java.util.Optional;

public interface AdministratorRepository extends JpaRepository<Administrator, Long> {
    @Query("select coalesce(max(administrator.employeeNum), 0) from Administrator administrator")
    Long findMaxEmployeeNum();

    Optional<Administrator> findByEmail(String email);
}
