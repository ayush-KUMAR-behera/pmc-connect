package com.pmc.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.pmc.entity.TeacherAssignment;

public interface TeacherAssignmentRepository
        extends JpaRepository<TeacherAssignment, Long> {

    List<TeacherAssignment> findByTeacherIdAndActiveTrue(
            Long teacherId);

    List<TeacherAssignment> findByCenterIdAndActiveTrue(
            Long centerId);

    boolean existsByTeacherIdAndCenterIdAndActiveTrue(
            Long teacherId, Long centerId);

    @Query("""
        SELECT ta FROM TeacherAssignment ta
        JOIN FETCH ta.teacher
        JOIN FETCH ta.center
        ORDER BY ta.id DESC
        """)
    List<TeacherAssignment> findAllWithTeacherAndCenter();

    @Query("""
        SELECT ta FROM TeacherAssignment ta
        JOIN FETCH ta.center c
        WHERE ta.teacher.id = :teacherId
        AND ta.active = true
        AND c.active = true
        ORDER BY c.name ASC, c.id ASC
        """)
    List<TeacherAssignment> findActiveAssignmentsWithCenters(
            @Param("teacherId") Long teacherId);
}