package com.hospital.hospital.service.impl;

import com.hospital.hospital.dto.request.auth.ForgotPasswordRequestDto;
import com.hospital.hospital.dto.request.auth.ResetPasswordRequestDto;
import com.hospital.hospital.dto.request.auth.VerifyOtpRequestDto;
import com.hospital.hospital.dto.response.auth.ForgotPasswordResponseDto;
import com.hospital.hospital.exception.ResourceNotFoundException;
import com.hospital.hospital.model.User;
import com.hospital.hospital.repository.UserRepository;
import com.hospital.hospital.service.EmailService;
import com.hospital.hospital.service.ForgotPasswordService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.security.SecureRandom;

@Service
@RequiredArgsConstructor
public class ForgotPasswordServiceImpl implements ForgotPasswordService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final EmailService emailService;
    private final OtpStorageService otpStorageService;

    private static final SecureRandom secureRandom = new SecureRandom();

    private String generateOtp() {
        return String.format("%06d", secureRandom.nextInt(1000000));
    }

    @Override
    public ForgotPasswordResponseDto sendOtp(ForgotPasswordRequestDto requestDto) {
        // Check if user exists with given email
        User user = userRepository.findByEmail(requestDto.getEmail())
                .orElseThrow(() -> new ResourceNotFoundException("User not found with email: " + requestDto.getEmail()));

        // Generate OTP
        String otp = generateOtp();

        // Store OTP
        otpStorageService.storeOtp(requestDto.getEmail(), otp);

        // Send email with OTP
        emailService.sendOtpEmail(requestDto.getEmail(), otp);

        return ForgotPasswordResponseDto.builder()
                .message("OTP sent successfully to your email")
                .email(requestDto.getEmail())
                .otpSent(true)
                .build();
    }

    @Override
    public boolean verifyOtp(VerifyOtpRequestDto requestDto) {
        // Check if OTP exists
        if (!otpStorageService.validateOtp(requestDto.getEmail(), requestDto.getOtp())) {
            throw new IllegalArgumentException("Invalid OTP");
        }

        // Check if OTP is expired
        if (otpStorageService.isOtpExpired(requestDto.getEmail())) {
            otpStorageService.removeOtp(requestDto.getEmail());
            throw new IllegalArgumentException("OTP has expired. Please request a new one.");
        }

        return true;
    }

    @Override
    @Transactional
    public void resetPassword(ResetPasswordRequestDto requestDto) {
        // Verify OTP first
        VerifyOtpRequestDto verifyRequest = new VerifyOtpRequestDto();
        verifyRequest.setEmail(requestDto.getEmail());
        verifyRequest.setOtp(requestDto.getOtp());

        if (!verifyOtp(verifyRequest)) {
            throw new IllegalArgumentException("Invalid OTP");
        }

        // Find user
        User user = userRepository.findByEmail(requestDto.getEmail())
                .orElseThrow(() -> new ResourceNotFoundException("User not found with email: " + requestDto.getEmail()));

        // Update password
        user.setPassword(passwordEncoder.encode(requestDto.getNewPassword()));
        userRepository.save(user);

        // Remove OTP after successful reset
        otpStorageService.removeOtp(requestDto.getEmail());
    }
}