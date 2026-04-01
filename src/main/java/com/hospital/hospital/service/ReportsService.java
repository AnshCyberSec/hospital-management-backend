package com.hospital.hospital.service;

import com.hospital.hospital.dto.response.reports.DailyAppointmentReportDto;
import com.hospital.hospital.dto.response.reports.DoctorPerformanceDto;
import com.hospital.hospital.dto.response.reports.GenderDistributionDto;
import com.hospital.hospital.dto.response.reports.MonthlyAppointmentReportDto;

import java.time.LocalDate;
import java.time.YearMonth;
import java.util.List;

public interface ReportsService {
    DailyAppointmentReportDto getDailyReport(LocalDate date);

    MonthlyAppointmentReportDto getMonthlyReport(YearMonth month);

    GenderDistributionDto getGenderDistribution();

    List<DoctorPerformanceDto> getDoctorPerformance();
}
