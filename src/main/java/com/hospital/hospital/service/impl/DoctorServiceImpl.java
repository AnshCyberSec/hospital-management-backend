package com.hospital.hospital.service.impl;

import com.hospital.hospital.dto.request.doctor.DoctorRequestDto;
import com.hospital.hospital.dto.response.doctor.DoctorResponseDto;
import com.hospital.hospital.exception.ResourceNotFoundException;
import com.hospital.hospital.mapper.DoctorMapper;
import com.hospital.hospital.model.Doctor;
import com.hospital.hospital.repository.DoctorRepository;
import com.hospital.hospital.service.DoctorService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class DoctorServiceImpl implements DoctorService {

    private final DoctorRepository doctorRepository;

    @Override
    public DoctorResponseDto createDoctor(DoctorRequestDto requestDto) {
        if (doctorRepository.existsByEmail(requestDto.getEmail())) {
            throw new IllegalArgumentException("Doctor already exists with email: " + requestDto.getEmail());
        }

        if (doctorRepository.existsByPhone(requestDto.getPhone())) {
            throw new IllegalArgumentException("Doctor already exists with phone: " + requestDto.getPhone());
        }

            Doctor doctor = DoctorMapper.mapToDoctorEntity(requestDto);

            Doctor savedDoctor = doctorRepository.save(doctor);


            return DoctorMapper.mapToDoctorResponseDto(savedDoctor);

    }


    @Override
    public DoctorResponseDto getDoctorById(Long doctorId) {
       Doctor doctor =  doctorRepository.findByIdAndActiveTrue(doctorId)
                .orElseThrow(() -> new ResourceNotFoundException("Doctor not found with id: " + doctorId));

        return DoctorMapper.mapToDoctorResponseDto(doctor);
    }

    @Override
    public DoctorResponseDto updateDoctor(Long doctorId, DoctorRequestDto requestDto) {
       Doctor existingDoctor =  doctorRepository.findByIdAndActiveTrue(doctorId)
                .orElseThrow(()-> new ResourceNotFoundException("Doctor not found with id: " + doctorId));

        if(requestDto.getName() != null){
            existingDoctor.setName(requestDto.getName());
        }

        if(requestDto.getSpecialization() != null){
            existingDoctor.setSpecialization(requestDto.getSpecialization());
        }

        if(requestDto.getExperienceYears() != null){
            existingDoctor.setExperienceYears(requestDto.getExperienceYears());
        }


        //For Duplicate

        if(requestDto.getEmail() != null && !requestDto.getEmail().equals(existingDoctor.getEmail())){
            if (doctorRepository.existsByEmail(requestDto.getEmail())){
                throw new IllegalArgumentException("Doctor exists with email: " + requestDto.getEmail());
            }
            existingDoctor.setEmail(requestDto.getEmail());
        }
        if(requestDto.getPhone() != null && !requestDto.getPhone().equals(existingDoctor.getPhone())){
            if (doctorRepository.existsByPhone(requestDto.getPhone())){
                throw new IllegalArgumentException("Doctor already exists with phone: " + requestDto.getPhone());
            }
            existingDoctor.setPhone(requestDto.getPhone());
        }

       Doctor updatedDoctor =  doctorRepository.save(existingDoctor);
        return DoctorMapper.mapToDoctorResponseDto(updatedDoctor);
    }

    @Override
    public void deleteDoctor(Long doctorId) {
          Doctor doctor =   doctorRepository.findByIdAndActiveTrue(doctorId)
                    .orElseThrow(()-> new ResourceNotFoundException("Doctor not found with id: " + doctorId));

          doctor.setActive(false);
          doctorRepository.save(doctor);
    }

    @Override
    public Page<DoctorResponseDto> getAllDoctors(int page, int size,String sortBy,String direction) {

        Sort sort = direction.equalsIgnoreCase("desc")
                ? Sort.by(sortBy).descending()
                : Sort.by(sortBy).ascending();

       Pageable pageable = PageRequest.of(page,size,sort);

      Page<Doctor> doctorPage =  doctorRepository.findAll(pageable);

      return doctorPage.map(DoctorMapper::mapToDoctorResponseDto);
    }
}
