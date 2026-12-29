package com.pmc.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class CenterRequestDTO {

    @NotBlank(message = "Centre name is required")
    @Size(max = 100,
          message = "Centre name cannot exceed 100 characters")
    private String name;

    @Size(max = 150,
          message = "Location cannot exceed 150 characters")
    private String location;
}