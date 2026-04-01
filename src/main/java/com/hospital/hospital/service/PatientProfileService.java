package com.hospital.hospital.service;

import com.hospital.hospital.dto.request.patient.PatientProfileUpdateRequestDto;
import com.hospital.hospital.dto.response.patient.PatientProfileResponseDto;

public interface PatientProfileService {
    PatientProfileResponseDto getPatientProfile(Long patientId);
    PatientProfileResponseDto updatePatientProfile(Long patientId, PatientProfileUpdateRequestDto requestDto);
}
