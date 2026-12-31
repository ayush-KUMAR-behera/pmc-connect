package com.pmc.service.IMPL;

import java.util.List;

import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.pmc.dto.TeacherCenterResponseDTO;
import com.pmc.dto.TeacherProfileResponseDTO;
import com.pmc.entity.Role;
import com.pmc.entity.User;
import com.pmc.entity.UserStatus;
import com.pmc.repository.TeacherAssignmentRepository;
import com.pmc.repository.UserRepository;
import com.pmc.service.TeacherService;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class TeacherServiceImpl implements TeacherService {

    private final UserRepository userRepository;

    private final TeacherAssignmentRepository
            teacherAssignmentRepository;

    @Override
    public TeacherProfileResponseDTO getMyProfile(
            String authenticatedEmail) {

        User teacher =
                getAuthenticatedTeacher(authenticatedEmail);

        return new TeacherProfileResponseDTO(
                teacher.getId(),
                teacher.getFullName(),
                teacher.getEmail(),
                teacher.getRole(),
                teacher.getStatus(),
                teacher.getCreatedAt(),
                teacher.getUpdatedAt()
        );
    }

    @Override
    public List<TeacherCenterResponseDTO> getMyCenters(
            String authenticatedEmail) {

        User teacher =
                getAuthenticatedTeacher(authenticatedEmail);

        return teacherAssignmentRepository
                .findActiveAssignmentsWithCenters(
                        teacher.getId())
                .stream()
                .map(assignment ->
                        new TeacherCenterResponseDTO(
                                assignment.getCenter().getId(),
                                assignment.getCenter().getName(),
                                assignment.getCenter().getLocation(),
                                assignment.getCenter().isActive()
                        ))
                .toList();
    }

    private User getAuthenticatedTeacher(
            String authenticatedEmail) {

        User teacher = userRepository
                .findByEmailIgnoreCase(authenticatedEmail)
                .orElseThrow(() ->
                        new AccessDeniedException(
                                "Authenticated teacher not found"));

        if (teacher.getRole() != Role.TEACHER) {

            throw new AccessDeniedException(
                    "Only teachers can access this resource");
        }

        if (teacher.getStatus() != UserStatus.APPROVED) {

            throw new AccessDeniedException(
                    "Only approved teachers can access this resource");
        }

        return teacher;
    }
}