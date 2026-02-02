package com.hospital.hospital.mapper;

import com.hospital.hospital.dto.request.doctor.DoctorRequestDto;
import com.hospital.hospital.dto.response.doctor.DoctorResponseDto;
import com.hospital.hospital.model.Doctor;

public class DoctorMapper {
    private DoctorMapper(){

    }

    public static Doctor mapToDoctorEntity(DoctorRequestDto dto){
        return Doctor.builder()
                .name(dto.getName())
                .specialization(dto.getSpecialization())
                .phone(dto.getPhone())
                .email(dto.getEmail())
                .experienceYears(dto.getExperienceYears())
                .active(true)
                .build();
    }


    public static DoctorResponseDto mapToDoctorResponseDto(Doctor doctor){
        return DoctorResponseDto.builder()
                .id(doctor.getId())
                .name(doctor.getName())
                .specialization(doctor.getSpecialization())
                .phone(doctor.getPhone())
                .email(doctor.getEmail())
                .experienceYears(doctor.getExperienceYears())
                .active(doctor.getActive())
                .build();
    }
}
