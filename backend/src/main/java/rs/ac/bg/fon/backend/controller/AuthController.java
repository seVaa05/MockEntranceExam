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

    private static final org.slf4j.Logger log = org.slf4j.LoggerFactory.getLogger(AuthController.class);

    private final AuthService authService;
    private final rs.ac.bg.fon.backend.services.EmailVerificationService emailVerificationService;
    private final rs.ac.bg.fon.backend.services.LoginExchangeService loginExchangeService;
    private final String frontendUrl;

    public AuthController(AuthService authService, rs.ac.bg.fon.backend.services.EmailVerificationService emailVerificationService, rs.ac.bg.fon.backend.services.LoginExchangeService loginExchangeService, @org.springframework.beans.factory.annotation.Value("${app.frontend-url:http://localhost:5173}") String frontendUrl) {
        this.authService = authService;
        this.emailVerificationService = emailVerificationService;
        this.loginExchangeService = loginExchangeService;
        this.frontendUrl = frontendUrl;
    }

    @PostMapping("/login")
    public ResponseEntity<LoginResponseDto> login(@RequestBody LoginRequestDto loginRequestDto) {
        return ResponseEntity.ok(authService.login(loginRequestDto));
    }

    @GetMapping("/verify-email")
    public ResponseEntity<Void> verifyEmail(@org.springframework.web.bind.annotation.RequestParam String token) {
        // verify token and then redirect to frontend with verified flag or one-time code
        try {
            log.info("verifyEmail: received request (masked token)");
            String oneTimeCode = emailVerificationService.verifyToken(token);
            log.info("verifyEmail: verification service returned one-time code (not logged)");
            // redirect with code param
            String url = frontendUrl + "/register?code=" + oneTimeCode;
            log.info("verifyEmail: redirecting to frontend");
            return ResponseEntity.status(302).header("Location", url).build();
        } catch (IllegalArgumentException ex) {
            log.info("verifyEmail: verification failed: {}", ex.getMessage());
            // redirect with failure flag
            return ResponseEntity.status(302).header("Location", frontendUrl + "/register?verified=false").build();
        }
    }

    @PostMapping("/exchange-verification-code")
    public ResponseEntity<LoginResponseDto> exchangeVerificationCode(@RequestBody java.util.Map<String, String> body) {
        String code = body.get("code");
        if (code == null || code.isBlank()) return ResponseEntity.badRequest().build();
        LoginResponseDto resp = loginExchangeService.exchangeCode(code);
        return ResponseEntity.ok(resp);
    }
}


