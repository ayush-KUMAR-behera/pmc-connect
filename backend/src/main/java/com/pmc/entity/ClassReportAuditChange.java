package com.pmc.entity;

import jakarta.persistence.*;

import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@NoArgsConstructor
@Entity
@Table(name = "class_report_audit_changes")
public class ClassReportAuditChange {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "audit_id",
                nullable = false,
                updatable = false)
    private ClassReportAudit audit;

    @Column(nullable = false,
            length = 50,
            updatable = false)
    private String fieldName;

    @Column(nullable = false,
            columnDefinition = "TEXT",
            updatable = false)
    private String oldValue;

    @Column(nullable = false,
            columnDefinition = "TEXT",
            updatable = false)
    private String newValue;

    public ClassReportAuditChange(
            ClassReportAudit audit,
            String fieldName,
            String oldValue,
            String newValue) {

        this.audit = audit;
        this.fieldName = fieldName;
        this.oldValue = oldValue;
        this.newValue = newValue;
    }
}