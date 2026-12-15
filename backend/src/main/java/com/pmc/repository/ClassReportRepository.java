
package com.pmc.repository;

import java.time.LocalDate;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.pmc.entity.ClassReport;
import org.springframework.data.repository.query.Param;
import org.springframework.data.jpa.repository.Query;
	public interface ClassReportRepository
        extends JpaRepository<ClassReport, Long> {

    List<ClassReport> findByTeacherId(Long teacherId);

    List<ClassReport> findByCenterId(Long centerId);

    List<ClassReport> findByReportDate(LocalDate reportDate);

    List<ClassReport> findByTeacherIdAndReportDate(
            Long teacherId, LocalDate reportDate);

    List<ClassReport> findByCenterIdAndReportDateBetween(
            Long centerId, LocalDate startDate, LocalDate endDate);
   
    
    @Query("""
            SELECT r FROM ClassReport r
            JOIN FETCH r.teacher
            JOIN FETCH r.center
            WHERE (:centerId IS NULL OR r.center.id = :centerId)
              AND (:startDate IS NULL OR r.reportDate >= :startDate)
              AND (:endDate IS NULL OR r.reportDate <= :endDate)
            ORDER BY r.reportDate DESC, r.id DESC
            """)
        List<ClassReport> searchReports(
                @Param("centerId") Long centerId,
                @Param("startDate") LocalDate startDate,
                @Param("endDate") LocalDate endDate);
}
