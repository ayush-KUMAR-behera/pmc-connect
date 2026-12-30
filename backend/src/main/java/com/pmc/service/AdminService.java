package com.pmc.service;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import com.pmc.dto.TeacherResponseDTO;
import com.pmc.entity.UserStatus;

public interface AdminService {

    String approveTeacher(Long teacherId);

    String rejectTeacher(Long teacherId);

    Page<TeacherResponseDTO> searchTeachers(
            UserStatus status,
            String search,
            Pageable pageable);

    TeacherResponseDTO getTeacherById(Long teacherId);

    TeacherResponseDTO deactivateTeacher(Long teacherId);

    TeacherResponseDTO reactivateTeacher(Long teacherId);
}