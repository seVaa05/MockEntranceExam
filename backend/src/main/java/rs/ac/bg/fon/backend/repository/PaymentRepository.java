package rs.ac.bg.fon.backend.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import rs.ac.bg.fon.backend.entities.Payment;
import rs.ac.bg.fon.backend.enumeration.PaymentStatus;

import java.util.Optional;

public interface PaymentRepository extends JpaRepository<Payment, Long> {
    Optional<Payment> findByRegistrationId(Long registrationId);

    Optional<Payment> findByPaypalOrderId(String paypalOrderId);

    boolean existsByRegistrationIdAndPaymentStatus(Long registrationId, PaymentStatus paymentStatus);
}
