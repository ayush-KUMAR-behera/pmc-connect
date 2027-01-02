package com.pmc.service;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import com.pmc.dto.AdminClassReportCorrectionRequestDTO;
import com.pmc.dto.ClassReportAuditResponseDTO;
import com.pmc.dto.ClassReportResponseDTO;

public interface ClassReportCorrectionService {

    ClassReportResponseDTO correctReport(
            Long reportId,
            AdminClassReportCorrectionRequestDTO request,
            String authenticatedEmail);

    Page<ClassReportAuditResponseDTO> getReportAuditHistory(
            Long reportId,
            Pageable pageable,
            String authenticatedEmail);

    Page<ClassReportAuditResponseDTO> getAllAuditHistory(
            Pageable pageable,
            String authenticatedEmail);
}