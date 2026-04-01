package com.hospital.hospital.controller;

import com.hospital.hospital.dto.response.reports.DailyAppointmentReportDto;
import com.hospital.hospital.dto.response.reports.DoctorPerformanceDto;
import com.hospital.hospital.dto.response.reports.GenderDistributionDto;
import com.hospital.hospital.dto.response.reports.MonthlyAppointmentReportDto;
import com.hospital.hospital.service.ReportsService;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.time.YearMonth;
import java.util.List;

@RestController
@RequestMapping("/api/reports")
@RequiredArgsConstructor
public class ReportsController {

    private final ReportsService reportsService;

    /**
     * Get daily appointment report
     * GET /api/reports/appointments/daily?date=2026-04-01
     */
    @GetMapping("/appointments/daily")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<DailyAppointmentReportDto> getDailyReport(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {
        DailyAppointmentReportDto report = reportsService.getDailyReport(date);
        return ResponseEntity.ok(report);
    }

    /**
     * Get monthly appointment report
     * GET /api/reports/appointments/monthly?month=2026-04
     */
    @GetMapping("/appointments/monthly")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<MonthlyAppointmentReportDto> getMonthlyReport(
            @RequestParam @DateTimeFormat(pattern = "yyyy-MM") YearMonth month) {
        MonthlyAppointmentReportDto report = reportsService.getMonthlyReport(month);
        return ResponseEntity.ok(report);
    }

    /**
     * Get gender distribution of patients
     * GET /api/reports/patients/gender
     */
    @GetMapping("/patients/gender")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<GenderDistributionDto> getGenderDistribution() {
        GenderDistributionDto distribution = reportsService.getGenderDistribution();
        return ResponseEntity.ok(distribution);
    }

    /**
     * Get doctor performance report
     * GET /api/reports/doctors/performance
     */
    @GetMapping("/doctors/performance")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<List<DoctorPerformanceDto>> getDoctorPerformance() {
        List<DoctorPerformanceDto> performance = reportsService.getDoctorPerformance();
        return ResponseEntity.ok(performance);
    }
}