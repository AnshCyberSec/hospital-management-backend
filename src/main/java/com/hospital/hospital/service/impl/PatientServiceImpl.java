package com.hospital.hospital.service.impl;

import com.hospital.hospital.dto.request.patient.PatientRequestDto;
import com.hospital.hospital.dto.response.patient.PatientResponseDto;
import com.hospital.hospital.exception.ResourceNotFoundException;
import com.hospital.hospital.mapper.PatientMapper;
import com.hospital.hospital.model.Patient;
import com.hospital.hospital.repository.PatientRepository;
import com.hospital.hospital.service.PatientService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class PatientServiceImpl implements PatientService {
    private final PatientRepository patientRepository;
    @Override
    public PatientResponseDto createPatient(PatientRequestDto requestDto) {
        //Duplicate Email Check
        if(patientRepository.existsByEmail(requestDto.getEmail())){
            throw new IllegalArgumentException("Patient already exists with email: " + requestDto.getEmail());
        }

        //duplicate phone check
        if(patientRepository.existsByPhone(requestDto.getPhone())){
            throw new IllegalArgumentException("Patient already exists with phone: " + requestDto.getPhone());
        }

       Patient patient =  PatientMapper.mapToPatientEntity(requestDto);

       Patient savedPatient =  patientRepository.save(patient);

       return PatientMapper.mapToPatientResponseDto(savedPatient);
    }

    @Override
    public PatientResponseDto getPatientById(Long patientId) {
        Patient patient = patientRepository.findByIdAndActiveTrue(patientId)
                .orElseThrow(()-> new ResourceNotFoundException("Patient not found with id: " + patientId));

        return PatientMapper.mapToPatientResponseDto(patient);
    }

    @Override
    public PatientResponseDto updatePatient(Long patientId, PatientRequestDto requestDto) {
        Patient existingPatient = patientRepository.findByIdAndActiveTrue(patientId)
                .orElseThrow(()-> new ResourceNotFoundException("Patient not found with id: " + patientId));


        if(requestDto.getName() != null){
            existingPatient.setName(requestDto.getName());
        }

        if(requestDto.getAge() != null){
            existingPatient.setAge(requestDto.getAge());
        }

        if (requestDto.getGender() != null){
            existingPatient.setGender(requestDto.getGender());
        }

        if(requestDto.getAddress() != null){
            existingPatient.setAddress(requestDto.getAddress());
        }


        if(requestDto.getEmail() != null && !requestDto.getEmail().equals(existingPatient.getEmail())) {

            if (patientRepository.existsByEmail(requestDto.getEmail())) {
                throw new IllegalArgumentException(
                        "Patient already exists with email: " + requestDto.getEmail()
                );
            }
            existingPatient.setEmail(requestDto.getEmail());
        }
            if(requestDto.getPhone() != null && !requestDto.getPhone().equals(existingPatient.getPhone())){
                if(patientRepository.existsByPhone(requestDto.getPhone())){
                    throw new IllegalArgumentException(
                            "Patient already exists with phone: " + requestDto.getPhone()
                    );
                }
                existingPatient.setPhone(requestDto.getPhone());
            }
            Patient updatePatient = patientRepository.save(existingPatient);

            return PatientMapper.mapToPatientResponseDto(updatePatient);
        }




    @Override
    public void deletePatient(long patientId) {
        Patient patient = patientRepository.findByIdAndActiveTrue(patientId)
                .orElseThrow(()-> new ResourceNotFoundException("Patient not found with id: " + patientId));

        patient.setActive(false);
        patientRepository.save(patient);
    }

    @Override
    public Page<PatientResponseDto> getAllPatients(int page, int size, String sortBy, String direction) {
        Sort sort = direction.equalsIgnoreCase("desc")
                ? Sort.by(sortBy).descending()
                : Sort.by(sortBy).ascending();

        Pageable pageable = PageRequest.of(page,size,sort);

        Page<Patient> patientPage = patientRepository.findAll(pageable);

        return patientPage.map(PatientMapper::mapToPatientResponseDto);
    }
}
