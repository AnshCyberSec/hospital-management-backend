package com.hospital.hospital.service.impl;

import com.hospital.hospital.common.enums.Role;
import com.hospital.hospital.dto.request.patient.PatientLoginRequestDto;
import com.hospital.hospital.dto.request.patient.PatientRegisterRequestDto;
import com.hospital.hospital.dto.response.patient.PatientLoginResponseDto;
import com.hospital.hospital.exception.ResourceNotFoundException;
import com.hospital.hospital.model.Patient;
import com.hospital.hospital.model.User;
import com.hospital.hospital.repository.PatientRepository;
import com.hospital.hospital.repository.UserRepository;
import com.hospital.hospital.security.jwt.JwtUtil;
import com.hospital.hospital.service.PatientAuthService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class PatientAuthServiceImpl implements PatientAuthService {

    private final UserRepository userRepository;
    private final PatientRepository patientRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtil jwtUtil;

    @Override
    @Transactional
    public void register(PatientRegisterRequestDto requestDto) {
        // Check username uniqueness
        if (userRepository.existsByUsername(requestDto.getUsername())) {
            throw new IllegalArgumentException("Username already exists: " + requestDto.getUsername());
        }

        // Check email uniqueness
        if (userRepository.existsByEmail(requestDto.getEmail())) {
            throw new IllegalArgumentException("Email already exists: " + requestDto.getEmail());
        }

        // Check patient email uniqueness
        if (patientRepository.existsByEmail(requestDto.getEmail())) {
            throw new IllegalArgumentException("Patient with this email already exists");
        }

        // Check patient phone uniqueness
        if (patientRepository.existsByPhone(requestDto.getPhone())) {
            throw new IllegalArgumentException("Patient with this phone already exists");
        }

        // Create User account for patient
        User user = User.builder()
                .username(requestDto.getUsername())
                .password(passwordEncoder.encode(requestDto.getPassword()))
                .email(requestDto.getEmail())
                .role(Role.PATIENT)
                .enabled(true)
                .accountNonLocked(true)
                .build();

        User savedUser = userRepository.save(user);

        // Create Patient profile with user_id set
        Patient patient = Patient.builder()
                .name(requestDto.getName())
                .age(requestDto.getAge())
                .gender(requestDto.getGender())
                .phone(requestDto.getPhone())
                .email(requestDto.getEmail())
                .address(requestDto.getAddress())
                .active(true)
                .user(savedUser)  // FIXED: user set kiya
                .build();

        patientRepository.save(patient);
    }

    @Override
    public PatientLoginResponseDto login(PatientLoginRequestDto requestDto) {
        User user = userRepository.findByUsername(requestDto.getUsername())
                .orElseThrow(() -> new ResourceNotFoundException("Invalid username or password"));

        if (!passwordEncoder.matches(requestDto.getPassword(), user.getPassword())) {
            throw new IllegalArgumentException("Invalid username or password");
        }

        if (user.getRole() != Role.PATIENT) {
            throw new IllegalArgumentException("Invalid credentials. Please use patient login.");
        }

        Patient patient = patientRepository.findByUserId(user.getId())
                .orElseThrow(() -> new ResourceNotFoundException("Patient profile not found"));

        String token = jwtUtil.generateToken(user.getUsername(), user.getRole().name());

        return PatientLoginResponseDto.builder()
                .token(token)
                .username(user.getUsername())
                .role(user.getRole().name())
                .patientId(patient.getId())
                .name(patient.getName())
                .email(patient.getEmail())
                .phone(patient.getPhone())
                .build();
    }
}