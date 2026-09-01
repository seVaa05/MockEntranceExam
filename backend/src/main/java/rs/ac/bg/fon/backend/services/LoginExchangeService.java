package rs.ac.bg.fon.backend.services;

import rs.ac.bg.fon.backend.dto.LoginResponseDto;

public interface LoginExchangeService {
    LoginResponseDto exchangeCode(String rawCode);
}
