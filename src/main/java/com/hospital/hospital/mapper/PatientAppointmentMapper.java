package com.hospital.hospital.mapper;

import com.hospital.hospital.dto.response.patient.PatientAppointmentResponseDto;
import com.hospital.hospital.model.Appointment;
import com.hospital.hospital.model.Doctor;

public class PatientAppointmentMapper {
    private PatientAppointmentMapper() {
        // Private constructor to prevent instantiation
    }

    public static PatientAppointmentResponseDto mapToResponseDto(Appointment appointment, Doctor doctor) {
        if (appointment == null) {
            return null;
        }

        return PatientAppointmentResponseDto.builder()
                .appointmentId(appointment.getId())
                .doctorId(appointment.getDoctor().getId())
                .doctorName(doctor != null ? doctor.getName() : "Unknown Doctor")
                .doctorSpecialization(doctor != null ? doctor.getSpecialization() : "N/A")
                .appointmentDate(appointment.getAppointmentDate())
                .appointmentTime(appointment.getAppointmentTime())
                .status(appointment.getStatus().name())
                .build();
    }
}
