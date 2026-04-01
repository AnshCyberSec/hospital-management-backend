package com.hospital.hospital.mapper;

import com.hospital.hospital.dto.response.patient.PatientDoctorResponseDto;
import com.hospital.hospital.model.Doctor;

public class PatientDoctorMapper {

    private PatientDoctorMapper() {
        // Private constructor to prevent instantiation
    }

    public static PatientDoctorResponseDto mapToResponseDto(Doctor doctor) {
        if (doctor == null) {
            return null;
        }

        return PatientDoctorResponseDto.builder()
                .doctorId(doctor.getId())
                .name(doctor.getName())
                .specialization(doctor.getSpecialization())
                .experienceYears(doctor.getExperienceYears())
                .email(doctor.getEmail())
                .phone(doctor.getPhone())
                .active(doctor.getActive())
                .build();
    }
}