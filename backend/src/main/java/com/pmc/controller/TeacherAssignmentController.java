
package com.pmc.controller;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.pmc.dto.TeacherAssignmentRequestDTO;
import com.pmc.service.TeacherAssignmentService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import java.util.List;
import com.pmc.dto.TeacherAssignmentResponseDTO;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
@RestController
@RequestMapping("/api/v1/admin/teacher-assign")
@RequiredArgsConstructor
public class TeacherAssignmentController {

    private final TeacherAssignmentService teacherAssignmentService;

    @PostMapping
    public ResponseEntity<String> assignTeacher(
            @Valid @RequestBody TeacherAssignmentRequestDTO request) {

        String message =
                teacherAssignmentService.assignTeacherToCenter(request);

        return ResponseEntity.status(HttpStatus.CREATED).body(message);
    }
    
    @GetMapping
    public ResponseEntity<List<TeacherAssignmentResponseDTO>> getAllAssignments() {

        List<TeacherAssignmentResponseDTO> assignments =
                teacherAssignmentService.getAllAssignments();

        return ResponseEntity.status(HttpStatus.OK).body(assignments);
    }
}
