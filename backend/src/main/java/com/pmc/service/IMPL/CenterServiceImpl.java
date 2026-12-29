package com.pmc.service.IMPL;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.pmc.dto.CenterRequestDTO;
import com.pmc.dto.CenterResponseDTO;
import com.pmc.dto.CenterUpdateRequestDTO;
import com.pmc.entity.Center;
import com.pmc.exception.ResourceNotFoundException;
import com.pmc.repository.CenterRepository;
import com.pmc.service.CenterService;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class CenterServiceImpl implements CenterService {

    private final CenterRepository centerRepository;

    // 1. Create centre
    @Override
    @Transactional
    public CenterResponseDTO createCenter(
            CenterRequestDTO request) {

        String name = request.getName().trim();

        if (centerRepository.existsByNameIgnoreCase(name)) {

            throw new IllegalArgumentException(
                    "Centre name already exists");
        }

        Center center = new Center();

        center.setName(name);
        center.setLocation(
                normalizeLocation(request.getLocation()));

        center.setActive(true);

        Center savedCenter =
                centerRepository.saveAndFlush(center);

        return toResponseDTO(savedCenter);
    }

    // 2. List centres with optional status filter
    @Override
    @Transactional(readOnly = true)
    public Page<CenterResponseDTO> getCenters(
            Boolean active,
            Pageable pageable) {

        Page<Center> centers;

        if (active == null) {

            centers = centerRepository.findAll(pageable);

        } else {

            centers = centerRepository.findByActive(
                    active, pageable);
        }

        return centers.map(this::toResponseDTO);
    }

    // 3. Get centre details
    @Override
    @Transactional(readOnly = true)
    public CenterResponseDTO getCenterById(
            Long centerId) {

        Center center = findCenter(centerId);

        return toResponseDTO(center);
    }

    // 4. Update centre
    @Override
    @Transactional
    public CenterResponseDTO updateCenter(
            Long centerId,
            CenterUpdateRequestDTO request) {

        Center center = findCenter(centerId);

        if (request.getName() == null
                && request.getLocation() == null) {

            throw new IllegalArgumentException(
                    "At least one field must be provided for update");
        }

        if (request.getName() != null) {

            String name = request.getName().trim();

            boolean duplicate = centerRepository
                    .existsByNameIgnoreCaseAndIdNot(
                            name, centerId);

            if (duplicate) {

                throw new IllegalArgumentException(
                        "Centre name already exists");
            }

            center.setName(name);
        }

        if (request.getLocation() != null) {

            center.setLocation(
                    normalizeLocation(request.getLocation()));
        }

        Center updatedCenter =
                centerRepository.saveAndFlush(center);

        return toResponseDTO(updatedCenter);
    }

    // 5. Activate centre
    @Override
    @Transactional
    public CenterResponseDTO activateCenter(
            Long centerId) {

        Center center = findCenter(centerId);

        if (center.isActive()) {

            return toResponseDTO(center);
        }

        center.setActive(true);

        return toResponseDTO(
                centerRepository.saveAndFlush(center));
    }

    // 6. Deactivate centre
    @Override
    @Transactional
    public CenterResponseDTO deactivateCenter(
            Long centerId) {

        Center center = findCenter(centerId);

        if (!center.isActive()) {

            return toResponseDTO(center);
        }

        center.setActive(false);

        return toResponseDTO(
                centerRepository.saveAndFlush(center));
    }

    // Reusable centre lookup
    private Center findCenter(Long centerId) {

        if (centerId == null || centerId <= 0) {

            throw new IllegalArgumentException(
                    "Centre ID must be a positive number");
        }

        return centerRepository.findById(centerId)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Centre not found with ID: "
                                        + centerId));
    }

    // Normalize optional location
    private String normalizeLocation(String location) {

        if (location == null || location.isBlank()) {

            return null;
        }

        return location.trim();
    }

    // Entity to DTO mapper
    private CenterResponseDTO toResponseDTO(Center center) {

        return CenterResponseDTO.builder()
                .id(center.getId())
                .name(center.getName())
                .location(center.getLocation())
                .active(center.isActive())
                .createdAt(center.getCreatedAt())
                .updatedAt(center.getUpdatedAt())
                .build();
    }
}