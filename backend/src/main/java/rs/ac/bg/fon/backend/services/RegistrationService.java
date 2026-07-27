package rs.ac.bg.fon.backend.services;

import rs.ac.bg.fon.backend.dto.RegistrationDto;

import java.util.List;

public interface RegistrationService {
    RegistrationDto createRegistration(RegistrationDto registrationDto);
    RegistrationDto getRegistrationById(Long registrationId);
    List<RegistrationDto> getAllRegistrations();
    List<RegistrationDto> getCurrentCandidateRegistrations();
    RegistrationDto updateRegistration(Long registrationId, RegistrationDto updatedRegistration);
    void deleteRegistration(Long registrationId);
}
