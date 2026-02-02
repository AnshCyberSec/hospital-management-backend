package com.hospital.hospital.service;

import com.hospital.hospital.dto.request.auth.LoginRequestDto;
import com.hospital.hospital.dto.request.auth.RegisterRequestDto;
import com.hospital.hospital.dto.response.auth.LoginResponseDto;

public interface AuthService {
    void register(RegisterRequestDto requestDto);

    LoginResponseDto login(LoginRequestDto requestDto);


}
