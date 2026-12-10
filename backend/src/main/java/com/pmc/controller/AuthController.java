
package com.pmc.controller;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import com.pmc.dto.RegisterRequestDTO;
import com.pmc.service.AuthService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/v1/auth")
@RequiredArgsConstructor
@Validated
public class AuthController {

    private final AuthService authService;

    @PostMapping("/register")
    public ResponseEntity<String> registerTeacher(
            @Valid @RequestBody RegisterRequestDTO request) {

        String message = authService.registerTeacher(request);

        return ResponseEntity.status(HttpStatus.CREATED).body(message);
    }
}
