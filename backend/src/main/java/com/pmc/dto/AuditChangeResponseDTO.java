package com.pmc.dto;

import lombok.Getter;
import lombok.AllArgsConstructor;

@Getter
@AllArgsConstructor
public class AuditChangeResponseDTO {

    private String field;
    private String oldValue;
    private String newValue;
}