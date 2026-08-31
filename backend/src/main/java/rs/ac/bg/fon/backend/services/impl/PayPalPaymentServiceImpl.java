package rs.ac.bg.fon.backend.services.impl;

import jakarta.persistence.EntityNotFoundException;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import rs.ac.bg.fon.backend.config.PayPalProperties;
import rs.ac.bg.fon.backend.dto.PayPalCaptureOrderResponseDto;
import rs.ac.bg.fon.backend.dto.PayPalCreateOrderRequestDto;
import rs.ac.bg.fon.backend.dto.PayPalCreateOrderResponseDto;
import rs.ac.bg.fon.backend.dto.PayPalOrderResult;
import rs.ac.bg.fon.backend.entities.Payment;
import rs.ac.bg.fon.backend.entities.Registration;
import rs.ac.bg.fon.backend.enumeration.PaymentProviderType;
import rs.ac.bg.fon.backend.enumeration.PaymentStatus;
import rs.ac.bg.fon.backend.enumeration.RegistrationStatus;
import rs.ac.bg.fon.backend.exception.PayPalOrderNotFoundException;
import rs.ac.bg.fon.backend.exception.PaymentAlreadyCompletedException;
import rs.ac.bg.fon.backend.exception.PaymentDeclinedException;
import rs.ac.bg.fon.backend.repository.PaymentRepository;
import rs.ac.bg.fon.backend.repository.RegistrationRepository;
import rs.ac.bg.fon.backend.services.CurrentUserProvider;
import rs.ac.bg.fon.backend.services.MailService;
import rs.ac.bg.fon.backend.services.PayPalClient;
import rs.ac.bg.fon.backend.services.PayPalPaymentService;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Instant;

@Service
public class PayPalPaymentServiceImpl implements PayPalPaymentService {
    private final RegistrationRepository registrationRepository;
    private final PaymentRepository paymentRepository;
    private final CurrentUserProvider currentUserProvider;
    private final PayPalClient payPalClient;
    private final PayPalProperties payPalProperties;
    private final MailService mailService;

    public PayPalPaymentServiceImpl(
            RegistrationRepository registrationRepository,
            PaymentRepository paymentRepository,
            CurrentUserProvider currentUserProvider,
            PayPalClient payPalClient,
            PayPalProperties payPalProperties,
            MailService mailService
    ) {
        this.registrationRepository = registrationRepository;
        this.paymentRepository = paymentRepository;
        this.currentUserProvider = currentUserProvider;
        this.payPalClient = payPalClient;
        this.payPalProperties = payPalProperties;
        this.mailService = mailService;
    }

    @Override
    @Transactional
    public PayPalCreateOrderResponseDto createOrder(PayPalCreateOrderRequestDto requestDto) {
        if (requestDto == null || requestDto.getRegistrationId() == null) {
            throw new IllegalArgumentException("Registration id is required.");
        }

        Registration registration = getRegistration(requestDto.getRegistrationId());
        ensureCandidateCanPay(registration);
        ensureRegistrationCanBePaid(registration);

        BigDecimal amount = normalizeAmount(registration.getTotalCost());
        if (amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Registration amount must be greater than zero.");
        }

        PayPalOrderResult orderResult = payPalClient.createOrder(
                registration.getId(),
                amount,
                payPalProperties.getCurrency()
        );

        if (isBlank(orderResult.getOrderId())) {
            throw new PaymentDeclinedException("PayPal did not return a valid order id.");
        }

        if (isBlank(orderResult.getApprovalUrl())) {
            throw new PaymentDeclinedException("PayPal did not return a valid redirect/approval URL.");
        }

        Payment payment = paymentRepository.findByRegistrationId(registration.getId())
                .orElseGet(Payment::new);
        payment.setRegistration(registration);
        payment.setAdministrator(null);
        payment.setAmount(amount);
        payment.setCurrency(payPalProperties.getCurrency());
        payment.setPaymentProvider(PaymentProviderType.PAYPAL_SANDBOX);
        payment.setPaymentStatus(PaymentStatus.PENDING);
        payment.setPaypalOrderId(orderResult.getOrderId());
        payment.setPaypalCaptureId(null);
        payment.setDeadline(registration.getCancellationDate());
        payment.setRecordedAt(Instant.now());
        payment.setCompletedAt(null);

        Payment savedPayment = paymentRepository.save(payment);

        return new PayPalCreateOrderResponseDto(
                savedPayment.getId(),
                registration.getId(),
                orderResult.getOrderId(),
                orderResult.getApprovalUrl(),
                savedPayment.getPaymentStatus()
        );
    }

