package com.pmc.dto;

import java.time.LocalDateTime;

import com.pmc.entity.Role;
import com.pmc.entity.UserStatus;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class TeacherProfileResponseDTO {

    private Long id;
    private String fullName;
    private String email;
    private Role role;
    private UserStatus status;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}