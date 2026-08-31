package rs.ac.bg.fon.backend.services.impl;

import jakarta.persistence.EntityNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import rs.ac.bg.fon.backend.dto.PaymentDto;
import rs.ac.bg.fon.backend.dto.RegistrationDto;
import rs.ac.bg.fon.backend.entities.Administrator;
import rs.ac.bg.fon.backend.entities.Registration;
import rs.ac.bg.fon.backend.enumeration.RegistrationStatus;
import rs.ac.bg.fon.backend.mapper.RegistrationMapper;
import rs.ac.bg.fon.backend.repository.AdministratorRepository;
import rs.ac.bg.fon.backend.repository.RegistrationRepository;
import rs.ac.bg.fon.backend.services.CurrentUserProvider;
import rs.ac.bg.fon.backend.services.PaymentService;
import rs.ac.bg.fon.backend.services.RegistrationApprovalService;

import java.time.Instant;

@Service
public class RegistrationApprovalServiceImpl implements RegistrationApprovalService {

    private final RegistrationRepository registrationRepository;
    private final AdministratorRepository administratorRepository;
    private final PaymentService paymentService;
    private final CurrentUserProvider currentUserProvider;

    public RegistrationApprovalServiceImpl(
            RegistrationRepository registrationRepository,
            AdministratorRepository administratorRepository,
            PaymentService paymentService,
            CurrentUserProvider currentUserProvider
    ) {
        this.registrationRepository = registrationRepository;
        this.administratorRepository = administratorRepository;
        this.paymentService = paymentService;
        this.currentUserProvider = currentUserProvider;
    }

    @Override
    @Transactional
    public RegistrationDto approveRegistration(Long registrationId) {
        Registration registration = registrationRepository.findById(registrationId)
                .orElseThrow(() -> new EntityNotFoundException("Registration not found with id: " + registrationId));

        if (!canApprove(registration)) {
            throw new IllegalArgumentException("Registration cannot be approved.");
        }

        if (isPaymentDeadlinePassed(registration)) {
            registration.setActive(false);
            registration.setStatus(RegistrationStatus.EXPIRED);
            return RegistrationMapper.mapToRegistrationDto(registrationRepository.save(registration));
        }

        if (registration.getCancellationDate() == null) {
            throw new IllegalArgumentException("Registration payment deadline is missing.");
        }

        Administrator administrator = administratorRepository.findByEmail(currentUserProvider.getEmail())
                .orElseThrow(() -> new EntityNotFoundException("Administrator not found for current user."));

        paymentService.createPayment(new PaymentDto(
                null,
                registration.getId(),
                administrator.getId(),
                registration.getTotalCost(),
                registration.getCancellationDate(),
                Instant.now()
        ));

        registration.setActive(true);
        registration.setStatus(RegistrationStatus.PAID);
        return RegistrationMapper.mapToRegistrationDto(registrationRepository.save(registration));
    }

    private boolean canApprove(Registration registration) {
        return registration.isActive()
                && registration.getStatus() != RegistrationStatus.PAID
                && registration.getStatus() != RegistrationStatus.EXPIRED;
    }

    private boolean isPaymentDeadlinePassed(Registration registration) {
        return registration.getCancellationDate() != null
                && registration.getCancellationDate().isBefore(Instant.now());
    }
}
