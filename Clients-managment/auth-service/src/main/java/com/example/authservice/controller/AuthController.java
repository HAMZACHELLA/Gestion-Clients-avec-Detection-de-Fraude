package com.example.authservice.controller;
import com.example.authservice.dto.LoginRequestDto;
import com.example.authservice.dto.LoginResponseDto;
import com.example.authservice.dto.RegisterRequestDto;
import com.example.authservice.kafka.UserRegisteredEvent;
import com.example.authservice.kafka.UserRegisteredProducer;
import com.example.authservice.service.AuthService;

import io.swagger.v3.oas.annotations.Operation;
import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RestController;
import java.util.Optional;


@RestController
public class AuthController {

    
    private final AuthService authService;
    private final UserRegisteredProducer userRegisteredProducer;

    public AuthController(AuthService authService, UserRegisteredProducer userRegisteredProducer) {
        this.authService = authService;
        this.userRegisteredProducer = userRegisteredProducer;
    }

    @Operation(summary = "Authenticate user and return JWT token")
    @PostMapping("/login")
    public ResponseEntity<LoginResponseDto> login(@Valid @RequestBody LoginRequestDto loginRequestDto) {
        Optional<String> token = authService.authenticate(loginRequestDto);

        if (token.isEmpty()) {
            return ResponseEntity.status(401).build();
        }
        String jwtToken = token.get();
        
        return ResponseEntity.ok(new LoginResponseDto(jwtToken));
    }

    @Operation(summary = "validate JWT token")
    @GetMapping("/validate")
    public ResponseEntity<Void> validateToken(
            @RequestHeader("Authorization") String authHeader) {

            if(authHeader == null || !authHeader.startsWith("Bearer ")) {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
            }
        
        return authService.validateToken(authHeader.substring(7)) 
            ? ResponseEntity.ok().build() 
            : ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
    }

    @Operation(summary = "Register a user and publish a Kafka event")
    @PostMapping("/auth/register")
    public ResponseEntity<Void> register(@Valid @RequestBody RegisterRequestDto registerRequestDto) {
        UserRegisteredEvent event = new UserRegisteredEvent(
            registerRequestDto.getUsername(),
            registerRequestDto.getEmail(),
            registerRequestDto.getAddress(),
            registerRequestDto.getDateOfBirth()
        );
        userRegisteredProducer.publish(event);
        return ResponseEntity.accepted().build();
    }

}
