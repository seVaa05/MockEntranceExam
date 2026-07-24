package rs.ac.bg.fon.backend.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import rs.ac.bg.fon.backend.dto.UserDto;
import rs.ac.bg.fon.backend.services.UserService;

import java.net.URI;
import java.util.List;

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

    @GetMapping("/{id}")
    public ResponseEntity<T> getUserById(@PathVariable Long id) {
        return ResponseEntity.ok(userService.getUserById(id));
    }

    @GetMapping
    public ResponseEntity<List<T>> getAllUsers() {
        return ResponseEntity.ok(userService.getAllUser());
    }

    @PutMapping("/{id}")
    public ResponseEntity<T> updateUser(@PathVariable Long id, @RequestBody T userDto) {
        return ResponseEntity.ok(userService.updateUser(id, userDto));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteUser(@PathVariable Long id) {
        userService.deleteUser(id);
        return ResponseEntity.noContent().build();
    }

}
