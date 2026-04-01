package com.hospital.hospital.service;

import com.hospital.hospital.dto.request.patient.PatientBookAppointmentRequestDto;
import com.hospital.hospital.dto.response.appointment.AppointmentResponseDto;
import com.hospital.hospital.dto.response.patient.PatientAppointmentResponseDto;

import java.util.List;

public interface PatientAppointmentService {
    List<PatientAppointmentResponseDto> getPatientAppointments(Long patientId);
    AppointmentResponseDto bookAppointment(PatientBookAppointmentRequestDto requestDto);
    AppointmentResponseDto cancelAppointment(Long appointmentId, Long patientId);
}
