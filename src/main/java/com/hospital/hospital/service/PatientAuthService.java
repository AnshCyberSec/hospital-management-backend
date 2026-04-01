package com.hospital.hospital.service;

import com.hospital.hospital.dto.request.patient.PatientLoginRequestDto;
import com.hospital.hospital.dto.request.patient.PatientRegisterRequestDto;
import com.hospital.hospital.dto.response.patient.PatientLoginResponseDto;

public interface PatientAuthService {
    void register(PatientRegisterRequestDto requestDto);

    PatientLoginResponseDto login(PatientLoginRequestDto requestDto);
}
