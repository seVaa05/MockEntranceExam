package rs.ac.bg.fon.backend.services.impl;

import jakarta.persistence.EntityNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import rs.ac.bg.fon.backend.dto.PaymentDto;
import rs.ac.bg.fon.backend.entities.Administrator;
import rs.ac.bg.fon.backend.entities.Payment;
import rs.ac.bg.fon.backend.entities.Registration;
import rs.ac.bg.fon.backend.entities.RegistrationItem;
import rs.ac.bg.fon.backend.mapper.PaymentMapper;
import rs.ac.bg.fon.backend.repository.AdministratorRepository;
import rs.ac.bg.fon.backend.repository.RegistrationItemRepository;
import rs.ac.bg.fon.backend.repository.PaymentRepository;
import rs.ac.bg.fon.backend.repository.RegistrationRepository;
import rs.ac.bg.fon.backend.services.PaymentService;

import java.util.List;

@Service
public class PaymentServiceImpl implements PaymentService {

    private final PaymentRepository paymentRepository;
    private final RegistrationRepository registrationRepository;
    private final AdministratorRepository administratorRepository;
    private final RegistrationItemRepository registrationItemRepository;
    private final PaymentSlipPdfServiceImpl paymentSlipPdfService;
    private final PaymentSlipEmailServiceImpl paymentSlipEmailService;

    public PaymentServiceImpl(
            PaymentRepository paymentRepository,
            RegistrationRepository registrationRepository,
            AdministratorRepository administratorRepository,
            RegistrationItemRepository registrationItemRepository,
            PaymentSlipPdfServiceImpl paymentSlipPdfService,
            PaymentSlipEmailServiceImpl paymentSlipEmailService
    ) {
        this.paymentRepository = paymentRepository;
        this.registrationRepository = registrationRepository;
        this.administratorRepository = administratorRepository;
        this.registrationItemRepository = registrationItemRepository;
        this.paymentSlipPdfService = paymentSlipPdfService;
        this.paymentSlipEmailService = paymentSlipEmailService;
    }

    @Override
    @Transactional
    public PaymentDto createPayment(PaymentDto paymentDto) {
        Registration registration = getRegistration(paymentDto.getRegistrationId());
        Administrator administrator = getAdministrator(paymentDto.getAdministratorId());
        Payment savedPayment = paymentRepository.save(PaymentMapper.mapToPayment(paymentDto, registration, administrator));
        List<RegistrationItem> registrationItems = registrationItemRepository.findByRegistrationId(registration.getId());
        byte[] paymentSlipPdf = paymentSlipPdfService.generate(savedPayment, registrationItems);
        paymentSlipEmailService.sendPaymentSlip(savedPayment, paymentSlipPdf);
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
}
