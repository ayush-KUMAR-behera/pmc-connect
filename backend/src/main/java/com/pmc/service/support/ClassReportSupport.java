package com.pmc.service.support;

import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.function.Consumer;

import org.springframework.stereotype.Component;

import com.pmc.dto.AuditChangeResponseDTO;
import com.pmc.dto.ClassReportResponseDTO;
import com.pmc.dto.ClassReportUpdateRequestDTO;
import com.pmc.entity.ClassReport;

@Component
public class ClassReportSupport {

    public List<AuditChangeResponseDTO> applyUpdates(
            ClassReport report,
            ClassReportUpdateRequestDTO request) {

        int totalStudents =
                request.getTotalStudents() != null
                    ? request.getTotalStudents()
                    : report.getTotalStudents();

        int presentStudents =
                request.getPresentStudents() != null
                    ? request.getPresentStudents()
                    : report.getPresentStudents();

        LocalTime startTime =
                request.getStartTime() != null
                    ? request.getStartTime()
                    : report.getStartTime();

        LocalTime endTime =
                request.getEndTime() != null
                    ? request.getEndTime()
                    : report.getEndTime();

        // Validate final merged values
        validateReportValues(
                totalStudents,
                presentStudents,
                startTime,
                endTime
        );

        List<AuditChangeResponseDTO> changes =
                new ArrayList<>();

        if (request.getClassName() != null) {

            applyChange(
                "className",
                report.getClassName(),
                request.getClassName().trim(),
                report::setClassName,
                changes
            );
        }

        if (request.getSubject() != null) {

            applyChange(
                "subject",
                report.getSubject(),
                request.getSubject().trim(),
                report::setSubject,
                changes
            );
        }

        if (request.getTopicsCovered() != null) {

            applyChange(
                "topicsCovered",
                report.getTopicsCovered(),
                request.getTopicsCovered().trim(),
                report::setTopicsCovered,
                changes
            );
        }

        applyChange(
            "startTime",
            report.getStartTime(),
            startTime,
            report::setStartTime,
            changes
        );

        applyChange(
            "endTime",
            report.getEndTime(),
            endTime,
            report::setEndTime,
            changes
        );

        applyChange(
            "totalStudents",
            report.getTotalStudents(),
            totalStudents,
            report::setTotalStudents,
            changes
        );

        applyChange(
            "presentStudents",
            report.getPresentStudents(),
            presentStudents,
            report::setPresentStudents,
            changes
        );

        return changes;
    }

    private <T> void applyChange(
            String fieldName,
            T oldValue,
            T newValue,
            Consumer<T> setter,
            List<AuditChangeResponseDTO> changes) {

        if (!Objects.equals(oldValue, newValue)) {

            changes.add(new AuditChangeResponseDTO(
                    fieldName,
                    String.valueOf(oldValue),
                    String.valueOf(newValue)
            ));

            setter.accept(newValue);
        }
    }

    public void validateReportValues(
            int totalStudents,
            int presentStudents,
            LocalTime startTime,
            LocalTime endTime) {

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

        if (!endTime.isAfter(startTime)) {
            throw new IllegalArgumentException(
                    "End time must be after start time");
        }
    }

    public ClassReportResponseDTO toResponseDTO(
            ClassReport report) {

        int totalStudents = report.getTotalStudents();

        int presentStudents = report.getPresentStudents();

        double attendancePercentage =
                totalStudents == 0
                    ? 0.0
                    : presentStudents * 100.0 / totalStudents;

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
                .absentStudents(
                        totalStudents - presentStudents)
                .attendancePercentage(
                    Math.round(attendancePercentage * 100.0)
                        / 100.0)
                .topicsCovered(report.getTopicsCovered())
                .createdAt(report.getCreatedAt())
                .updatedAt(report.getUpdatedAt())
                .build();
    }
}