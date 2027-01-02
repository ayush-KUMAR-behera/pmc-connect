package com.pmc.entity;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import jakarta.persistence.*;

import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@NoArgsConstructor
@Entity
@Table(name = "class_report_audits")
public class ClassReportAudit {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "report_id",
                nullable = false,
                updatable = false)
    private ClassReport report;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "corrected_by",
                nullable = false,
                updatable = false)
    private User correctedBy;

    @Column(nullable = false,
            length = 500,
            updatable = false)
    private String reason;

    @Column(nullable = false, updatable = false)
    private LocalDateTime correctedAt;

    @OneToMany(
        mappedBy = "audit",
        cascade = CascadeType.PERSIST
    )
    @OrderBy("id ASC")
    @org.hibernate.annotations.BatchSize(size = 50)
    private List<ClassReportAuditChange> changes =
            new ArrayList<>();

    public ClassReportAudit(
            ClassReport report,
            User correctedBy,
            String reason) {

        this.report = report;
        this.correctedBy = correctedBy;
        this.reason = reason;
    }

    public void addChange(
            String fieldName,
            String oldValue,
            String newValue) {

        changes.add(new ClassReportAuditChange(
                this,
                fieldName,
                oldValue,
                newValue
        ));
    }

    @PrePersist
    protected void onCreate() {
        correctedAt = LocalDateTime.now();
    }
}