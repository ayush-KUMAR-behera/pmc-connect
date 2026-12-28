package com.pmc.controller;

import java.time.LocalDate;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.pmc.dto.ClassReportRequestDTO;
import com.pmc.dto.ClassReportResponseDTO;
import com.pmc.repository.UserRepository;
import com.pmc.service.ClassReportService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;

import com.pmc.dto.ClassReportUpdateRequestDTO;
@RestController
@RequestMapping("/api/v1/class-reports")
@RequiredArgsConstructor
public class ClassReportController {

    private final ClassReportService classReportService;
    private final UserRepository userRepository;

    // Create class report - TEACHER
    @PostMapping
    public ResponseEntity<ClassReportResponseDTO> createReport(
            @Valid @RequestBody ClassReportRequestDTO request,
            Authentication authentication) {

        Long authenticatedTeacherId =
                getAuthenticatedUserId(authentication);

        ClassReportResponseDTO createdReport =
                classReportService.createReport(
                        request, authenticatedTeacherId);

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(createdReport);
    }

    // Search all class reports - ADMIN
    @GetMapping
    public ResponseEntity<Page<ClassReportResponseDTO>> searchReports(
            @RequestParam(required = false) Long centerId,

            @RequestParam(required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
            LocalDate startDate,

            @RequestParam(required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
            LocalDate endDate,

            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "reportDate") String sortBy,
            @RequestParam(defaultValue = "desc") String direction) {

        Pageable pageable =
                buildPageable(page, size, sortBy, direction);

        Page<ClassReportResponseDTO> reports =
                classReportService.searchReports(
                        centerId,
                        startDate,
                        endDate,
                        pageable);

        return ResponseEntity.ok(reports);
    }

    // View own class reports - TEACHER
    @GetMapping("/my-reports")
    public ResponseEntity<Page<ClassReportResponseDTO>> getMyReports(
            @RequestParam(required = false) Long centerId,

            @RequestParam(required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
            LocalDate startDate,

            @RequestParam(required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
            LocalDate endDate,

            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "reportDate") String sortBy,
            @RequestParam(defaultValue = "desc") String direction,

            Authentication authentication) {

        Long authenticatedTeacherId =
                getAuthenticatedUserId(authentication);

        Pageable pageable =
                buildPageable(page, size, sortBy, direction);

        Page<ClassReportResponseDTO> reports =
                classReportService.searchTeacherReports(
                        authenticatedTeacherId,
                        centerId,
                        startDate,
                        endDate,
                        pageable);

        return ResponseEntity.ok(reports);
    }

    // Reusable authentication helper
    private Long getAuthenticatedUserId(
            Authentication authentication) {

        return userRepository
                .findByEmailIgnoreCase(authentication.getName())
                .orElseThrow(() -> new UsernameNotFoundException(
                        "Authenticated user not found"))
                .getId();
    }

    // Reusable pagination and sorting helper
    private Pageable buildPageable(
            int page,
            int size,
            String sortBy,
            String direction) {

        if (page < 0) {
            throw new IllegalArgumentException(
                    "Page number cannot be negative");
        }

        if (size < 1 || size > 100) {
            throw new IllegalArgumentException(
                    "Page size must be between 1 and 100");
        }

        if (!sortBy.matches(
                "reportDate|id|className|subject|createdAt")) {
            throw new IllegalArgumentException(
                    "Invalid sort field");
        }

        Sort.Direction sortDirection;

        try {
            sortDirection = Sort.Direction.fromString(direction);
        } catch (IllegalArgumentException exception) {
            throw new IllegalArgumentException(
                    "Direction must be 'asc' or 'desc'");
        }

        Sort sort = Sort.by(sortDirection, sortBy);

        if (!"id".equals(sortBy)) {
            sort = sort.and(Sort.by(sortDirection, "id"));
        }

        return PageRequest.of(page, size, sort);
    }
 // Update own class report - TEACHER
    @PatchMapping("/{reportId}")
    public ResponseEntity<ClassReportResponseDTO> updateReport(
            @PathVariable Long reportId,
            @Valid @RequestBody ClassReportUpdateRequestDTO request,
            Authentication authentication) {

        Long authenticatedTeacherId =
                getAuthenticatedUserId(authentication);

        ClassReportResponseDTO updatedReport =
                classReportService.updateReport(
                        reportId,
                        request,
                        authenticatedTeacherId);

        return ResponseEntity.ok(updatedReport);
    }
}