package rs.ac.bg.fon.backend.services.impl;

import org.springframework.stereotype.Service;
import rs.ac.bg.fon.backend.entities.Payment;
import rs.ac.bg.fon.backend.entities.RegistrationItem;
import rs.ac.bg.fon.backend.repository.RegistrationItemRepository;
import rs.ac.bg.fon.backend.services.PaymentSlipDeliveryService;
import rs.ac.bg.fon.backend.services.PaymentSlipEmailService;
import rs.ac.bg.fon.backend.services.PaymentSlipPdfService;

import java.util.List;

@Service
public class PaymentSlipDeliveryServiceImpl implements PaymentSlipDeliveryService {

    private final RegistrationItemRepository registrationItemRepository;
    private final PaymentSlipPdfService paymentSlipPdfService;
    private final PaymentSlipEmailService paymentSlipEmailService;

    public PaymentSlipDeliveryServiceImpl(
            RegistrationItemRepository registrationItemRepository,
            PaymentSlipPdfService paymentSlipPdfService,
            PaymentSlipEmailService paymentSlipEmailService
    ) {
        this.registrationItemRepository = registrationItemRepository;
        this.paymentSlipPdfService = paymentSlipPdfService;
        this.paymentSlipEmailService = paymentSlipEmailService;
    }

    @Override
    public void deliverPaymentSlip(Payment payment) {
        List<RegistrationItem> registrationItems =
                registrationItemRepository.findByRegistrationId(payment.getRegistration().getId());
        byte[] paymentSlipPdf = paymentSlipPdfService.generate(payment, registrationItems);
        paymentSlipEmailService.sendPaymentSlip(payment, paymentSlipPdf);
    }
}
