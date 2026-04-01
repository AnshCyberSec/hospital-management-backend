package com.hospital.hospital.service.impl;

import com.hospital.hospital.common.enums.Role;
import com.hospital.hospital.dto.request.doctor.DoctorRequestDto;
import com.hospital.hospital.dto.response.doctor.DoctorResponseDto;
import com.hospital.hospital.exception.ResourceNotFoundException;
import com.hospital.hospital.mapper.DoctorMapper;
import com.hospital.hospital.model.Doctor;
import com.hospital.hospital.model.User;
import com.hospital.hospital.repository.DoctorRepository;
import com.hospital.hospital.repository.UserRepository;
import com.hospital.hospital.service.DoctorService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class DoctorServiceImpl implements DoctorService {

    private final DoctorRepository doctorRepository;
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    @Transactional
    public DoctorResponseDto createDoctor(DoctorRequestDto requestDto) {
        if (doctorRepository.existsByEmail(requestDto.getEmail())) {
            throw new IllegalArgumentException("Doctor already exists with email: " + requestDto.getEmail());
        }

        if (doctorRepository.existsByPhone(requestDto.getPhone())) {
            throw new IllegalArgumentException("Doctor already exists with phone: " + requestDto.getPhone());
        }

        // Create User account for doctor
        String username = requestDto.getName().toLowerCase().replaceAll("\\s+", "_");
        String baseUsername = username;
        int counter = 1;
        while (userRepository.existsByUsername(username)) {
            username = baseUsername + counter;
            counter++;
        }

        User user = User.builder()
                .username(username)
                .password(passwordEncoder.encode("doctor123")) // Default password, change on first login
                .email(requestDto.getEmail())
                .role(Role.DOCTOR)
                .enabled(true)
                .accountNonLocked(true)
                .build();

        User savedUser = userRepository.save(user);

        Doctor doctor = DoctorMapper.mapToDoctorEntity(requestDto);
        doctor.setUser(savedUser); // Set user reference

        Doctor savedDoctor = doctorRepository.save(doctor);
        return DoctorMapper.mapToDoctorResponseDto(savedDoctor);
    }

    @Override
    public DoctorResponseDto getDoctorById(Long doctorId) {
        Doctor doctor = doctorRepository.findByIdAndActiveTrue(doctorId)
                .orElseThrow(() -> new ResourceNotFoundException("Doctor not found with id: " + doctorId));
        return DoctorMapper.mapToDoctorResponseDto(doctor);
    }

    @Override
    public DoctorResponseDto updateDoctor(Long doctorId, DoctorRequestDto requestDto) {
        Doctor existingDoctor = doctorRepository.findByIdAndActiveTrue(doctorId)
                .orElseThrow(() -> new ResourceNotFoundException("Doctor not found with id: " + doctorId));

        if (requestDto.getName() != null) {
            existingDoctor.setName(requestDto.getName());
        }

        if (requestDto.getSpecialization() != null) {
            existingDoctor.setSpecialization(requestDto.getSpecialization());
        }

        if (requestDto.getExperienceYears() != null) {
            existingDoctor.setExperienceYears(requestDto.getExperienceYears());
        }

        if (requestDto.getEmail() != null && !requestDto.getEmail().equals(existingDoctor.getEmail())) {
            if (doctorRepository.existsByEmail(requestDto.getEmail())) {
                throw new IllegalArgumentException("Doctor exists with email: " + requestDto.getEmail());
            }
            existingDoctor.setEmail(requestDto.getEmail());
            // Also update user email
            if (existingDoctor.getUser() != null) {
                existingDoctor.getUser().setEmail(requestDto.getEmail());
                userRepository.save(existingDoctor.getUser());
            }
        }

        if (requestDto.getPhone() != null && !requestDto.getPhone().equals(existingDoctor.getPhone())) {
            if (doctorRepository.existsByPhone(requestDto.getPhone())) {
                throw new IllegalArgumentException("Doctor already exists with phone: " + requestDto.getPhone());
            }
            existingDoctor.setPhone(requestDto.getPhone());
        }

        Doctor updatedDoctor = doctorRepository.save(existingDoctor);
        return DoctorMapper.mapToDoctorResponseDto(updatedDoctor);
    }

    @Override
    public void deleteDoctor(Long doctorId) {
        Doctor doctor = doctorRepository.findByIdAndActiveTrue(doctorId)
                .orElseThrow(() -> new ResourceNotFoundException("Doctor not found with id: " + doctorId));

        doctor.setActive(false);
        doctorRepository.save(doctor);
    }

    @Override
    public Page<DoctorResponseDto> getAllDoctors(int page, int size, String sortBy, String direction) {
        Sort sort = direction.equalsIgnoreCase("desc")
                ? Sort.by(sortBy).descending()
                : Sort.by(sortBy).ascending();

        Pageable pageable = PageRequest.of(page, size, sort);
        Page<Doctor> doctorPage = doctorRepository.findAll(pageable);
        return doctorPage.map(DoctorMapper::mapToDoctorResponseDto);
    }
}