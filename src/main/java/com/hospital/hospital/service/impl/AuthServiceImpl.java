package com.hospital.hospital.service.impl;

import com.hospital.hospital.dto.request.auth.LoginRequestDto;
import com.hospital.hospital.dto.request.auth.RegisterRequestDto;
import com.hospital.hospital.dto.response.auth.LoginResponseDto;
import com.hospital.hospital.exception.ResourceNotFoundException;
import com.hospital.hospital.model.User;
import com.hospital.hospital.repository.UserRepository;
import com.hospital.hospital.security.jwt.JwtUtil;
import com.hospital.hospital.service.AuthService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class AuthServiceImpl implements AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtil jwtUtil;

    @Override
    public void register(RegisterRequestDto requestDto) {
        //Username Duplicate Check

        if(userRepository.existsByUsername(requestDto.getUsername())){
            throw new IllegalArgumentException(
                    "Username Already Exists: " + requestDto.getUsername()
            );
        }

        //Email duplicate check
        if(userRepository.existsByEmail(requestDto.getEmail())){
            throw new IllegalArgumentException(
                    "Email already exists: " + requestDto.getEmail()
            );
        }


        User user = User.builder()
                .username(requestDto.getUsername())
                .password(passwordEncoder.encode(requestDto.getPassword()))
                .email(requestDto.getEmail())
                .role(requestDto.getRole())
                .enabled(true)
                .accountNonLocked(true)
                .build();

        userRepository.save(user);
    }

    @Override
    public LoginResponseDto login(LoginRequestDto requestDto) {

        User user = userRepository.findByUsername(requestDto.getUsername())
                .orElseThrow(() ->
                        new ResourceNotFoundException("Invalid username or password")
                );

        if (!passwordEncoder.matches(
                requestDto.getPassword(),
                user.getPassword()
        )) {
            throw new IllegalArgumentException("Invalid username or password");
        }


        String token = jwtUtil.generateToken(
                user.getUsername(),
                user.getRole().name()
        );

        return LoginResponseDto.builder()
                .username(user.getUsername())
                .role(user.getRole().name())
                .token(token)
                .build();
    }

}
