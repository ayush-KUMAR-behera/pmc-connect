package com.pmc.service;

import java.time.LocalDate;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import com.pmc.dto.ClassReportRequestDTO;
import com.pmc.dto.ClassReportResponseDTO;
import com.pmc.dto.ClassReportUpdateRequestDTO;

public interface ClassReportService {

    ClassReportResponseDTO createReport(
            ClassReportRequestDTO request,
            Long authenticatedTeacherId);

    Page<ClassReportResponseDTO> searchReports(
            Long centerId,
            LocalDate startDate,
            LocalDate endDate,
            Pageable pageable);

    Page<ClassReportResponseDTO> searchTeacherReports(
            Long authenticatedTeacherId,
            Long centerId,
            LocalDate startDate,
            LocalDate endDate,
            Pageable pageable);

    ClassReportResponseDTO updateReport(
            Long reportId,
            ClassReportUpdateRequestDTO request,
            Long authenticatedTeacherId);
}