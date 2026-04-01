package com.hospital.hospital.service.impl;

import com.hospital.hospital.common.enums.AppointmentStatus;
import com.hospital.hospital.dto.request.appointment.AppointmentRequestDto;
import com.hospital.hospital.dto.response.appointment.AppointmentResponseDto;
import com.hospital.hospital.exception.ResourceNotFoundException;
import com.hospital.hospital.mapper.AppointmentMapper;
import com.hospital.hospital.model.Appointment;
import com.hospital.hospital.model.Doctor;
import com.hospital.hospital.model.Patient;
import com.hospital.hospital.repository.AppointmentRepository;
import com.hospital.hospital.repository.DoctorRepository;
import com.hospital.hospital.repository.PatientRepository;
import com.hospital.hospital.service.AppointmentService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class AppointmentServiceImpl implements AppointmentService {
    private final AppointmentRepository appointmentRepository;
    private final DoctorRepository doctorRepository;
    private final PatientRepository patientRepository;

    @Override
    public AppointmentResponseDto createAppointments(AppointmentRequestDto requestDto) {
        Doctor doctor = doctorRepository.findByIdAndActiveTrue(requestDto.getDoctorId())
                .orElseThrow(() -> new ResourceNotFoundException("Doctor not found with id: " + requestDto.getDoctorId()));

        Patient patient = patientRepository.findByIdAndActiveTrue(requestDto.getPatientId())
                .orElseThrow(() -> new ResourceNotFoundException("Patient not found with id: " + requestDto.getPatientId()));

        boolean slotAlreadyBooked = appointmentRepository.existsByDoctor_IdAndAppointmentDateAndAppointmentTimeAndActiveTrue(
                doctor.getId(),
                requestDto.getAppointmentDate(),
                requestDto.getAppointmentTime()
        );

        if (slotAlreadyBooked) {
            throw new IllegalArgumentException("Appointment slot already booked for this doctor");
        }

        Appointment appointment = AppointmentMapper.mapToAppointmentEntity(requestDto, doctor, patient);
        Appointment savedAppointment = appointmentRepository.save(appointment);
        return AppointmentMapper.mapToAppointmentResponseDto(savedAppointment);
    }

    @Override
    public AppointmentResponseDto getAppointmentById(Long appointmentId) {
        Appointment appointment = appointmentRepository.findByIdAndActiveTrue(appointmentId)
                .orElseThrow(() -> new ResourceNotFoundException("Appointment not found with id: " + appointmentId));
        return AppointmentMapper.mapToAppointmentResponseDto(appointment);
    }

    @Override
    public Page<AppointmentResponseDto> getAppointmentByDoctor(Long doctorId, int page, int size, String sortBy, String direction) {
        if (!doctorRepository.existsById(doctorId)) {
            throw new ResourceNotFoundException("Doctor Not Found with id: " + doctorId);
        }

        // FIXED: direction logic corrected
        Sort sort = direction.equalsIgnoreCase("desc")
                ? Sort.by(sortBy).descending()
                : Sort.by(sortBy).ascending();

        Pageable pageable = PageRequest.of(page, size, sort);

        return appointmentRepository.findByDoctor_IdAndActiveTrue(doctorId, pageable)
                .map(AppointmentMapper::mapToAppointmentResponseDto);
    }

    @Override
    public Page<AppointmentResponseDto> getAppointmentsByPatient(Long patientId, int page, int size, String sortBy, String direction) {
        if (!patientRepository.existsById(patientId)) {
            throw new ResourceNotFoundException("Patient not found with id: " + patientId);
        }

        // FIXED: direction logic corrected
        Sort sort = direction.equalsIgnoreCase("desc")
                ? Sort.by(sortBy).descending()
                : Sort.by(sortBy).ascending();

        Pageable pageable = PageRequest.of(page, size, sort);

        return appointmentRepository.findByPatient_IdAndActiveTrue(patientId, pageable)
                .map(AppointmentMapper::mapToAppointmentResponseDto);
    }

    @Override
    public AppointmentResponseDto cancelAppointments(Long appointmentId) {
        Appointment appointment = appointmentRepository.findByIdAndActiveTrue(appointmentId)
                .orElseThrow(() -> new ResourceNotFoundException("Appointment not found with id: " + appointmentId));

        appointment.setStatus(AppointmentStatus.CANCELLED);
        return AppointmentMapper.mapToAppointmentResponseDto(appointmentRepository.save(appointment));
    }

    @Override
    public AppointmentResponseDto completeAppointment(Long appointmentId) {
        Appointment appointment = appointmentRepository.findByIdAndActiveTrue(appointmentId)
                .orElseThrow(() -> new ResourceNotFoundException("Appointment not found with id: " + appointmentId));

        appointment.setStatus(AppointmentStatus.COMPLETED);
        return AppointmentMapper.mapToAppointmentResponseDto(appointmentRepository.save(appointment));
    }

    @Override
    public Page<AppointmentResponseDto> getAllAppointments(int page, int size, String sortBy, String direction) {
        // FIXED: direction logic corrected
        Sort sort = direction.equalsIgnoreCase("desc")
                ? Sort.by(sortBy).descending()
                : Sort.by(sortBy).ascending();

        Pageable pageable = PageRequest.of(page, size, sort);

        return appointmentRepository.findAll(pageable)
                .map(AppointmentMapper::mapToAppointmentResponseDto);
    }
}