package com.pmc.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class TeacherCenterResponseDTO {

    private Long centerId;
    private String centerName;
    private String location;
    private boolean active;
}