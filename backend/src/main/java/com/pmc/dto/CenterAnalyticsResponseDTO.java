package com.pmc.dto;

import lombok.Getter;
import lombok.AllArgsConstructor;

@Getter
@AllArgsConstructor
public class CenterAnalyticsResponseDTO {

    private Long centerId;
    private String centerName;

    private long totalClasses;
    private long totalStudents;
    private long presentStudents;
    private long absentStudents;
    private double attendancePercentage;
}