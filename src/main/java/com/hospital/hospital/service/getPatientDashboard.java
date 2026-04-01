package com.hospital.hospital.service;

import com.hospital.hospital.dto.response.patient.PatientDashboardDto;

public interface getPatientDashboard {
    PatientDashboardDto getPatientDashboard(Long patientId);
}
