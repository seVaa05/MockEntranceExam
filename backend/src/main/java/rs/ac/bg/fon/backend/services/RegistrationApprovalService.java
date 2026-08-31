package rs.ac.bg.fon.backend.services;

import rs.ac.bg.fon.backend.dto.RegistrationDto;

public interface RegistrationApprovalService {
    RegistrationDto approveRegistration(Long registrationId);
}
