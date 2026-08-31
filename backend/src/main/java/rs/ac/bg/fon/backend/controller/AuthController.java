package rs.ac.bg.fon.backend.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import rs.ac.bg.fon.backend.dto.LoginRequestDto;
import rs.ac.bg.fon.backend.dto.LoginResponseDto;
import rs.ac.bg.fon.backend.services.AuthService;

@CrossOrigin("*")
@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthService authService;
    private final rs.ac.bg.fon.backend.services.EmailVerificationService emailVerificationService;

    public AuthController(AuthService authService, rs.ac.bg.fon.backend.services.EmailVerificationService emailVerificationService) {
        this.authService = authService;
        this.emailVerificationService = emailVerificationService;
    }

    @PostMapping("/login")
    public ResponseEntity<LoginResponseDto> login(@RequestBody LoginRequestDto loginRequestDto) {
        return ResponseEntity.ok(authService.login(loginRequestDto));
    }

    @GetMapping("/verify-email")
    public ResponseEntity<Void> verifyEmail(@org.springframework.web.bind.annotation.RequestParam String token) {
        // verify token and then redirect to frontend with verified flag
        try {
            emailVerificationService.verifyToken(token);
        } catch (IllegalArgumentException ex) {
            // redirect with failure flag
            return ResponseEntity.status(302).header("Location", "http://localhost:5173/register?verified=false").build();
        }
        return ResponseEntity.status(302).header("Location", "http://localhost:5173/register?verified=true").build();
    }
}

