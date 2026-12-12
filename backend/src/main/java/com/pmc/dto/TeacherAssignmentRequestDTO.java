package com.pmc.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class TeacherAssignmentRequestDTO {

    @NotNull(message = "Teacher ID is required")
    @Positive(message = "Teacher ID must be positive")
    private Long teacherId;

    @NotNull(message = "Centre ID is required")
    @Positive(message = "Centre ID must be positive")
    private Long centerId;
}
