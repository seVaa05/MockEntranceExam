package rs.ac.bg.fon.backend.controller;


import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import rs.ac.bg.fon.backend.dto.AdministratorDto;
import rs.ac.bg.fon.backend.services.UserService;

@CrossOrigin("*")
@RestController
@RequestMapping("/api/administrators")
public class AdministratorController extends UserController<AdministratorDto> {

    public AdministratorController(@Qualifier("administratorServiceImpl") UserService<AdministratorDto> administratorService) {
        super(administratorService, "administrators");
    }
}
