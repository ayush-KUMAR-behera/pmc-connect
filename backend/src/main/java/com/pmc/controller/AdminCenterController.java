package com.pmc.controller;

import java.net.URI;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.pmc.dto.CenterRequestDTO;
import com.pmc.dto.CenterResponseDTO;
import com.pmc.dto.CenterUpdateRequestDTO;
import com.pmc.service.CenterService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/v1/admin/centers")
@RequiredArgsConstructor
public class AdminCenterController {

    private final CenterService centerService;

    // 1. Create centre
    @PostMapping
    public ResponseEntity<CenterResponseDTO> createCenter(
            @Valid @RequestBody CenterRequestDTO request) {

        CenterResponseDTO response =
                centerService.createCenter(request);

        URI location = URI.create(
                "/api/v1/admin/centers/" + response.getId());

        return ResponseEntity.created(location)
                .body(response);
    }

    // 2. List centres
    @GetMapping
    public ResponseEntity<Page<CenterResponseDTO>> getCenters(

            @RequestParam(required = false)
            Boolean active,

            @RequestParam(defaultValue = "0")
            int page,

            @RequestParam(defaultValue = "10")
            int size,

            @RequestParam(defaultValue = "name")
            String sortBy,

            @RequestParam(defaultValue = "asc")
            String direction) {

        Pageable pageable = buildPageable(
                page, size, sortBy, direction);

        return ResponseEntity.ok(
                centerService.getCenters(active, pageable));
    }

    // 3. Get centre details
    @GetMapping("/{id}")
    public ResponseEntity<CenterResponseDTO> getCenterById(
            @PathVariable Long id) {

        return ResponseEntity.ok(
                centerService.getCenterById(id));
    }

    // 4. Update centre
    @PatchMapping("/{id}")
    public ResponseEntity<CenterResponseDTO> updateCenter(
            @PathVariable Long id,
            @Valid @RequestBody CenterUpdateRequestDTO request) {

        return ResponseEntity.ok(
                centerService.updateCenter(id, request));
    }

    // 5. Activate centre
    @PatchMapping("/{id}/reactivate")
    public ResponseEntity<CenterResponseDTO> activateCenter(
            @PathVariable Long id) {

        return ResponseEntity.ok(
                centerService.activateCenter(id));
    }

    // 6. Deactivate centre
    @PatchMapping("/{id}/deactivate")
    public ResponseEntity<CenterResponseDTO> deactivateCenter(
            @PathVariable Long id) {

        return ResponseEntity.ok(
                centerService.deactivateCenter(id));
    }

    // Pagination and sorting validation
    private Pageable buildPageable(
            int page,
            int size,
            String sortBy,
            String direction) {

        if (page < 0) {

            throw new IllegalArgumentException(
                    "Page number cannot be negative");
        }

        if (size < 1 || size > 100) {

            throw new IllegalArgumentException(
                    "Page size must be between 1 and 100");
        }

        if (!sortBy.matches(
                "id|name|location|active|createdAt|updatedAt")) {

            throw new IllegalArgumentException(
                    "Invalid sort field");
        }

        Sort.Direction sortDirection;

        try {

            sortDirection =
                    Sort.Direction.fromString(direction);

        } catch (IllegalArgumentException ex) {

            throw new IllegalArgumentException(
                    "Direction must be 'asc' or 'desc'");
        }

        Sort sort = Sort.by(sortDirection, sortBy);

        if (!"id".equals(sortBy)) {

            sort = sort.and(
                    Sort.by(sortDirection, "id"));
        }

        return PageRequest.of(page, size, sort);
    }
}