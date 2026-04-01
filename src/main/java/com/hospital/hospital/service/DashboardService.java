package com.hospital.hospital.service;

import com.hospital.hospital.dto.response.dashboard.AdminDashboardStatsDto;
import com.hospital.hospital.dto.response.dashboard.DoctorDashboardStatsDto;
import com.hospital.hospital.dto.response.dashboard.ReceptionistDashboardStatsDto;

public interface DashboardService {
    AdminDashboardStatsDto getAdminDashboardStats();

    DoctorDashboardStatsDto getDoctorDashboardStats(Long doctorId);

    ReceptionistDashboardStatsDto getReceptionistDashboardStats();

}
