package com.pmc.service;

import java.time.LocalDate;
import java.util.List;

import com.pmc.dto.DashboardSummaryResponseDTO;
import com.pmc.dto.AttendanceSummaryResponseDTO;
import com.pmc.dto.CenterAnalyticsResponseDTO;
import com.pmc.dto.TeacherAnalyticsResponseDTO;

public interface DashboardService {

    DashboardSummaryResponseDTO getDashboardSummary();

    AttendanceSummaryResponseDTO getAttendanceSummary(
            LocalDate startDate,
            LocalDate endDate);

    List<CenterAnalyticsResponseDTO> getCenterAnalytics(
            LocalDate startDate,
            LocalDate endDate);

    List<TeacherAnalyticsResponseDTO> getTeacherAnalytics(
            LocalDate startDate,
            LocalDate endDate);
}