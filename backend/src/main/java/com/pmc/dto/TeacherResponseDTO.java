package com.pmc.dto;

import java.time.LocalDateTime;

import com.pmc.entity.UserStatus;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class TeacherResponseDTO {

    private Long id;
    private String fullName;
    private String email;
    private UserStatus status;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}