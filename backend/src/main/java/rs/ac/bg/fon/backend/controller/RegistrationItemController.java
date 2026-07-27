package rs.ac.bg.fon.backend.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import rs.ac.bg.fon.backend.dto.RegistrationItemDto;
import rs.ac.bg.fon.backend.services.RegistrationItemService;

import java.net.URI;
import java.util.List;

@CrossOrigin("*")
@RestController
@RequestMapping("/api/registration-items")
public class RegistrationItemController {

    private final RegistrationItemService registrationItemService;

    public RegistrationItemController(RegistrationItemService registrationItemService) {
        this.registrationItemService = registrationItemService;
    }

    @PostMapping
    public ResponseEntity<RegistrationItemDto> createRegistrationItem(@RequestBody RegistrationItemDto registrationItemDto) {
        RegistrationItemDto savedRegistrationItem = registrationItemService.createRegistrationItem(registrationItemDto);
        return ResponseEntity
                .created(URI.create("/api/registration-items/"
                        + savedRegistrationItem.getRegistrationId() + "/" + savedRegistrationItem.getTermId()))
                .body(savedRegistrationItem);
    }

    @GetMapping("/{registrationId}/{termId}")
    public ResponseEntity<RegistrationItemDto> getRegistrationItemById(
            @PathVariable Long registrationId,
            @PathVariable Long termId
    ) {
        return ResponseEntity.ok(registrationItemService.getRegistrationItemById(registrationId, termId));
    }

    @GetMapping("/registration/{registrationId}")
    public ResponseEntity<List<RegistrationItemDto>> getRegistrationItemsByRegistrationId(@PathVariable Long registrationId) {
        return ResponseEntity.ok(registrationItemService.getRegistrationItemsByRegistrationId(registrationId));
    }

    @GetMapping
    public ResponseEntity<List<RegistrationItemDto>> getAllRegistrationItems() {
        return ResponseEntity.ok(registrationItemService.getAllRegistrationItems());
    }

    @PutMapping("/{registrationId}/{termId}")
    public ResponseEntity<RegistrationItemDto> updateRegistrationItem(
            @PathVariable Long registrationId,
            @PathVariable Long termId,
            @RequestBody RegistrationItemDto registrationItemDto
    ) {
        return ResponseEntity.ok(registrationItemService.updateRegistrationItem(registrationId, termId, registrationItemDto));
    }

    @DeleteMapping("/{registrationId}/{termId}")
    public ResponseEntity<Void> deleteRegistrationItem(
            @PathVariable Long registrationId,
            @PathVariable Long termId
    ) {
        registrationItemService.deleteRegistrationItem(registrationId, termId);
        return ResponseEntity.noContent().build();
    }
}
