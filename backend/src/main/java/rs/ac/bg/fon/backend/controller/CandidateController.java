package rs.ac.bg.fon.backend.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import rs.ac.bg.fon.backend.dto.CandidateDto;
import rs.ac.bg.fon.backend.entities.Candidate;
import rs.ac.bg.fon.backend.services.UserService;

import java.net.URI;
import java.util.List;

@CrossOrigin("*")
@RestController
@RequestMapping("/api/candidates")
public class CandidateController {

    private final UserService<CandidateDto> candidateService;

    public CandidateController(@Qualifier("candidateServiceImpl") UserService<CandidateDto> candidateService) {
        this.candidateService = candidateService;
    }

    @PostMapping
    public ResponseEntity<CandidateDto> createCandidate(@RequestBody CandidateDto candidateDto) {
        CandidateDto savedCandidate = candidateService.createUserDto(candidateDto);
        return ResponseEntity
                .created(URI.create("/api/candidates/" + savedCandidate.getId()))
                .body(savedCandidate);
    }

//    @GetMapping
//    public List<Candidate> getAllCandidates() {
//        return null;
//    }
}
