package com.pmc.service.IMPL;

import java.time.LocalDate;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.pmc.dto.DashboardSummaryResponseDTO;
import com.pmc.dto.AttendanceSummaryResponseDTO;
import com.pmc.dto.CenterAnalyticsResponseDTO;
import com.pmc.dto.TeacherAnalyticsResponseDTO;

import com.pmc.entity.Role;
import com.pmc.entity.UserStatus;

import com.pmc.repository.UserRepository;
import com.pmc.repository.CenterRepository;
import com.pmc.repository.ClassReportRepository;
import com.pmc.repository.TeacherAssignmentRepository;

import com.pmc.repository.projection.AttendanceProjection;

import com.pmc.service.DashboardService;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class DashboardServiceImpl
        implements DashboardService {

    private final UserRepository userRepository;

    private final CenterRepository centerRepository;

    private final ClassReportRepository classReportRepository;

    private final TeacherAssignmentRepository
            teacherAssignmentRepository;

    @Override
    public DashboardSummaryResponseDTO getDashboardSummary() {

        long totalTeachers =
                userRepository.countByRole(Role.TEACHER);

        long approvedTeachers =
                userRepository.countByRoleAndStatus(
                        Role.TEACHER,
                        UserStatus.APPROVED);

        long pendingTeachers =
                userRepository.countByRoleAndStatus(
                        Role.TEACHER,
                        UserStatus.PENDING);

        long inactiveTeachers =
                userRepository.countByRoleAndStatus(
                        Role.TEACHER,
                        UserStatus.INACTIVE);

        long rejectedTeachers =
                userRepository.countByRoleAndStatus(
                        Role.TEACHER,
                        UserStatus.REJECTED);

        long totalCenters = centerRepository.count();

        long activeCenters =
                centerRepository.countByActiveTrue();

        long inactiveCenters =
                totalCenters - activeCenters;

        long activeAssignments =
                teacherAssignmentRepository
                    .countOperationalAssignments(
                        Role.TEACHER,
                        UserStatus.APPROVED);

        long totalClassReports =
                classReportRepository.count();

        return new DashboardSummaryResponseDTO(
                totalTeachers,
                approvedTeachers,
                pendingTeachers,
                inactiveTeachers,
                rejectedTeachers,
                totalCenters,
                activeCenters,
                inactiveCenters,
                activeAssignments,
                totalClassReports
        );
    }

    @Override
    public AttendanceSummaryResponseDTO getAttendanceSummary(
            LocalDate startDate,
            LocalDate endDate) {

        validateDateRange(startDate, endDate);

        AttendanceProjection result =
                classReportRepository.getAttendanceSummary(
                        startDate, endDate);

        long total = result.getTotalStudents();

        long present = result.getPresentStudents();

        return new AttendanceSummaryResponseDTO(
                result.getTotalClasses(),
                total,
                present,
                total - present,
                calculateAttendance(total, present)
        );
    }

    @Override
    public List<CenterAnalyticsResponseDTO> getCenterAnalytics(
            LocalDate startDate,
            LocalDate endDate) {

        validateDateRange(startDate, endDate);

        return classReportRepository
                .getCenterAnalytics(startDate, endDate)
                .stream()
                .map(result -> {

                    long total = result.getTotalStudents();

                    long present = result.getPresentStudents();

                    return new CenterAnalyticsResponseDTO(
                            result.getGroupId(),
                            result.getGroupName(),
                            result.getTotalClasses(),
                            total,
                            present,
                            total - present,
                            calculateAttendance(total, present)
                    );
                })
                .toList();
    }

    @Override
    public List<TeacherAnalyticsResponseDTO> getTeacherAnalytics(
            LocalDate startDate,
            LocalDate endDate) {

        validateDateRange(startDate, endDate);

        return classReportRepository
                .getTeacherAnalytics(startDate, endDate)
                .stream()
                .map(result -> {

                    long total = result.getTotalStudents();

                    long present = result.getPresentStudents();

                    return new TeacherAnalyticsResponseDTO(
                            result.getGroupId(),
                            result.getGroupName(),
                            result.getTotalClasses(),
                            total,
                            present,
                            total - present,
                            calculateAttendance(total, present)
                    );
                })
                .toList();
    }

    private void validateDateRange(
            LocalDate startDate,
            LocalDate endDate) {

        if (startDate != null
                && endDate != null
                && startDate.isAfter(endDate)) {

            throw new IllegalArgumentException(
                    "Start date cannot be after end date");
        }
    }

    private double calculateAttendance(
            long totalStudents,
            long presentStudents) {

        if (totalStudents == 0) {
            return 0.0;
        }

        double percentage =
                presentStudents * 100.0 / totalStudents;

        return Math.round(percentage * 100.0) / 100.0;
    }
}