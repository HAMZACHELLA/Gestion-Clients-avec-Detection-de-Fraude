package com.example.authservice.service;
import com.example.authservice.dto.LoginRequestDto;
import com.example.authservice.dto.LoginResponseDto;


import java.util.Optional;

import org.springframework.security.crypto.password.PasswordEncoder;

public interface AuthService {

    Optional<String> authenticate(LoginRequestDto loginRequestDTO);

    boolean validateToken(String token);
}
