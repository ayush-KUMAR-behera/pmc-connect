package com.pmc.controller;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.pmc.dto.TeacherResponseDTO;
import com.pmc.entity.UserStatus;
import com.pmc.service.AdminService;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/v1/admin")
@RequiredArgsConstructor
public class AdminController {

    private final AdminService adminService;

    @PutMapping("/teachers/{id}/approve")
    public ResponseEntity<String> approveTeacher(
            @PathVariable Long id) {

        return ResponseEntity.ok(
                adminService.approveTeacher(id));
    }

    @PutMapping("/teachers/{id}/reject")
    public ResponseEntity<String> rejectTeacher(
            @PathVariable Long id) {

        return ResponseEntity.ok(
                adminService.rejectTeacher(id));
    }

    @GetMapping("/teachers")
    public ResponseEntity<Page<TeacherResponseDTO>> getTeachers(

            @RequestParam(required = false)
            String status,

            @RequestParam(required = false)
            String search,

            @RequestParam(defaultValue = "0")
            int page,

            @RequestParam(defaultValue = "10")
            int size,

            @RequestParam(defaultValue = "createdAt")
            String sortBy,

            @RequestParam(defaultValue = "desc")
            String direction) {

        UserStatus teacherStatus = parseStatus(status);

        Pageable pageable =
                buildPageable(page, size, sortBy, direction);

        return ResponseEntity.ok(
                adminService.searchTeachers(
                        teacherStatus,
                        search,
                        pageable));
    }

    @GetMapping("/teachers/{id}")
    public ResponseEntity<TeacherResponseDTO> getTeacher(
            @PathVariable Long id) {

        return ResponseEntity.ok(
                adminService.getTeacherById(id));
    }

    @PatchMapping("/teachers/{id}/deactivate")
    public ResponseEntity<TeacherResponseDTO> deactivateTeacher(
            @PathVariable Long id) {

        return ResponseEntity.ok(
                adminService.deactivateTeacher(id));
    }

    @PatchMapping("/teachers/{id}/reactivate")
    public ResponseEntity<TeacherResponseDTO> reactivateTeacher(
            @PathVariable Long id) {

        return ResponseEntity.ok(
                adminService.reactivateTeacher(id));
    }

    private UserStatus parseStatus(String status) {

        if (status == null) {
            return null;
        }

        try {
            return UserStatus.valueOf(
                    status.trim().toUpperCase(
                            java.util.Locale.ROOT));

        } catch (IllegalArgumentException ex) {

            throw new IllegalArgumentException(
                    "Status must be PENDING, APPROVED, "
                    + "REJECTED or INACTIVE");
        }
    }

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
                "id|fullName|email|status|createdAt|updatedAt")) {

            throw new IllegalArgumentException(
                    "Invalid sort field");
        }

        Sort.Direction sortDirection;

        try {
            sortDirection =
                    Sort.Direction.fromString(direction);

        } catch (IllegalArgumentException ex) {

            throw new IllegalArgumentException(
                    "Direction must be 'asc' or 'desc'");
        }

        Sort sort = Sort.by(sortDirection, sortBy);

        if (!"id".equals(sortBy)) {
            sort = sort.and(
                    Sort.by(sortDirection, "id"));
        }

        return PageRequest.of(page, size, sort);
    }
}