package rs.ac.bg.fon.backend.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import rs.ac.bg.fon.backend.dto.UserDto;
import rs.ac.bg.fon.backend.services.UserService;

import java.net.URI;

public abstract class UserController<T extends UserDto> {

    private final UserService<T> userService;
    private final String path;

    protected UserController(UserService<T> userService, String path) {
        this.userService = userService;
        this.path = path;
    }

    @PostMapping
    public ResponseEntity<T> createUser(@RequestBody T userDto) {
        T savedUser = userService.createUserDto(userDto);
        return ResponseEntity
                .created(URI.create("/api/" + path + "/" + savedUser.getId()))
                .body(savedUser);
    }

}
