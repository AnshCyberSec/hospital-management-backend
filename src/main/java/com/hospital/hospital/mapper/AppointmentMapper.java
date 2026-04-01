package com.hospital.hospital.mapper;

import com.hospital.hospital.common.enums.AppointmentStatus;
import com.hospital.hospital.dto.request.appointment.AppointmentRequestDto;
import com.hospital.hospital.dto.response.appointment.AppointmentResponseDto;
import com.hospital.hospital.model.Appointment;
import com.hospital.hospital.model.Doctor;
import com.hospital.hospital.model.Patient;

public class AppointmentMapper {
    private AppointmentMapper(){

    }

    public static Appointment mapToAppointmentEntity(AppointmentRequestDto dto, Doctor doctor, Patient patient){
        return Appointment.builder()
                .doctor(doctor)
                .patient(patient)
                .appointmentDate(dto.getAppointmentDate())
                .appointmentTime(dto.getAppointmentTime())
                .status(AppointmentStatus.BOOKED)
                .active(true)
                .build();
    }

    public static AppointmentResponseDto mapToAppointmentResponseDto(Appointment appointment){
        return AppointmentResponseDto.builder()
                .id(appointment.getId())
                .doctorId(appointment.getDoctor().getId())
                .doctorName(appointment.getDoctor().getName())
                .patientId(appointment.getPatient().getId())
                .patientName(appointment.getPatient().getName())
                .appointmentDate(appointment.getAppointmentDate())
                .appointmentTime(appointment.getAppointmentTime())
                .status(appointment.getStatus())
                .active(appointment.getActive())
                .build();
    }
}
