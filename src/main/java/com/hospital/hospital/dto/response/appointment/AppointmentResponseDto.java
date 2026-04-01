package com.hospital.hospital.dto.response.appointment;

import com.fasterxml.jackson.annotation.JsonPropertyOrder;
import com.hospital.hospital.common.enums.AppointmentStatus;
import lombok.Builder;
import lombok.Getter;

import java.time.LocalDate;
import java.time.LocalTime;

@Getter
@Builder
@JsonPropertyOrder({
        "id",
        "doctorId",
        "doctorName",
        "patientId",
        "patientName",
        "appointmentDate",
        "appointmentTime",
        "status",
        "active"
})
public class AppointmentResponseDto {
    private Long id;
    private Long doctorId;
    private String doctorName;
    private Long patientId;
    private String patientName;
    private LocalDate appointmentDate;
    private LocalTime appointmentTime;

    private AppointmentStatus status;
    private Boolean active;
}
