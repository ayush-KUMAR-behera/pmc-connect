
package com.pmc.service.IMPL;

import java.time.LocalDate;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.pmc.dto.ClassReportRequestDTO;
import com.pmc.dto.ClassReportResponseDTO;
import com.pmc.entity.Center;
import com.pmc.entity.ClassReport;
import com.pmc.entity.Role;
import com.pmc.entity.User;
import com.pmc.entity.UserStatus;
import com.pmc.exception.ResourceNotFoundException;
import com.pmc.repository.CenterRepository;
import com.pmc.repository.ClassReportRepository;
import com.pmc.repository.TeacherAssignmentRepository;
import com.pmc.repository.UserRepository;
import com.pmc.service.ClassReportService;

import lombok.RequiredArgsConstructor;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.Objects;

import org.springframework.beans.factory.annotation.Value;

import com.pmc.dto.ClassReportUpdateRequestDTO;
@Service
@RequiredArgsConstructor
public class ClassReportServiceImpl implements ClassReportService {

    private final ClassReportRepository classReportRepository;
    private final CenterRepository centerRepository;
    private final UserRepository userRepository;
    private final TeacherAssignmentRepository teacherAssignmentRepository;
    @Value("${pmc.class-report.edit-window-minutes:30}")
    private long editWindowMinutes;

