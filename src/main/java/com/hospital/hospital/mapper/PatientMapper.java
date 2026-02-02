package com.hospital.hospital.mapper;

import com.hospital.hospital.dto.request.patient.PatientRequestDto;
import com.hospital.hospital.dto.response.patient.PatientResponseDto;
import com.hospital.hospital.model.Patient;

public class PatientMapper {
    private PatientMapper(){

    }
    public static Patient mapToPatientEntity(PatientRequestDto dto){
        return Patient.builder()
                .name(dto.getName())
                .age(dto.getAge())
                .gender(dto.getGender())
                .phone(dto.getPhone())
                .email(dto.getEmail())
                .address(dto.getAddress())
                .active(true)
                .build();
    }

    public static PatientResponseDto mapToPatientResponseDto(Patient patient){
        return PatientResponseDto.builder()
                .id(patient.getId())
                .name(patient.getName())
                .age(patient.getAge())
                .gender(patient.getGender())
                .email(patient.getEmail())
                .phone(patient.getPhone())
                .address(patient.getAddress())
                .active(patient.getActive())
                .build();
    }
}
