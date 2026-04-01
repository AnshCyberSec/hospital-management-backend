package com.hospital.hospital.service.impl;

import com.hospital.hospital.common.enums.AppointmentStatus;
import com.hospital.hospital.dto.request.patient.PatientBookAppointmentRequestDto;
import com.hospital.hospital.dto.response.appointment.AppointmentResponseDto;
import com.hospital.hospital.dto.response.patient.PatientAppointmentResponseDto;
import com.hospital.hospital.exception.ResourceNotFoundException;
import com.hospital.hospital.mapper.AppointmentMapper;
import com.hospital.hospital.mapper.PatientAppointmentMapper;
import com.hospital.hospital.model.Appointment;
import com.hospital.hospital.model.Doctor;
import com.hospital.hospital.model.Patient;
import com.hospital.hospital.repository.AppointmentRepository;
import com.hospital.hospital.repository.DoctorRepository;
import com.hospital.hospital.repository.PatientRepository;
import com.hospital.hospital.service.PatientAppointmentService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class PatientAppointmentServiceImpl implements PatientAppointmentService {

    private final PatientRepository patientRepository;
    private final AppointmentRepository appointmentRepository;
    private final DoctorRepository doctorRepository;

    @Override
    public List<PatientAppointmentResponseDto> getPatientAppointments(Long patientId) {
        // Check if patient exists
        Patient patient = patientRepository.findByIdAndActiveTrue(patientId)
                .orElseThrow(() -> new ResourceNotFoundException("Patient not found with id: " + patientId));

        // Fetch appointments for this patient
        Pageable pageable = PageRequest.of(0, 100, Sort.by("appointmentDate").descending());
        List<Appointment> appointments = appointmentRepository.findByPatient_IdAndActiveTrue(patientId, pageable)
                .getContent();

        return appointments.stream()
                .map(appointment -> {
                    Doctor doctor = doctorRepository.findById(appointment.getDoctor().getId())
                            .orElse(null);
                    return PatientAppointmentMapper.mapToResponseDto(appointment, doctor);
                })
                .collect(Collectors.toList());
    }

    @Override
    public AppointmentResponseDto bookAppointment(PatientBookAppointmentRequestDto requestDto) {

        // Check if doctor exists and is active
        Doctor doctor = doctorRepository.findByIdAndActiveTrue(requestDto.getDoctorId())
                .orElseThrow(() -> new ResourceNotFoundException("Doctor not found with id: " + requestDto.getDoctorId()));

        // Check if patient exists and is active
        Patient patient = patientRepository.findByIdAndActiveTrue(requestDto.getPatientId())
                .orElseThrow(() -> new ResourceNotFoundException("Patient not found with id: " + requestDto.getPatientId()));

        // Check if slot is already booked
        boolean slotAlreadyBooked = appointmentRepository.existsByDoctor_IdAndAppointmentDateAndAppointmentTimeAndActiveTrue(
                doctor.getId(),
                requestDto.getAppointmentDate(),
                requestDto.getAppointmentTime()
        );

        if (slotAlreadyBooked) {
            throw new IllegalArgumentException("Appointment slot already booked for this doctor");
        }

        // Create appointment
        Appointment appointment = Appointment.builder()
                .doctor(doctor)
                .patient(patient)
                .appointmentDate(requestDto.getAppointmentDate())
                .appointmentTime(requestDto.getAppointmentTime())
                .status(AppointmentStatus.BOOKED)
                .active(true)
                .build();

        Appointment savedAppointment = appointmentRepository.save(appointment);

        return AppointmentMapper.mapToAppointmentResponseDto(savedAppointment);
    }

    @Override
    public AppointmentResponseDto cancelAppointment(Long appointmentId, Long patientId) {
        // Check if patient exists
        Patient patient = patientRepository.findByIdAndActiveTrue(patientId)
                .orElseThrow(() -> new ResourceNotFoundException("Patient not found with id: " + patientId));

        // Find appointment and verify it belongs to this patient
        Appointment appointment = appointmentRepository.findByIdAndActiveTrue(appointmentId)
                .orElseThrow(() -> new ResourceNotFoundException("Appointment not found with id: " + appointmentId));

        // Verify appointment belongs to this patient (FIXED - use == for primitive long)
        if (appointment.getPatient().getId() != patientId) {
            throw new IllegalArgumentException("This appointment does not belong to you");
        }

        // Can only cancel BOOKED appointments
        if (appointment.getStatus() != AppointmentStatus.BOOKED) {
            throw new IllegalArgumentException("Only booked appointments can be cancelled");
        }

        appointment.setStatus(AppointmentStatus.CANCELLED);
        Appointment cancelledAppointment = appointmentRepository.save(appointment);

        return AppointmentMapper.mapToAppointmentResponseDto(cancelledAppointment);
    }
}