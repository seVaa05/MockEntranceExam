package rs.ac.bg.fon.backend.dto;

import lombok.Getter;
import lombok.Setter;

import java.io.Serializable;

@Getter
@Setter
public class ExamDto implements Serializable {
    private static final long serialVersionUID = 1L;

    private Long id;
    private String name;
    private String description;

    public ExamDto() {
    }

    public ExamDto(Long id, String name, String description) {
        this.id = id;
        this.name = name;
        this.description = description;
    }
}
