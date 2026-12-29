package com.pmc.service;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import com.pmc.dto.CenterRequestDTO;
import com.pmc.dto.CenterResponseDTO;
import com.pmc.dto.CenterUpdateRequestDTO;

public interface CenterService {

    CenterResponseDTO createCenter(
            CenterRequestDTO request);

    Page<CenterResponseDTO> getCenters(
            Boolean active,
            Pageable pageable);

    CenterResponseDTO getCenterById(
            Long centerId);

    CenterResponseDTO updateCenter(
            Long centerId,
            CenterUpdateRequestDTO request);

    CenterResponseDTO activateCenter(
            Long centerId);

    CenterResponseDTO deactivateCenter(
            Long centerId);
}