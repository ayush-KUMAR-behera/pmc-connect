package com.pmc.dto;

import java.time.LocalDateTime;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class TeacherAssignmentResponseDTO {

    private Long assignmentId;
    private Long teacherId;
    private String teacherName;
    private String teacherEmail;
    private Long centerId;
    private String centerName;
    private String centerLocation;
    private LocalDateTime assignedAt;
    private boolean active;
}