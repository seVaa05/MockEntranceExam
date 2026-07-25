package rs.ac.bg.fon.backend.services;

import rs.ac.bg.fon.backend.dto.LoginRequestDto;
import rs.ac.bg.fon.backend.dto.LoginResponseDto;

public interface AuthService {
    LoginResponseDto login(LoginRequestDto loginRequestDto);
}
