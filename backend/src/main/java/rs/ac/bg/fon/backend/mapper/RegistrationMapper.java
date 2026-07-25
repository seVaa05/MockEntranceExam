package rs.ac.bg.fon.backend.mapper;

import rs.ac.bg.fon.backend.dto.RegistrationDto;
import rs.ac.bg.fon.backend.entities.Candidate;
import rs.ac.bg.fon.backend.entities.Registration;

public class RegistrationMapper {
    public static RegistrationDto mapToRegistrationDto(Registration registration){
        return new RegistrationDto(
                registration.getId(),
                registration.getCandidate().getId(),
                registration.getCreatedAt(),
                registration.getTotalCost(),
                registration.getStatus(),
                registration.getReferenceNumber(),
                registration.getCancellationDate(),
                registration.getPaymentDeadline());
    }

    public static Registration mapToRegistration(RegistrationDto registrationDto, Candidate candidate){
        return new Registration(
                registrationDto.getId(),
                candidate,
                registrationDto.getCreatedAt(),
                registrationDto.getTotalCost(),
                registrationDto.getStatus(),
                registrationDto.getReferenceNumber(),
                registrationDto.getCancellationDate(),
                registrationDto.getPaymentDeadline());
    }
}
