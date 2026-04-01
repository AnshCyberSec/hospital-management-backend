package com.hospital.hospital.controller;

import com.hospital.hospital.dto.request.auth.ForgotPasswordRequestDto;
import com.hospital.hospital.dto.request.auth.ResetPasswordRequestDto;
import com.hospital.hospital.dto.request.auth.VerifyOtpRequestDto;
import com.hospital.hospital.dto.response.auth.ForgotPasswordResponseDto;
import com.hospital.hospital.service.ForgotPasswordService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class ForgotPasswordController {

    private final ForgotPasswordService forgotPasswordService;

    /**
     * Step 1: Send OTP to email
     * POST /api/auth/forgot-password
     */
    @PostMapping("/forgot-password")
    public ResponseEntity<ForgotPasswordResponseDto> forgotPassword(
            @Valid @RequestBody ForgotPasswordRequestDto requestDto) {
        ForgotPasswordResponseDto response = forgotPasswordService.sendOtp(requestDto);
        return ResponseEntity.ok(response);
    }

    /**
     * Step 2: Verify OTP
     * POST /api/auth/verify-otp
     */
    @PostMapping("/verify-otp")
    public ResponseEntity<String> verifyOtp(@Valid @RequestBody VerifyOtpRequestDto requestDto) {
        forgotPasswordService.verifyOtp(requestDto);
        return ResponseEntity.ok("OTP verified successfully");
    }

    /**
     * Step 3: Reset password
     * POST /api/auth/reset-password
     */
    @PostMapping("/reset-password")
    public ResponseEntity<String> resetPassword(@Valid @RequestBody ResetPasswordRequestDto requestDto) {
        forgotPasswordService.resetPassword(requestDto);
        return ResponseEntity.ok("Password reset successfully");
    }
}