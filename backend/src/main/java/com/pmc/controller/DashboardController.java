package com.pmc.controller;

import java.time.LocalDate;
import java.util.List;

import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.pmc.dto.DashboardSummaryResponseDTO;
import com.pmc.dto.AttendanceSummaryResponseDTO;
import com.pmc.dto.CenterAnalyticsResponseDTO;
import com.pmc.dto.TeacherAnalyticsResponseDTO;

import com.pmc.service.DashboardService;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/v1/admin/dashboard")
@RequiredArgsConstructor
public class DashboardController {

    private final DashboardService dashboardService;

    @GetMapping("/summary")
    public ResponseEntity<DashboardSummaryResponseDTO>
            getDashboardSummary() {

        return ResponseEntity.ok(
                dashboardService.getDashboardSummary());
    }

    @GetMapping("/attendance")
    public ResponseEntity<AttendanceSummaryResponseDTO>
            getAttendanceSummary(

            @RequestParam(required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
            LocalDate startDate,

            @RequestParam(required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
            LocalDate endDate) {

        return ResponseEntity.ok(
                dashboardService.getAttendanceSummary(
                        startDate, endDate));
    }

    @GetMapping("/center-wise")
    public ResponseEntity<List<CenterAnalyticsResponseDTO>>
            getCenterAnalytics(

            @RequestParam(required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
            LocalDate startDate,

            @RequestParam(required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
            LocalDate endDate) {

        return ResponseEntity.ok(
                dashboardService.getCenterAnalytics(
                        startDate, endDate));
    }

    @GetMapping("/teacher-wise")
    public ResponseEntity<List<TeacherAnalyticsResponseDTO>>
            getTeacherAnalytics(

            @RequestParam(required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
            LocalDate startDate,

            @RequestParam(required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
            LocalDate endDate) {

        return ResponseEntity.ok(
                dashboardService.getTeacherAnalytics(
                        startDate, endDate));
    }
}