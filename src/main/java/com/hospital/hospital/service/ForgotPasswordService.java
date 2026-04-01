package com.hospital.hospital.service;

import com.hospital.hospital.dto.request.auth.ForgotPasswordRequestDto;
import com.hospital.hospital.dto.request.auth.ResetPasswordRequestDto;
import com.hospital.hospital.dto.request.auth.VerifyOtpRequestDto;
import com.hospital.hospital.dto.response.auth.ForgotPasswordResponseDto;

public interface ForgotPasswordService {
    ForgotPasswordResponseDto sendOtp(ForgotPasswordRequestDto requestDto);

    boolean verifyOtp(VerifyOtpRequestDto requestDto);

    void resetPassword(ResetPasswordRequestDto requestDto);
}
