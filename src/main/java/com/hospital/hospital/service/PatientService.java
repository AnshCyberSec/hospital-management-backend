package com.hospital.hospital.service;

import com.hospital.hospital.dto.request.patient.PatientRequestDto;
import com.hospital.hospital.dto.response.patient.PatientResponseDto;
import org.springframework.data.domain.Page;

public interface PatientService {
    PatientResponseDto createPatient(PatientRequestDto requestDto);

    PatientResponseDto getPatientById(Long patientId);

    PatientResponseDto updatePatient(Long patientId,PatientRequestDto requestDto);

    void deletePatient(long patientId);

    Page<PatientResponseDto> getAllPatients(int page,int size,String sortBy,String direction);
}
