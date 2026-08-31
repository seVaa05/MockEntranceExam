package rs.ac.bg.fon.backend.services.impl;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import rs.ac.bg.fon.backend.dto.LoginRequestDto;
import rs.ac.bg.fon.backend.dto.LoginResponseDto;
import rs.ac.bg.fon.backend.entities.User;
import rs.ac.bg.fon.backend.exception.InvalidLoginException;
import rs.ac.bg.fon.backend.exception.UserNotFoundException;
import rs.ac.bg.fon.backend.repository.UserRepository;
import rs.ac.bg.fon.backend.security.JwtService;
import rs.ac.bg.fon.backend.services.AuthService;

import java.util.Objects;

@Service
public class AuthServiceImpl implements AuthService {

    private final UserRepository userRepository;
    private final JwtService jwtService;

    public AuthServiceImpl(UserRepository userRepository, JwtService jwtService) {
        this.userRepository = userRepository;
        this.jwtService = jwtService;
    }

    @Override
    @Transactional(readOnly = true)
    public LoginResponseDto login(LoginRequestDto loginRequestDto) {
        if (loginRequestDto == null || loginRequestDto.getEmail() == null || loginRequestDto.getPassword() == null) {
            throw new InvalidLoginException();
        }

        User user = userRepository.findByEmail(loginRequestDto.getEmail())
                .orElseThrow(UserNotFoundException::new);

        if (!Objects.equals(user.getPassword(), loginRequestDto.getPassword())) {
            throw new InvalidLoginException();
        }

        if (!user.isEmailVerified()) {
            throw new rs.ac.bg.fon.backend.exception.EmailNotVerifiedException(user.getEmail());
        }

        String token = jwtService.generateToken(user);

        return new LoginResponseDto(
                user.getId(),
                user.getFirstName(),
                user.getLastName(),
                user.getEmail(),
                user.getClassName(),
                token
        );
    }
}
