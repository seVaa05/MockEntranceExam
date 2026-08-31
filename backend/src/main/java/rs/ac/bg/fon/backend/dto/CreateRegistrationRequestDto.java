package rs.ac.bg.fon.backend.dto;

import lombok.Getter;
import lombok.Setter;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

@Getter
@Setter
public class CreateRegistrationRequestDto implements Serializable {
    private static final long serialVersionUID = 1L;

    private Long candidateId;
    private List<RegistrationItemDto> items = new ArrayList<>();

    public CreateRegistrationRequestDto() {
    }

    public CreateRegistrationRequestDto(Long candidateId, List<RegistrationItemDto> items) {
        this.candidateId = candidateId;
        this.items = items;
    }
}
