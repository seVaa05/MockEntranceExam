package rs.ac.bg.fon.backend.services.impl;

import jakarta.persistence.EntityNotFoundException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import rs.ac.bg.fon.backend.dto.PaymentDto;
import rs.ac.bg.fon.backend.entities.Administrator;
import rs.ac.bg.fon.backend.entities.Payment;
import rs.ac.bg.fon.backend.entities.Registration;
import rs.ac.bg.fon.backend.enumeration.PaymentProviderType;
import rs.ac.bg.fon.backend.enumeration.PaymentStatus;
import rs.ac.bg.fon.backend.exception.PaymentAlreadyCompletedException;
import rs.ac.bg.fon.backend.mapper.PaymentMapper;
import rs.ac.bg.fon.backend.repository.AdministratorRepository;
import rs.ac.bg.fon.backend.repository.PaymentRepository;
import rs.ac.bg.fon.backend.repository.RegistrationRepository;
import rs.ac.bg.fon.backend.services.PaymentSlipDeliveryService;
import rs.ac.bg.fon.backend.services.PaymentService;

import java.time.Instant;
import java.util.List;

@Service
public class PaymentServiceImpl implements PaymentService {

    private final PaymentRepository paymentRepository;
    private final RegistrationRepository registrationRepository;
    private final AdministratorRepository administratorRepository;
    private final PaymentSlipDeliveryService paymentSlipDeliveryService;
    private final String defaultCurrency;

    public PaymentServiceImpl(
            PaymentRepository paymentRepository,
            RegistrationRepository registrationRepository,
            AdministratorRepository administratorRepository,
            PaymentSlipDeliveryService paymentSlipDeliveryService,
            @Value("${app.payment.default-currency:USD}") String defaultCurrency
    ) {
        this.paymentRepository = paymentRepository;
        this.registrationRepository = registrationRepository;
        this.administratorRepository = administratorRepository;
        this.paymentSlipDeliveryService = paymentSlipDeliveryService;
        this.defaultCurrency = defaultCurrency;
    }

    @Override
    @Transactional
    public PaymentDto createPayment(PaymentDto paymentDto) {
        Registration registration = getRegistration(paymentDto.getRegistrationId());
        ensurePaymentIsNotCompleted(registration.getId());
        Administrator administrator = getAdministrator(paymentDto.getAdministratorId());
        Payment payment = paymentRepository.findByRegistrationId(registration.getId())
                .orElseGet(() -> PaymentMapper.mapToPayment(paymentDto, registration, administrator));
        payment.setRegistration(registration);
        payment.setAdministrator(administrator);
        payment.setAmount(paymentDto.getAmount());
        payment.setDeadline(paymentDto.getDeadline());
        payment.setRecordedAt(paymentDto.getRecordedAt() == null ? Instant.now() : paymentDto.getRecordedAt());
        payment.setPaymentStatus(PaymentStatus.COMPLETED);
        payment.setPaymentProvider(PaymentProviderType.ADMINISTRATIVE);
        payment.setCurrency(payment.getCurrency() == null ? defaultCurrency : payment.getCurrency());
        payment.setPaypalOrderId(null);
        payment.setPaypalCaptureId(null);
        payment.setCompletedAt(payment.getRecordedAt());

        Payment savedPayment = paymentRepository.save(payment);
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

    private Registration getRegistration(Long registrationId) {
        return registrationRepository.findById(registrationId)
                .orElseThrow(() -> new EntityNotFoundException("Registration not found with id: " + registrationId));
    }

    private Administrator getAdministrator(Long administratorId) {
        return administratorRepository.findById(administratorId)
                .orElseThrow(() -> new EntityNotFoundException("Administrator not found with id: " + administratorId));
    }

    private void ensurePaymentIsNotCompleted(Long registrationId) {
        if (paymentRepository.existsByRegistrationIdAndPaymentStatus(registrationId, PaymentStatus.COMPLETED)) {
            throw new PaymentAlreadyCompletedException(registrationId);
        }
    }
}
