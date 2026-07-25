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
import rs.ac.bg.fon.backend.dto.TermDto;
import rs.ac.bg.fon.backend.services.TermService;

import java.net.URI;
import java.util.List;

@CrossOrigin("*")
@RestController
@RequestMapping("/api/terms")
public class TermController {

    private final TermService termService;

    public TermController(TermService termService) {
        this.termService = termService;
    }

    @PostMapping
    public ResponseEntity<TermDto> createTerm(@RequestBody TermDto termDto) {
        TermDto savedTerm = termService.createTerm(termDto);
        return ResponseEntity
                .created(URI.create("/api/terms/" + savedTerm.getId()))
                .body(savedTerm);
    }

    @GetMapping("/{id}")
    public ResponseEntity<TermDto> getTermById(@PathVariable Long id) {
        return ResponseEntity.ok(termService.getTermById(id));
    }

    @GetMapping
    public ResponseEntity<List<TermDto>> getAllTerms() {
        return ResponseEntity.ok(termService.getAllTerms());
    }

    @PutMapping("/{id}")
    public ResponseEntity<TermDto> updateTerm(@PathVariable Long id, @RequestBody TermDto termDto) {
        return ResponseEntity.ok(termService.updateTerm(id, termDto));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteTerm(@PathVariable Long id) {
        termService.deleteTerm(id);
        return ResponseEntity.noContent().build();
    }
}
