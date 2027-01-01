
package com.pmc.repository;

import java.time.LocalDate;
import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.repository.query.Param;
import org.springframework.data.jpa.repository.Query;

import com.pmc.entity.ClassReport;
import com.pmc.repository.projection.AttendanceProjection;
import com.pmc.repository.projection.GroupedAttendanceProjection;
import com.pmc.repository.projection.AttendanceProjection;
import com.pmc.repository.projection.GroupedAttendanceProjection;
public interface ClassReportRepository
        extends JpaRepository<ClassReport, Long> {

    List<ClassReport> findByTeacherId(Long teacherId);

    List<ClassReport> findByCenterId(Long centerId);

    List<ClassReport> findByReportDate(LocalDate reportDate);

    List<ClassReport> findByTeacherIdAndReportDate(
            Long teacherId, LocalDate reportDate);

    List<ClassReport> findByCenterIdAndReportDateBetween(
            Long centerId, LocalDate startDate, LocalDate endDate);

    @Query(
        value = """
            SELECT r FROM ClassReport r
            JOIN FETCH r.teacher
            JOIN FETCH r.center
            WHERE (:centerId IS NULL OR r.center.id = :centerId)
              AND (:startDate IS NULL OR r.reportDate >= :startDate)
              AND (:endDate IS NULL OR r.reportDate <= :endDate)
            """,
        countQuery = """
            SELECT COUNT(r) FROM ClassReport r
            WHERE (:centerId IS NULL OR r.center.id = :centerId)
              AND (:startDate IS NULL OR r.reportDate >= :startDate)
              AND (:endDate IS NULL OR r.reportDate <= :endDate)
            """
    )
    Page<ClassReport> searchReports(
            @Param("centerId") Long centerId,
            @Param("startDate") LocalDate startDate,
            @Param("endDate") LocalDate endDate,
            Pageable pageable);
    
    @Query(
    	    value = """
    	        SELECT r FROM ClassReport r
    	        JOIN FETCH r.teacher
    	        JOIN FETCH r.center
    	        WHERE r.teacher.id = :teacherId
    	          AND (:centerId IS NULL OR r.center.id = :centerId)
    	          AND (:startDate IS NULL OR r.reportDate >= :startDate)
    	          AND (:endDate IS NULL OR r.reportDate <= :endDate)
    	        """,
    	    countQuery = """
    	        SELECT COUNT(r) FROM ClassReport r
    	        WHERE r.teacher.id = :teacherId
    	          AND (:centerId IS NULL OR r.center.id = :centerId)
    	          AND (:startDate IS NULL OR r.reportDate >= :startDate)
    	          AND (:endDate IS NULL OR r.reportDate <= :endDate)
    	        """
    	)
    	Page<ClassReport> searchTeacherReports(
    	        @Param("teacherId") Long teacherId,
    	        @Param("centerId") Long centerId,
    	        @Param("startDate") LocalDate startDate,
    	        @Param("endDate") LocalDate endDate,
    	        Pageable pageable);
    
    @Query("""
    	    SELECT
    	        COUNT(r) AS totalClasses,
    	        COALESCE(SUM(r.totalStudents), 0)
    	            AS totalStudents,
    	        COALESCE(SUM(r.presentStudents), 0)
    	            AS presentStudents
    	    FROM ClassReport r
    	    WHERE (:startDate IS NULL
    	           OR r.reportDate >= :startDate)
    	      AND (:endDate IS NULL
    	           OR r.reportDate <= :endDate)
    	    """)
    	AttendanceProjection getAttendanceSummary(
    	        @Param("startDate") LocalDate startDate,
    	        @Param("endDate") LocalDate endDate);
    
    @Query("""
    	    SELECT
    	        c.id AS groupId,
    	        c.name AS groupName,
    	        COUNT(r) AS totalClasses,
    	        COALESCE(SUM(r.totalStudents), 0)
    	            AS totalStudents,
    	        COALESCE(SUM(r.presentStudents), 0)
    	            AS presentStudents
    	    FROM ClassReport r
    	    JOIN r.center c
    	    WHERE (:startDate IS NULL
    	           OR r.reportDate >= :startDate)
    	      AND (:endDate IS NULL
    	           OR r.reportDate <= :endDate)
    	    GROUP BY c.id, c.name
    	    ORDER BY c.name ASC, c.id ASC
    	    """)
    	List<GroupedAttendanceProjection> getCenterAnalytics(
    	        @Param("startDate") LocalDate startDate,
    	        @Param("endDate") LocalDate endDate);
    
    @Query("""
    	    SELECT
    	        t.id AS groupId,
    	        t.fullName AS groupName,
    	        COUNT(r) AS totalClasses,
    	        COALESCE(SUM(r.totalStudents), 0)
    	            AS totalStudents,
    	        COALESCE(SUM(r.presentStudents), 0)
    	            AS presentStudents
    	    FROM ClassReport r
    	    JOIN r.teacher t
    	    WHERE (:startDate IS NULL
    	           OR r.reportDate >= :startDate)
    	      AND (:endDate IS NULL
    	           OR r.reportDate <= :endDate)
    	    GROUP BY t.id, t.fullName
    	    ORDER BY t.fullName ASC, t.id ASC
    	    """)
    	List<GroupedAttendanceProjection> getTeacherAnalytics(
    	        @Param("startDate") LocalDate startDate,
    	        @Param("endDate") LocalDate endDate);
    
}
