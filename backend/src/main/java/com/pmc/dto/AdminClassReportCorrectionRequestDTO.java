package com.pmc.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class AdminClassReportCorrectionRequestDTO
        extends ClassReportUpdateRequestDTO {

    @NotBlank(message = "Correction reason is required")
    @Size(
        max = 500,
        message = "Correction reason cannot exceed 500 characters"
    )
    private String reason;
}