    @Override
    @Transactional
    public PayPalCaptureOrderResponseDto captureOrder(String orderId) {
        if (orderId == null || orderId.isBlank()) {
            throw new IllegalArgumentException("PayPal order id is required.");
        }

        Payment payment = paymentRepository.findByPaypalOrderId(orderId)
                .orElseThrow(() -> new PayPalOrderNotFoundException(orderId));
        Registration registration = payment.getRegistration();
        ensureCandidateCanPay(registration);

        if (payment.getPaymentStatus() == PaymentStatus.COMPLETED
                || registration.getStatus() == RegistrationStatus.PAID) {
            throw new PaymentAlreadyCompletedException(registration.getId());
        }

        PayPalOrderResult captureResult = payPalClient.captureOrder(orderId);

        if (!captureResult.isCompleted()) {
            markPaymentFailed(payment);
            throw new PaymentDeclinedException("PayPal Sandbox payment was not completed.");
        }

        if (!matchesPaymentAmount(payment, captureResult)) {
            markPaymentFailed(payment);
            throw new PaymentDeclinedException("PayPal Sandbox payment amount or currency does not match registration.");
        }

        Instant completedAt = Instant.now();
        payment.setPaymentStatus(PaymentStatus.COMPLETED);
        payment.setPaypalCaptureId(captureResult.getCaptureId());
        payment.setCompletedAt(completedAt);
        paymentRepository.save(payment);

        registration.setStatus(RegistrationStatus.PAID);
        registration.setActive(true);
        registrationRepository.save(registration);

        mailService.createPaymentConfirmedMail(registration);

        return new PayPalCaptureOrderResponseDto(
                payment.getId(),
                registration.getId(),
                payment.getPaypalOrderId(),
                payment.getPaypalCaptureId(),
                payment.getPaymentStatus(),
                registration.getStatus()
        );
    }

    private Registration getRegistration(Long registrationId) {
        return registrationRepository.findById(registrationId)
                .orElseThrow(() -> new EntityNotFoundException("Registration not found with id: " + registrationId));
    }

    private void ensureCandidateCanPay(Registration registration) {
        if (!registration.getCandidate().getEmail().equals(currentUserProvider.getEmail())) {
            throw new AccessDeniedException("Candidates can pay only their own registrations.");
        }
    }

    private void ensureRegistrationCanBePaid(Registration registration) {
        if (!registration.isActive()) {
            throw new IllegalArgumentException("Inactive registrations cannot be paid.");
        }

        if (registration.getStatus() == RegistrationStatus.PAID
                || paymentRepository.existsByRegistrationIdAndPaymentStatus(registration.getId(), PaymentStatus.COMPLETED)) {
            throw new PaymentAlreadyCompletedException(registration.getId());
        }

        if (registration.getStatus() == RegistrationStatus.EXPIRED
                || registration.getStatus() == RegistrationStatus.CANCELLED) {
            throw new IllegalArgumentException("Cancelled or expired registrations cannot be paid.");
        }

        if (registration.getCancellationDate() == null) {
            throw new IllegalArgumentException("Registration payment deadline is missing.");
        }
    }

    private BigDecimal normalizeAmount(BigDecimal amount) {
        if (amount == null) {
            throw new IllegalArgumentException("Registration amount is required.");
        }
        return amount.setScale(2, RoundingMode.HALF_UP);
    }

    private boolean matchesPaymentAmount(Payment payment, PayPalOrderResult captureResult) {
        if (captureResult.getCapturedAmount() == null || captureResult.getCapturedCurrency() == null) {
            return false;
        }

        return normalizeAmount(payment.getAmount()).compareTo(normalizeAmount(captureResult.getCapturedAmount())) == 0
                && payment.getCurrency().equalsIgnoreCase(captureResult.getCapturedCurrency());
    }

    private void markPaymentFailed(Payment payment) {
        payment.setPaymentStatus(PaymentStatus.FAILED);
        payment.setCompletedAt(null);
        paymentRepository.save(payment);
    }

    private boolean isBlank(String value) {
        return value == null || value.isBlank();
    }
}
