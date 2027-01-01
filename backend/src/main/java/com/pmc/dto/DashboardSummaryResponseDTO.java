package com.pmc.dto;

import lombok.Getter;
import lombok.AllArgsConstructor;

@Getter
@AllArgsConstructor
public class DashboardSummaryResponseDTO {

    private long totalTeachers;
    private long approvedTeachers;
    private long pendingTeachers;
    private long inactiveTeachers;
    private long rejectedTeachers;

    private long totalCenters;
    private long activeCenters;
    private long inactiveCenters;

    private long activeAssignments;
    private long totalClassReports;
}