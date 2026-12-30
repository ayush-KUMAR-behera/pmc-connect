package com.pmc.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.pmc.dto.TeacherAssignmentRequestDTO;
import com.pmc.dto.TeacherAssignmentResponseDTO;
import com.pmc.service.TeacherAssignmentService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/v1/admin/teacher-assign")
@RequiredArgsConstructor
public class TeacherAssignmentController {

    private final TeacherAssignmentService
            teacherAssignmentService;

    @PostMapping
    public ResponseEntity<String> assignTeacher(
            @Valid @RequestBody
            TeacherAssignmentRequestDTO request) {

        String message =
                teacherAssignmentService
                        .assignTeacherToCenter(request);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(message);
    }

    @GetMapping
    public ResponseEntity<List<TeacherAssignmentResponseDTO>>
            getAllAssignments() {

        return ResponseEntity.ok(
                teacherAssignmentService.getAllAssignments());
    }

    @PatchMapping("/{id}/deactivate")
    public ResponseEntity<String> deactivateAssignment(
            @PathVariable Long id) {

        return ResponseEntity.ok(
                teacherAssignmentService
                        .deactivateAssignment(id));
    }
}