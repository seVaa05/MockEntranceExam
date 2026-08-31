package rs.ac.bg.fon.backend.services;

import rs.ac.bg.fon.backend.entities.Payment;
import rs.ac.bg.fon.backend.entities.RegistrationItem;
import java.util.List;

public interface PaymentSlipPdfService {
    byte[] generate(Payment payment, List<RegistrationItem> registrationItems);
}
