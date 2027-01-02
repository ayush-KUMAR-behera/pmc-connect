package com.pmc.service.IMPL;

import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.pmc.dto.AdminClassReportCorrectionRequestDTO;
import com.pmc.dto.AuditChangeResponseDTO;
import com.pmc.dto.ClassReportAuditResponseDTO;
import com.pmc.dto.ClassReportResponseDTO;

import com.pmc.entity.ClassReport;
import com.pmc.entity.ClassReportAudit;
import com.pmc.entity.Role;
import com.pmc.entity.User;
import com.pmc.entity.UserStatus;

import com.pmc.exception.ResourceNotFoundException;

import com.pmc.repository.ClassReportAuditRepository;
import com.pmc.repository.ClassReportRepository;
import com.pmc.repository.UserRepository;

import com.pmc.service.ClassReportCorrectionService;
import com.pmc.service.support.ClassReportSupport;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class ClassReportCorrectionServiceImpl
        implements ClassReportCorrectionService {

    private final ClassReportRepository
            classReportRepository;

    private final ClassReportAuditRepository
            classReportAuditRepository;

    private final UserRepository userRepository;

    private final ClassReportSupport classReportSupport;

    @Override
    @Transactional
    public ClassReportResponseDTO correctReport(
            Long reportId,
            AdminClassReportCorrectionRequestDTO request,
            String authenticatedEmail) {

        // 1. Verify authenticated administrator
        User admin = getAuthenticatedAdmin(
                authenticatedEmail);

        // 2. Validate correction reason
        if (request.getReason() == null
                || request.getReason().isBlank()) {

            throw new IllegalArgumentException(
                    "Correction reason is required");
        }

        String reason = request.getReason().trim();

        if (reason.length() > 500) {

            throw new IllegalArgumentException(
                    "Correction reason cannot exceed 500 characters");
        }

        // 3. Retrieve existing report
        ClassReport report = findReport(reportId);

        // 4. Detect and apply actual changes
        List<AuditChangeResponseDTO> changes =
                classReportSupport.applyUpdates(
                        report, request);

        // 5. Reject no-op corrections
        if (changes.isEmpty()) {

            throw new IllegalArgumentException(
                    "No actual changes were provided");
        }

        // 6. Create audit event
        ClassReportAudit audit =
                new ClassReportAudit(
                        report,
                        admin,
                        reason
                );

        // 7. Record each modified field
        for (AuditChangeResponseDTO change : changes) {

            audit.addChange(
                    change.getField(),
                    change.getOldValue(),
                    change.getNewValue()
            );
        }

        // 8. Save report and check optimistic locking
        ClassReport updatedReport =
                classReportRepository.saveAndFlush(report);

        // 9. Persist audit and its associated changes
        classReportAuditRepository.saveAndFlush(audit);

        // 10. Return updated report
        return classReportSupport.toResponseDTO(
                updatedReport);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<ClassReportAuditResponseDTO>
            getReportAuditHistory(
                    Long reportId,
                    Pageable pageable,
                    String authenticatedEmail) {

        getAuthenticatedAdmin(authenticatedEmail);

        findReport(reportId);

        return classReportAuditRepository
                .findByReportId(reportId, pageable)
                .map(this::toAuditResponseDTO);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<ClassReportAuditResponseDTO>
            getAllAuditHistory(
                    Pageable pageable,
                    String authenticatedEmail) {

        getAuthenticatedAdmin(authenticatedEmail);

        return classReportAuditRepository
                .findAll(pageable)
                .map(this::toAuditResponseDTO);
    }

    private User getAuthenticatedAdmin(
            String authenticatedEmail) {

        User admin = userRepository
                .findByEmailIgnoreCase(authenticatedEmail)
                .orElseThrow(() -> new AccessDeniedException(
                        "Authenticated administrator not found"));

        if (admin.getRole() != Role.ADMIN
                || admin.getStatus() != UserStatus.APPROVED) {

            throw new AccessDeniedException(
                    "Only approved administrators can access this resource");
        }

        return admin;
    }

    private ClassReport findReport(Long reportId) {

        if (reportId == null || reportId <= 0) {

            throw new IllegalArgumentException(
                    "Report ID must be a positive number");
        }

        return classReportRepository.findById(reportId)
                .orElseThrow(() ->
                    new ResourceNotFoundException(
                        "Class report not found with ID: "
                            + reportId));
    }

    private ClassReportAuditResponseDTO toAuditResponseDTO(
            ClassReportAudit audit) {

        List<AuditChangeResponseDTO> changes =
                audit.getChanges()
                    .stream()
                    .map(change ->
                        new AuditChangeResponseDTO(
                            change.getFieldName(),
                            change.getOldValue(),
                            change.getNewValue()
                        ))
                    .toList();

        return new ClassReportAuditResponseDTO(
                audit.getId(),
                audit.getReport().getId(),
                audit.getCorrectedBy().getId(),
                audit.getCorrectedBy().getFullName(),
                audit.getReason(),
                changes,
                audit.getCorrectedAt()
        );
    }
}