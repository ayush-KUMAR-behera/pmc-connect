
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

@Service
@RequiredArgsConstructor
public class ClassReportServiceImpl implements ClassReportService {

    private final ClassReportRepository classReportRepository;
    private final CenterRepository centerRepository;
    private final UserRepository userRepository;
    private final TeacherAssignmentRepository teacherAssignmentRepository;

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
