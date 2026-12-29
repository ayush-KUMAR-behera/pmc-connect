package com.pmc.dto;

import java.time.LocalDateTime;

import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class CenterResponseDTO {

    private Long id;

    private String name;

    private String location;

    private boolean active;

    private LocalDateTime createdAt;

    private LocalDateTime updatedAt;
}