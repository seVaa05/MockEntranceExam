package rs.ac.bg.fon.backend.services.impl;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.security.access.AccessDeniedException;
import rs.ac.bg.fon.backend.config.PayPalProperties;
import rs.ac.bg.fon.backend.dto.PayPalCaptureOrderResponseDto;
import rs.ac.bg.fon.backend.dto.PayPalCreateOrderRequestDto;
import rs.ac.bg.fon.backend.dto.PayPalOrderResult;
import rs.ac.bg.fon.backend.entities.Candidate;
import rs.ac.bg.fon.backend.entities.Payment;
import rs.ac.bg.fon.backend.entities.Registration;
import rs.ac.bg.fon.backend.enumeration.PaymentProviderType;
import rs.ac.bg.fon.backend.enumeration.PaymentStatus;
import rs.ac.bg.fon.backend.enumeration.RegistrationStatus;
import rs.ac.bg.fon.backend.exception.PaymentAlreadyCompletedException;
import rs.ac.bg.fon.backend.exception.PaymentDeclinedException;
import rs.ac.bg.fon.backend.repository.PaymentRepository;
import rs.ac.bg.fon.backend.repository.RegistrationRepository;
import rs.ac.bg.fon.backend.services.CurrentUserProvider;
import rs.ac.bg.fon.backend.services.MailService;
import rs.ac.bg.fon.backend.services.PayPalClient;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoMoreInteractions;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

class PayPalPaymentServiceImplTest {

    private final RegistrationRepository registrationRepository = mock(RegistrationRepository.class);
    private final PaymentRepository paymentRepository = mock(PaymentRepository.class);
    private final CurrentUserProvider currentUserProvider = mock(CurrentUserProvider.class);
    private final PayPalClient payPalClient = mock(PayPalClient.class);
    private final PayPalProperties payPalProperties = new PayPalProperties(
            "client-id",
            "client-secret",
            "sandbox",
            "https://api-m.sandbox.paypal.com",
            "USD",
            "http://localhost:5173/candidate/registrations?paypalReturn=true",
            "http://localhost:5173/candidate/registrations?paypalCancelled=true"
    );
    private final MailService mailService = mock(MailService.class);
    private PayPalPaymentServiceImpl payPalPaymentService;

    @BeforeEach
    void setUp() {
        payPalPaymentService = new PayPalPaymentServiceImpl(
                registrationRepository,
                paymentRepository,
                currentUserProvider,
                payPalClient,
                payPalProperties,
                mailService
        );
    }

    @Test
    void createOrderRejectsRegistrationOwnedByAnotherCandidate() {
        Registration registration = registration("other@example.com", RegistrationStatus.WAITING_FOR_PAYMENT);
        when(registrationRepository.findById(registration.getId())).thenReturn(Optional.of(registration));
        when(currentUserProvider.getEmail()).thenReturn("candidate@example.com");

        assertThrows(AccessDeniedException.class,
                () -> payPalPaymentService.createOrder(new PayPalCreateOrderRequestDto(registration.getId())));

        verifyNoInteractions(payPalClient);
    }

    @Test
    void createOrderRejectsAlreadyPaidRegistration() {
        Registration registration = registration("candidate@example.com", RegistrationStatus.PAID);
        when(registrationRepository.findById(registration.getId())).thenReturn(Optional.of(registration));
        when(currentUserProvider.getEmail()).thenReturn("candidate@example.com");

        assertThrows(PaymentAlreadyCompletedException.class,
                () -> payPalPaymentService.createOrder(new PayPalCreateOrderRequestDto(registration.getId())));

        verifyNoInteractions(payPalClient);
    }

    @Test
    void createOrderCreatesPendingPaymentWithoutPaymentConfirmedMail() {
        Registration registration = registration("candidate@example.com", RegistrationStatus.WAITING_FOR_PAYMENT);
        PayPalOrderResult orderResult = new PayPalOrderResult(
                "ORDER-1",
                "PAYER_ACTION_REQUIRED",
                "https://www.sandbox.paypal.com/checkoutnow?token=ORDER-1",
                null,
                null,
                null,
                null
        );

        when(registrationRepository.findById(registration.getId())).thenReturn(Optional.of(registration));
        when(currentUserProvider.getEmail()).thenReturn("candidate@example.com");
        when(paymentRepository.existsByRegistrationIdAndPaymentStatus(registration.getId(), PaymentStatus.COMPLETED))
                .thenReturn(false);
        when(payPalClient.createOrder(registration.getId(), new BigDecimal("100.00"), "USD"))
                .thenReturn(orderResult);
        when(paymentRepository.findByRegistrationId(registration.getId())).thenReturn(Optional.empty());
        when(paymentRepository.save(any(Payment.class))).thenAnswer(invocation -> {
            Payment payment = invocation.getArgument(0);
            payment.setId(7L);
            return payment;
        });

        payPalPaymentService.createOrder(new PayPalCreateOrderRequestDto(registration.getId()));

        verify(mailService, never()).createPaymentConfirmedMail(any(Registration.class));
    }

