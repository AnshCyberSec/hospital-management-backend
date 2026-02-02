package com.hospital.hospital.controller;

import com.hospital.hospital.dto.request.auth.LoginRequestDto;
import com.hospital.hospital.dto.request.auth.RegisterRequestDto;
import com.hospital.hospital.dto.response.auth.LoginResponseDto;
import com.hospital.hospital.service.AuthService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;

    // REGISTER USER
    @PostMapping("/register")
    public ResponseEntity<String> register(
            @Valid
            @RequestBody RegisterRequestDto requestDto) {

        authService.register(requestDto);
        return new ResponseEntity<>("User registered successfully", HttpStatus.CREATED);
    }

    // LOGIN USER
    @PostMapping("/login")
    public ResponseEntity<LoginResponseDto> login(
            @Valid
            @RequestBody LoginRequestDto requestDto) {

        LoginResponseDto response = authService.login(requestDto);
        return ResponseEntity.ok(response);
    }
}
