package com.hospital.hospital.mapper;

import com.hospital.hospital.dto.request.patient.PatientRequestDto;
import com.hospital.hospital.dto.response.patient.PatientResponseDto;
import com.hospital.hospital.model.Patient;
import com.hospital.hospital.model.User;

public class PatientMapper {

    private PatientMapper() {
    }

    // For creating patient WITHOUT user (Admin/Receptionist creates)
    public static Patient mapToPatientEntity(PatientRequestDto dto) {
        return Patient.builder()
                .name(dto.getName())
                .age(dto.getAge())
                .gender(dto.getGender())
                .phone(dto.getPhone())
                .email(dto.getEmail())
                .address(dto.getAddress())
                .active(true)
                // user will be set separately
                .build();
    }

    // For creating patient WITH user (Patient self-registration)
    public static Patient mapToPatientEntityWithUser(PatientRequestDto dto, User user) {
        return Patient.builder()
                .name(dto.getName())
                .age(dto.getAge())
                .gender(dto.getGender())
                .phone(dto.getPhone())
                .email(dto.getEmail())
                .address(dto.getAddress())
                .active(true)
                .user(user)
                .build();
    }

    public static PatientResponseDto mapToPatientResponseDto(Patient patient) {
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