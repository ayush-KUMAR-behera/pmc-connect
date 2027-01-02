
package com.pmc.service.IMPL;
import com.pmc.service.support.ClassReportSupport;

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

import java.util.Objects;

import org.springframework.beans.factory.annotation.Value;

import com.pmc.dto.ClassReportUpdateRequestDTO;
@Service
@RequiredArgsConstructor
public class ClassReportServiceImpl implements ClassReportService {

	private final ClassReportSupport classReportSupport;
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

        classReportSupport.validateReportValues(
                request.getTotalStudents(),
                request.getPresentStudents(),
                request.getStartTime(),
                request.getEndTime()
        );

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

       

     // 10. Validate and apply partial updates
        classReportSupport.applyUpdates(report, request);

        // 11. Save and flush
        ClassReport updatedReport =
                classReportRepository.saveAndFlush(report);

        // 12. Return response
        return toResponseDTO(updatedReport);
        
    }
  
    private ClassReportResponseDTO toResponseDTO(
            ClassReport report) {

        return classReportSupport.toResponseDTO(report);
    }
}
