
package com.pmc.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.pmc.service.AdminService;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/v1/admin")
@RequiredArgsConstructor
public class AdminController {

    private final AdminService adminService;

    @PutMapping("/teachers/{id}/approve")
    public ResponseEntity<String> approveTeacher(@PathVariable Long id) {

        String message = adminService.approveTeacher(id);

        return ResponseEntity.ok(message);
    }

    @PutMapping("/teachers/{id}/reject")
    public ResponseEntity<String> rejectTeacher(@PathVariable Long id) {

        String message = adminService.rejectTeacher(id);

        return ResponseEntity.ok(message);
    }
}
