package com.pmc.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import com.pmc.entity.ClassReportAudit;

public interface ClassReportAuditRepository
        extends JpaRepository<ClassReportAudit, Long> {

    @EntityGraph(attributePaths = {
        "report",
        "correctedBy"
    })
    Page<ClassReportAudit> findByReportId(
            Long reportId,
            Pageable pageable);

    @Override
    @EntityGraph(attributePaths = {
        "report",
        "correctedBy"
    })
    Page<ClassReportAudit> findAll(
            Pageable pageable);
}