package com.pmc.dto;

import java.time.LocalTime;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonSetter;
import com.fasterxml.jackson.annotation.Nulls;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class ClassReportUpdateRequestDTO {

    @JsonSetter(nulls = Nulls.FAIL)
    @Size(max = 50, message = "Class name cannot exceed 50 characters")
    @Pattern(regexp = "(?s).*\\S.*", message = "Class name cannot be blank")
    private String className;

    @JsonSetter(nulls = Nulls.FAIL)
    @Size(max = 100, message = "Subject cannot exceed 100 characters")
    @Pattern(regexp = "(?s).*\\S.*", message = "Subject cannot be blank")
    private String subject;

    @JsonSetter(nulls = Nulls.FAIL)
    @JsonFormat(pattern = "HH:mm")
    private LocalTime startTime;

    @JsonSetter(nulls = Nulls.FAIL)
    @JsonFormat(pattern = "HH:mm")
    private LocalTime endTime;

    @JsonSetter(nulls = Nulls.FAIL)
    @Min(value = 1, message = "Total students must be at least 1")
    private Integer totalStudents;

    @JsonSetter(nulls = Nulls.FAIL)
    @Min(value = 0, message = "Present students cannot be negative")
    private Integer presentStudents;

    @JsonSetter(nulls = Nulls.FAIL)
    @Size(max = 500, message = "Topics covered cannot exceed 500 characters")
    @Pattern(regexp = "(?s).*\\S.*", message = "Topics covered cannot be blank")
    private String topicsCovered;
}