    @Test
    void captureOrderCompletesPaymentAndMarksRegistrationPaid() {
        Payment payment = pendingPayPalPayment();
        PayPalOrderResult captureResult = new PayPalOrderResult(
                "ORDER-1",
                "COMPLETED",
                null,
                "CAPTURE-1",
                "COMPLETED",
                new BigDecimal("100.00"),
                "USD"
        );

        when(paymentRepository.findByPaypalOrderId("ORDER-1")).thenReturn(Optional.of(payment));
        when(currentUserProvider.getEmail()).thenReturn("candidate@example.com");
        when(payPalClient.captureOrder("ORDER-1")).thenReturn(captureResult);

        PayPalCaptureOrderResponseDto response = payPalPaymentService.captureOrder("ORDER-1");

        assertEquals(PaymentStatus.COMPLETED, payment.getPaymentStatus());
        assertEquals("CAPTURE-1", payment.getPaypalCaptureId());
        assertEquals(RegistrationStatus.PAID, payment.getRegistration().getStatus());
        assertEquals(PaymentStatus.COMPLETED, response.getPaymentStatus());
        verify(mailService).createPaymentConfirmedMail(payment.getRegistration());
    }

    @Test
    void captureOrderMarksPaymentFailedWhenPayPalDoesNotCompleteCapture() {
        Payment payment = pendingPayPalPayment();
        PayPalOrderResult captureResult = new PayPalOrderResult(
                "ORDER-1",
                "APPROVED",
                null,
                "CAPTURE-1",
                "DECLINED",
                new BigDecimal("100.00"),
                "USD"
        );

        when(paymentRepository.findByPaypalOrderId("ORDER-1")).thenReturn(Optional.of(payment));
        when(currentUserProvider.getEmail()).thenReturn("candidate@example.com");
        when(payPalClient.captureOrder("ORDER-1")).thenReturn(captureResult);

        assertThrows(PaymentDeclinedException.class, () -> payPalPaymentService.captureOrder("ORDER-1"));

        assertEquals(PaymentStatus.FAILED, payment.getPaymentStatus());
        assertEquals(RegistrationStatus.WAITING_FOR_PAYMENT, payment.getRegistration().getStatus());
        verify(mailService, never()).createPaymentConfirmedMail(any(Registration.class));
    }

    @Test
    void captureOrderRejectsAlreadyCompletedPaymentWithoutCreatingPaymentConfirmedMailAgain() {
        Payment payment = pendingPayPalPayment();
        payment.setPaymentStatus(PaymentStatus.COMPLETED);
        payment.getRegistration().setStatus(RegistrationStatus.PAID);

        when(paymentRepository.findByPaypalOrderId("ORDER-1")).thenReturn(Optional.of(payment));
        when(currentUserProvider.getEmail()).thenReturn("candidate@example.com");

        assertThrows(PaymentAlreadyCompletedException.class, () -> payPalPaymentService.captureOrder("ORDER-1"));

        verifyNoInteractions(payPalClient);
        verify(mailService, never()).createPaymentConfirmedMail(any(Registration.class));
        verifyNoMoreInteractions(mailService);
    }

    private Payment pendingPayPalPayment() {
        Registration registration = registration("candidate@example.com", RegistrationStatus.WAITING_FOR_PAYMENT);
        Payment payment = new Payment();
        payment.setId(7L);
        payment.setRegistration(registration);
        payment.setAmount(new BigDecimal("100.00"));
        payment.setCurrency("USD");
        payment.setPaymentStatus(PaymentStatus.PENDING);
        payment.setPaymentProvider(PaymentProviderType.PAYPAL_SANDBOX);
        payment.setPaypalOrderId("ORDER-1");
        payment.setDeadline(registration.getCancellationDate());
        payment.setRecordedAt(Instant.now());
        return payment;
    }

    private Registration registration(String candidateEmail, RegistrationStatus status) {
        Candidate candidate = new Candidate(
                1L,
                "Ana",
                "Anic",
                candidateEmail,
                "password",
                "0101000710006",
                "060000000",
                "Address"
        );
        return new Registration(
                10L,
                candidate,
                Instant.now(),
                new BigDecimal("100.00"),
                status,
                Instant.now().plusSeconds(3600),
                true
        );
    }
}
