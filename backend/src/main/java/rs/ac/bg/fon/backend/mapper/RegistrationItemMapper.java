package rs.ac.bg.fon.backend.mapper;

import rs.ac.bg.fon.backend.dto.RegistrationItemDto;
import rs.ac.bg.fon.backend.entities.Registration;
import rs.ac.bg.fon.backend.entities.RegistrationItem;
import rs.ac.bg.fon.backend.entities.RegistrationItemId;
import rs.ac.bg.fon.backend.entities.Term;

public class RegistrationItemMapper {
    public static RegistrationItemDto mapToRegistrationItemDto(RegistrationItem registrationItem){
        return new RegistrationItemDto(
                registrationItem.getId().getRegistrationId(),
                registrationItem.getId().getTermId(),
                registrationItem.getPrice(),
                registrationItem.getSerialNumber());
    }

    public static RegistrationItem mapToRegistrationItem(
            RegistrationItemDto registrationItemDto,
            Registration registration,
            Term term
    ){
        RegistrationItemId id = new RegistrationItemId(
                registrationItemDto.getRegistrationId(),
                registrationItemDto.getTermId());

        return new RegistrationItem(
                id,
                registration,
                term,
                registrationItemDto.getPrice(),
                registrationItemDto.getSerialNumber());
    }
}
