package rs.ac.bg.fon.backend.services;

import rs.ac.bg.fon.backend.dto.CreateRegistrationRequestDto;
import rs.ac.bg.fon.backend.dto.RegistrationDto;

public interface RegistrationCreationService {
    RegistrationDto createRegistrationWithItems(CreateRegistrationRequestDto registrationRequestDto);
}
