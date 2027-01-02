package com.pmc.controller;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;

import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;

import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;

import com.pmc.dto.AdminClassReportCorrectionRequestDTO;
import com.pmc.dto.ClassReportAuditResponseDTO;
import com.pmc.dto.ClassReportResponseDTO;

import com.pmc.service.ClassReportCorrectionService;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/v1/admin/class-reports")
@RequiredArgsConstructor
public class AdminClassReportController {

    private final ClassReportCorrectionService
            correctionService;

    @PatchMapping("/{reportId}/correct")
    public ResponseEntity<ClassReportResponseDTO>
            correctReport(

            @PathVariable Long reportId,

            @Valid @RequestBody
            AdminClassReportCorrectionRequestDTO request,

            Authentication authentication) {

        return ResponseEntity.ok(
                correctionService.correctReport(
                        reportId,
                        request,
                        authentication.getName()
                ));
    }

    @GetMapping("/{reportId}/audit-history")
    public ResponseEntity<Page<ClassReportAuditResponseDTO>>
            getReportAuditHistory(

            @PathVariable Long reportId,

            @RequestParam(defaultValue = "0")
            int page,

            @RequestParam(defaultValue = "10")
            int size,

            Authentication authentication) {

        Pageable pageable = buildPageable(page, size);

        return ResponseEntity.ok(
                correctionService.getReportAuditHistory(
                        reportId,
                        pageable,
                        authentication.getName()
                ));
    }

    @GetMapping("/audit-history")
    public ResponseEntity<Page<ClassReportAuditResponseDTO>>
            getAllAuditHistory(

            @RequestParam(defaultValue = "0")
            int page,

            @RequestParam(defaultValue = "10")
            int size,

            Authentication authentication) {

        Pageable pageable = buildPageable(page, size);

        return ResponseEntity.ok(
                correctionService.getAllAuditHistory(
                        pageable,
                        authentication.getName()
                ));
    }

    private Pageable buildPageable(int page, int size) {

        if (page < 0) {

            throw new IllegalArgumentException(
                    "Page number cannot be negative");
        }

        if (size < 1 || size > 100) {

            throw new IllegalArgumentException(
                    "Page size must be between 1 and 100");
        }

        Sort sort = Sort.by(
                Sort.Order.desc("correctedAt"),
                Sort.Order.desc("id")
        );

        return PageRequest.of(page, size, sort);
    }
}