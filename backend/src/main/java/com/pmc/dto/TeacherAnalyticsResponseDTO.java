package com.pmc.dto;

import lombok.Getter;
import lombok.AllArgsConstructor;

@Getter
@AllArgsConstructor
public class TeacherAnalyticsResponseDTO {

    private Long teacherId;
    private String teacherName;

    private long totalClasses;
    private long totalStudents;
    private long presentStudents;
    private long absentStudents;
    private double attendancePercentage;
}