package rs.ac.bg.fon.backend.services;

import rs.ac.bg.fon.backend.dto.RegistrationItemDto;

import java.util.List;

public interface RegistrationItemService {
    RegistrationItemDto createRegistrationItem(RegistrationItemDto registrationItemDto);
    RegistrationItemDto getRegistrationItemById(Long registrationId, Long termId);
    List<RegistrationItemDto> getRegistrationItemsByRegistrationId(Long registrationId);
    List<RegistrationItemDto> getAllRegistrationItems();
    RegistrationItemDto updateRegistrationItem(Long registrationId, Long termId, RegistrationItemDto updatedRegistrationItem);
    void deleteRegistrationItem(Long registrationId, Long termId);
}