    @Override
    @Transactional
    public ClassReportResponseDTO createReport(
            ClassReportRequestDTO request,
            Long authenticatedTeacherId) {

        Center center = centerRepository.findById(request.getCenterId())
                .filter(Center::isActive)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Active centre not found with ID: "
                                + request.getCenterId()));

        User teacher = userRepository.findById(authenticatedTeacherId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Teacher not found with ID: "
                                + authenticatedTeacherId));

        if (teacher.getRole() != Role.TEACHER
                || teacher.getStatus() != UserStatus.APPROVED) {
            throw new AccessDeniedException(
                    "Only approved teachers can create class reports");
        }

        boolean assigned = teacherAssignmentRepository
                .existsByTeacherIdAndCenterIdAndActiveTrue(
                        authenticatedTeacherId,
                        request.getCenterId());

        if (!assigned) {
            throw new AccessDeniedException(
                    "You are not assigned to this centre");
        }

        if (request.getPresentStudents() > request.getTotalStudents()) {
            throw new IllegalArgumentException(
                    "Present students cannot exceed total students");
        }

        if (!request.getEndTime().isAfter(request.getStartTime())) {
            throw new IllegalArgumentException(
                    "End time must be after start time");
        }

        ClassReport report = new ClassReport();
        report.setTeacher(teacher);
        report.setCenter(center);
        report.setReportDate(request.getReportDate());
        report.setClassName(request.getClassName().trim());
        report.setSubject(request.getSubject().trim());
        report.setStartTime(request.getStartTime());
        report.setEndTime(request.getEndTime());
        report.setTotalStudents(request.getTotalStudents());
        report.setPresentStudents(request.getPresentStudents());
        report.setTopicsCovered(request.getTopicsCovered().trim());

        ClassReport savedReport = classReportRepository.save(report);

        return toResponseDTO(savedReport);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<ClassReportResponseDTO> searchReports(
            Long centerId,
            LocalDate startDate,
            LocalDate endDate,
            Pageable pageable) {

        validateSearchFilters(centerId, startDate, endDate);

        return classReportRepository
                .searchReports(
                        centerId, startDate, endDate, pageable)
                .map(this::toResponseDTO);
    }
    
    @Override
    @Transactional(readOnly = true)
    public Page<ClassReportResponseDTO> searchTeacherReports(
            Long authenticatedTeacherId,
            Long centerId,
            LocalDate startDate,
            LocalDate endDate,
            Pageable pageable) {

        User teacher = userRepository
                .findById(authenticatedTeacherId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Teacher not found"));

        if (teacher.getRole() != Role.TEACHER
                || teacher.getStatus() != UserStatus.APPROVED) {

            throw new AccessDeniedException(
                    "Only approved teachers can access their class reports");
        }

        validateSearchFilters(centerId, startDate, endDate);

        return classReportRepository
                .searchTeacherReports(
                        authenticatedTeacherId,
                        centerId,
                        startDate,
                        endDate,
                        pageable)
                .map(this::toResponseDTO);
    }

    private void validateSearchFilters(
            Long centerId,
            LocalDate startDate,
            LocalDate endDate) {

        if (startDate != null && endDate != null
                && startDate.isAfter(endDate)) {
            throw new IllegalArgumentException(
                    "Start date must be on or before end date");
        }

        if (centerId != null && centerId <= 0) {
            throw new IllegalArgumentException(
                    "Centre ID must be a positive number");
        }
    }
    
    @Override
    @Transactional
    public ClassReportResponseDTO updateReport(
            Long reportId,
            ClassReportUpdateRequestDTO request,
            Long authenticatedTeacherId) {

        // 1. Validate report ID
        if (reportId == null || reportId <= 0) {
            throw new IllegalArgumentException(
                    "Report ID must be a positive number");
        }

        // 2. Verify authenticated teacher
        User teacher = userRepository
                .findById(authenticatedTeacherId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Teacher not found"));

        if (teacher.getRole() != Role.TEACHER
                || teacher.getStatus() != UserStatus.APPROVED) {

            throw new AccessDeniedException(
                    "Only approved teachers can update class reports");
        }

        // 3. Find existing report
        ClassReport report = classReportRepository
                .findById(reportId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Class report not found with ID: " + reportId));

        // 4. Verify report ownership
        if (!Objects.equals(
                report.getTeacher().getId(),
                authenticatedTeacherId)) {

            throw new AccessDeniedException(
                    "You can only update your own class reports");
        }

        // 5. Verify centre is active
        if (!report.getCenter().isActive()) {
            throw new AccessDeniedException(
                    "The centre is inactive");
        }

        // 6. Verify teacher assignment
        boolean assigned = teacherAssignmentRepository
                .existsByTeacherIdAndCenterIdAndActiveTrue(
                        authenticatedTeacherId,
                        report.getCenter().getId());

        if (!assigned) {
            throw new AccessDeniedException(
                    "You are no longer assigned to this centre");
        }

        // 7. Validate editing configuration
        if (editWindowMinutes <= 0) {
            throw new IllegalStateException(
                    "Invalid class report editing configuration");
        }

        // 8. Check editing deadline
        LocalDateTime editDeadline = report.getCreatedAt()
                .plusMinutes(editWindowMinutes);

        if (!LocalDateTime.now().isBefore(editDeadline)) {

            throw new AccessDeniedException(
                    "Report editing window has expired");
        }

        // 9. Reject empty update requests
        if (request.getClassName() == null
                && request.getSubject() == null
                && request.getStartTime() == null
                && request.getEndTime() == null
                && request.getTotalStudents() == null
                && request.getPresentStudents() == null
                && request.getTopicsCovered() == null) {

            throw new IllegalArgumentException(
                    "At least one field must be provided for update");
        }

        // 10. Merge attendance values
        int totalStudents =
                request.getTotalStudents() != null
                        ? request.getTotalStudents()
                        : report.getTotalStudents();

        int presentStudents =
                request.getPresentStudents() != null
                        ? request.getPresentStudents()
                        : report.getPresentStudents();

        // 11. Validate merged attendance values
        if (totalStudents < 1) {
            throw new IllegalArgumentException(
                    "Total students must be at least 1");
        }

        if (presentStudents < 0) {
            throw new IllegalArgumentException(
                    "Present students cannot be negative");
        }

        if (presentStudents > totalStudents) {
            throw new IllegalArgumentException(
                    "Present students cannot exceed total students");
        }

        // 12. Merge class timings
        LocalTime startTime =
                request.getStartTime() != null
                        ? request.getStartTime()
                        : report.getStartTime();

        LocalTime endTime =
                request.getEndTime() != null
                        ? request.getEndTime()
                        : report.getEndTime();

        // 13. Validate merged timings
        if (!endTime.isAfter(startTime)) {
            throw new IllegalArgumentException(
                    "End time must be after start time");
        }

        // 14. Apply partial updates
        if (request.getClassName() != null) {
            report.setClassName(request.getClassName().trim());
        }

        if (request.getSubject() != null) {
            report.setSubject(request.getSubject().trim());
        }

        if (request.getTopicsCovered() != null) {
            report.setTopicsCovered(
                    request.getTopicsCovered().trim());
        }

        report.setStartTime(startTime);
        report.setEndTime(endTime);
        report.setTotalStudents(totalStudents);
        report.setPresentStudents(presentStudents);

        // 15. Save and flush changes
        ClassReport updatedReport =
                classReportRepository.saveAndFlush(report);

        // 16. Return updated response
        return toResponseDTO(updatedReport);
    }
    
    private ClassReportResponseDTO toResponseDTO(ClassReport report) {

        int totalStudents = report.getTotalStudents();
        int presentStudents = report.getPresentStudents();

        double attendancePercentage =
                (presentStudents * 100.0) / totalStudents;

        return ClassReportResponseDTO.builder()
                .id(report.getId())
                .centerId(report.getCenter().getId())
                .centerName(report.getCenter().getName())
                .teacherId(report.getTeacher().getId())
                .teacherName(report.getTeacher().getFullName())
                .reportDate(report.getReportDate())
                .className(report.getClassName())
                .subject(report.getSubject())
                .startTime(report.getStartTime())
                .endTime(report.getEndTime())
                .totalStudents(totalStudents)
                .presentStudents(presentStudents)
                .absentStudents(totalStudents - presentStudents)
                .attendancePercentage(
                        Math.round(attendancePercentage * 100.0) / 100.0)
                .topicsCovered(report.getTopicsCovered())
                .createdAt(report.getCreatedAt())
                .updatedAt(report.getUpdatedAt())
                .build();
    }
}
