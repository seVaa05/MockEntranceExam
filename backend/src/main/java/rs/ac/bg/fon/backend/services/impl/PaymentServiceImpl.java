package rs.ac.bg.fon.backend.services.impl;

import jakarta.persistence.EntityNotFoundException;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import rs.ac.bg.fon.backend.dto.PaymentDto;
import rs.ac.bg.fon.backend.dto.RegistrationDto;
import rs.ac.bg.fon.backend.entities.Administrator;
import rs.ac.bg.fon.backend.entities.Payment;
import rs.ac.bg.fon.backend.entities.Registration;
import rs.ac.bg.fon.backend.enumeration.RegistrationStatus;
import rs.ac.bg.fon.backend.exception.RegistrationPaymentStatusException;
import rs.ac.bg.fon.backend.mapper.PaymentMapper;
import rs.ac.bg.fon.backend.mapper.RegistrationMapper;
import rs.ac.bg.fon.backend.repository.AdministratorRepository;
import rs.ac.bg.fon.backend.repository.PaymentRepository;
import rs.ac.bg.fon.backend.repository.RegistrationRepository;
import rs.ac.bg.fon.backend.services.CurrentUserProvider;
import rs.ac.bg.fon.backend.services.PaymentSlipDeliveryService;
import rs.ac.bg.fon.backend.services.PaymentService;

import java.util.List;

@Service
public class PaymentServiceImpl implements PaymentService {

    private final PaymentRepository paymentRepository;
    private final RegistrationRepository registrationRepository;
    private final AdministratorRepository administratorRepository;
    private final PaymentSlipDeliveryService paymentSlipDeliveryService;
    private final CurrentUserProvider currentUserProvider;

    public PaymentServiceImpl(
            PaymentRepository paymentRepository,
            RegistrationRepository registrationRepository,
            AdministratorRepository administratorRepository,
            PaymentSlipDeliveryService paymentSlipDeliveryService,
            CurrentUserProvider currentUserProvider
    ) {
        this.paymentRepository = paymentRepository;
        this.registrationRepository = registrationRepository;
        this.administratorRepository = administratorRepository;
        this.paymentSlipDeliveryService = paymentSlipDeliveryService;
        this.currentUserProvider = currentUserProvider;
    }

    @Override
    @Transactional
    public PaymentDto createPayment(PaymentDto paymentDto) {
        Registration registration = getRegistration(paymentDto.getRegistrationId());
        Administrator administrator = getAdministrator(paymentDto.getAdministratorId());
        Payment savedPayment = paymentRepository.save(PaymentMapper.mapToPayment(paymentDto, registration, administrator));
        paymentSlipDeliveryService.deliverPaymentSlip(savedPayment);
        return PaymentMapper.mapToPaymentDto(savedPayment);
    }

    @Override
    @Transactional(readOnly = true)
    public PaymentDto getPaymentById(Long paymentId) {
        return paymentRepository.findById(paymentId)
                .map(PaymentMapper::mapToPaymentDto)
                .orElseThrow(() -> new EntityNotFoundException("Payment not found with id: " + paymentId));
    }

    @Override
    @Transactional(readOnly = true)
    public List<PaymentDto> getAllPayments() {
        return paymentRepository.findAll()
                .stream()
                .map(PaymentMapper::mapToPaymentDto)
                .toList();
    }

    @Override
    @Transactional
    public PaymentDto updatePayment(Long paymentId, PaymentDto updatedPayment) {
        if (!paymentRepository.existsById(paymentId)) {
            throw new EntityNotFoundException("Payment not found with id: " + paymentId);
        }

        updatedPayment.setId(paymentId);
        Registration registration = getRegistration(updatedPayment.getRegistrationId());
        Administrator administrator = getAdministrator(updatedPayment.getAdministratorId());
        Payment savedPayment = paymentRepository.save(PaymentMapper.mapToPayment(updatedPayment, registration, administrator));
        return PaymentMapper.mapToPaymentDto(savedPayment);
    }

    @Override
    @Transactional
    public void deletePayment(Long paymentId) {
        if (!paymentRepository.existsById(paymentId)) {
            throw new EntityNotFoundException("Payment not found with id: " + paymentId);
        }
        paymentRepository.deleteById(paymentId);
    }

    @Override
    @Transactional
    public RegistrationDto simulateSuccessfulPayment(Long registrationId) {
        ensureCurrentUserIsCandidate();

        Registration registration = getRegistration(registrationId);
        ensureCurrentCandidateOwns(registration);

        if (registration.getStatus() != RegistrationStatus.WAITING_FOR_PAYMENT) {
            throw new RegistrationPaymentStatusException(registrationId, registration.getStatus());
        }

        registration.setStatus(RegistrationStatus.PAID);
        Registration savedRegistration = registrationRepository.save(registration);
        return RegistrationMapper.mapToRegistrationDto(savedRegistration);
    }

    private Registration getRegistration(Long registrationId) {
        return registrationRepository.findById(registrationId)
                .orElseThrow(() -> new EntityNotFoundException("Registration not found with id: " + registrationId));
    }

    private Administrator getAdministrator(Long administratorId) {
        return administratorRepository.findById(administratorId)
                .orElseThrow(() -> new EntityNotFoundException("Administrator not found with id: " + administratorId));
    }

    private void ensureCurrentUserIsCandidate() {
        if (!currentUserProvider.hasRole("CANDIDATE")) {
            throw new AccessDeniedException("Only candidates can pay for registrations.");
        }
    }

    private void ensureCurrentCandidateOwns(Registration registration) {
        String currentUserEmail = currentUserProvider.getEmail();
        if (registration.getCandidate() == null || !currentUserEmail.equals(registration.getCandidate().getEmail())) {
            throw new AccessDeniedException("Candidates can pay only their own registrations.");
        }
    }
}
