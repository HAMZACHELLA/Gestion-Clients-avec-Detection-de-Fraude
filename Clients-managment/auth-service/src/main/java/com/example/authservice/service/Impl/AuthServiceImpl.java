package com.example.authservice.service.Impl;
import java.util.Optional;

import org.springframework.stereotype.Service;

import com.example.authservice.dto.LoginRequestDto;
import com.example.authservice.dto.LoginResponseDto;
import com.example.authservice.model.User;
import com.example.authservice.service.AuthService;
import com.example.authservice.service.UserService;
import org.springframework.security.crypto.password.PasswordEncoder;
import com.example.authservice.util.JwtUtil;

import io.jsonwebtoken.JwtException;

@Service
public class AuthServiceImpl implements AuthService {

    private final UserService userService;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtil jwtUtil;
    

    public AuthServiceImpl(UserService userService, PasswordEncoder passwordEncoder, JwtUtil jwtUtil) {
        this.userService = userService;
        this.passwordEncoder = passwordEncoder;
        this.jwtUtil = jwtUtil;
        
    }

    @Override
    public Optional<String> authenticate(LoginRequestDto loginRequestDTO) {
        Optional<String> token = userService
            .findByEmail(loginRequestDTO.getEmail())
            .filter(u -> passwordEncoder.matches(loginRequestDTO.getPassword(), u.getPassword()))
            .map(u -> jwtUtil.generateToken(u.getEmail(), u.getRole()));

        return token;
    }

    @Override
    public boolean validateToken(String token) {
        try {
            jwtUtil.validateToken(token);
        } catch (JwtException e) {
            return false;
        }
        return true;
    }

}
