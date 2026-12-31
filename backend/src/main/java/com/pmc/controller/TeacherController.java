package com.pmc.controller;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.pmc.dto.TeacherCenterResponseDTO;
import com.pmc.dto.TeacherProfileResponseDTO;
import com.pmc.service.TeacherService;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/v1/teachers")
@RequiredArgsConstructor
public class TeacherController {

    private final TeacherService teacherService;

    @GetMapping("/me")
    public ResponseEntity<TeacherProfileResponseDTO> getMyProfile(
            Authentication authentication) {

        return ResponseEntity.ok(
                teacherService.getMyProfile(
                        authentication.getName()));
    }

    @GetMapping("/me/centers")
    public ResponseEntity<List<TeacherCenterResponseDTO>>
            getMyCenters(Authentication authentication) {

        return ResponseEntity.ok(
                teacherService.getMyCenters(
                        authentication.getName()));
    }
}