package rs.ac.bg.fon.backend.controller;

import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import rs.ac.bg.fon.backend.dto.CandidateDto;
import rs.ac.bg.fon.backend.services.UserService;

@CrossOrigin("*")
@RestController
@RequestMapping("/api/candidates")
public class CandidateController extends UserController<CandidateDto>{

    public CandidateController(@Qualifier("candidateServiceImpl") UserService<CandidateDto> candidateService) {
        super(candidateService, "candidates");
    }
}
