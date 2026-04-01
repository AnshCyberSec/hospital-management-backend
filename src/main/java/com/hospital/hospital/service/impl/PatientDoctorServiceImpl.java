package com.hospital.hospital.service.impl;

import com.hospital.hospital.dto.response.patient.PatientDoctorResponseDto;
import com.hospital.hospital.mapper.PatientDoctorMapper;
import com.hospital.hospital.model.Doctor;
import com.hospital.hospital.repository.DoctorRepository;
import com.hospital.hospital.service.PatientDoctorService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class PatientDoctorServiceImpl implements PatientDoctorService {

    private final DoctorRepository doctorRepository;

    @Override
    public List<PatientDoctorResponseDto> getAllDoctors() {
        List<Doctor> doctors = doctorRepository.findAll();

        return doctors.stream()
                .filter(Doctor::getActive)
                .map(PatientDoctorMapper::mapToResponseDto)
                .collect(Collectors.toList());
    }
}