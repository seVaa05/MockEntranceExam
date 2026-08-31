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
import rs.ac.bg.fon.backend.dto.CreateRegistrationRequestDto;
import rs.ac.bg.fon.backend.dto.RegistrationDto;
import rs.ac.bg.fon.backend.services.RegistrationApprovalService;
import rs.ac.bg.fon.backend.services.RegistrationCreationService;
import rs.ac.bg.fon.backend.services.RegistrationService;

import java.net.URI;
import java.util.List;

@CrossOrigin("*")
@RestController
@RequestMapping("/api/registrations")
public class RegistrationController {

    private final RegistrationService registrationService;
    private final RegistrationCreationService registrationCreationService;
    private final RegistrationApprovalService registrationApprovalService;

    public RegistrationController(
            RegistrationService registrationService,
            RegistrationCreationService registrationCreationService,
            RegistrationApprovalService registrationApprovalService
    ) {
        this.registrationService = registrationService;
        this.registrationCreationService = registrationCreationService;
        this.registrationApprovalService = registrationApprovalService;
    }

    @PostMapping
    public ResponseEntity<RegistrationDto> createRegistration(@RequestBody RegistrationDto registrationDto) {
        RegistrationDto savedRegistration = registrationService.createRegistration(registrationDto);
        return ResponseEntity.created(URI.create("/api/registrations/" + savedRegistration.getId())).body(savedRegistration);
    }

    @PostMapping("/with-items")
    public ResponseEntity<RegistrationDto> createRegistrationWithItems(
            @RequestBody CreateRegistrationRequestDto registrationRequestDto
    ) {
        RegistrationDto savedRegistration = registrationCreationService.createRegistrationWithItems(registrationRequestDto);
        return ResponseEntity.created(URI.create("/api/registrations/" + savedRegistration.getId())).body(savedRegistration);
    }

    @GetMapping("/{id}")
    public ResponseEntity<RegistrationDto> getRegistrationById(@PathVariable Long id) {
        return ResponseEntity.ok(registrationService.getRegistrationById(id));
    }

    @GetMapping
    public ResponseEntity<List<RegistrationDto>> getAllRegistrations() {
        return ResponseEntity.ok(registrationService.getAllRegistrations());
    }

    @GetMapping("/my")
    public ResponseEntity<List<RegistrationDto>> getCurrentCandidateRegistrations() {
        return ResponseEntity.ok(registrationService.getCurrentCandidateRegistrations());
    }

    @PostMapping("/{id}/approve")
    public ResponseEntity<RegistrationDto> approveRegistration(@PathVariable Long id) {
        return ResponseEntity.ok(registrationApprovalService.approveRegistration(id));
    }

    @PutMapping("/{id}")
    public ResponseEntity<RegistrationDto> updateRegistration(@PathVariable Long id, @RequestBody RegistrationDto registrationDto) {
        return ResponseEntity.ok(registrationService.updateRegistration(id, registrationDto));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteRegistration(@PathVariable Long id) {
        registrationService.deleteRegistration(id);
        return ResponseEntity.noContent().build();
    }
}
