package com.hospital.hospital.service;

import com.hospital.hospital.dto.response.patient.PatientDoctorResponseDto;

import java.util.List;

public interface PatientDoctorService {
    List<PatientDoctorResponseDto> getAllDoctors();
}
