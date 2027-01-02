package com.pmc.dto;

import java.time.LocalDateTime;
import java.util.List;

import lombok.Getter;
import lombok.AllArgsConstructor;

@Getter
@AllArgsConstructor
public class ClassReportAuditResponseDTO {

    private Long id;

    private Long reportId;

    private Long correctedById;

    private String correctedByName;

    private String reason;

    private List<AuditChangeResponseDTO> changes;

    private LocalDateTime correctedAt;
}