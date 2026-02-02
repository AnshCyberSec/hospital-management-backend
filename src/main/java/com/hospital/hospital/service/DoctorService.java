package com.hospital.hospital.service;

import com.hospital.hospital.dto.request.doctor.DoctorRequestDto;
import com.hospital.hospital.dto.response.doctor.DoctorResponseDto;
import org.springframework.data.domain.Page;

public interface DoctorService {
    DoctorResponseDto createDoctor(DoctorRequestDto requestDto);

    DoctorResponseDto getDoctorById(Long doctorId);

    DoctorResponseDto updateDoctor(Long doctorId,DoctorRequestDto requestDto);

    void deleteDoctor(Long DoctorId);

    Page<DoctorResponseDto> getAllDoctors(int page,int size,String sortBy,String direction);
}
