package com.pmc.dto;

import com.fasterxml.jackson.annotation.JsonSetter;
import com.fasterxml.jackson.annotation.Nulls;

import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class CenterUpdateRequestDTO {

    @JsonSetter(nulls = Nulls.FAIL)
    @Size(max = 100,
          message = "Centre name cannot exceed 100 characters")
    @Pattern(regexp = "(?s).*\\S.*",
             message = "Centre name cannot be blank")
    private String name;

    @JsonSetter(nulls = Nulls.FAIL)
    @Size(max = 150,
          message = "Location cannot exceed 150 characters")
    private String location;
}