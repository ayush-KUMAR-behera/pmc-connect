package com.pmc.service.IMPL;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.pmc.dto.TeacherAssignmentRequestDTO;
import com.pmc.entity.Center;
import com.pmc.entity.Role;
import com.pmc.entity.TeacherAssignment;
import com.pmc.entity.User;
import com.pmc.entity.UserStatus;
import com.pmc.exception.ResourceNotFoundException;
import com.pmc.repository.CenterRepository;
import com.pmc.repository.TeacherAssignmentRepository;
import com.pmc.repository.UserRepository;
import com.pmc.service.TeacherAssignmentService;

import lombok.RequiredArgsConstructor;
import java.util.List;
import com.pmc.dto.TeacherAssignmentResponseDTO;
@Service
@RequiredArgsConstructor
@Transactional
public class TeacherAssignmentServiceImpl implements TeacherAssignmentService {

    private final UserRepository userRepository;
    private final CenterRepository centerRepository;
    private final TeacherAssignmentRepository teacherAssignmentRepository;

    @Override
    public String assignTeacherToCenter(TeacherAssignmentRequestDTO request) {

        User teacher = userRepository.findById(request.getTeacherId())
                .orElseThrow(() -> new ResourceNotFoundException("Teacher not found"));

        if (teacher.getRole() != Role.TEACHER) {
            throw new IllegalArgumentException(
                    "Only teacher accounts can be assigned to centres");
        }

        if (teacher.getStatus() != UserStatus.APPROVED) {
            throw new IllegalArgumentException(
                    "Only approved teachers can be assigned to centres");
        }

        Center center = centerRepository.findById(request.getCenterId())
                .orElseThrow(() -> new ResourceNotFoundException("Centre not found"));

        if (!center.isActive()) {
            throw new IllegalArgumentException(
                    "Cannot assign teachers to an inactive centre");
        }

        boolean alreadyAssigned =
                teacherAssignmentRepository.existsByTeacherIdAndCenterIdAndActiveTrue(
                        teacher.getId(), center.getId());

        if (alreadyAssigned) {
            throw new IllegalArgumentException(
                    "Teacher is already assigned to this centre");
        }

        TeacherAssignment assignment = new TeacherAssignment();
        assignment.setTeacher(teacher);
        assignment.setCenter(center);
        assignment.setActive(true);

        teacherAssignmentRepository.save(assignment);

        return "Teacher assigned to centre successfully";
    }
    
    @Override
    @Transactional(readOnly = true)
    public List<TeacherAssignmentResponseDTO> getAllAssignments() {

        return teacherAssignmentRepository
                .findAllWithTeacherAndCenter()
                .stream()
                .map(assignment -> new TeacherAssignmentResponseDTO(
                        assignment.getId(),
                        assignment.getTeacher().getId(),
                        assignment.getTeacher().getFullName(),
                        assignment.getTeacher().getEmail(),
                        assignment.getCenter().getId(),
                        assignment.getCenter().getName(),
                        assignment.getCenter().getLocation(),
                        assignment.getAssignedAt(),
                        assignment.isActive()
                ))
                .toList();
    }
    
    @Override
    @Transactional
    public String deactivateAssignment(Long assignmentId) {

        if (assignmentId == null || assignmentId <= 0) {
            throw new IllegalArgumentException(
                    "Assignment ID must be a positive number");
        }

        TeacherAssignment assignment =
                teacherAssignmentRepository
                        .findById(assignmentId)
                        .orElseThrow(() ->
                                new ResourceNotFoundException(
                                        "Assignment not found with ID: "
                                        + assignmentId));

        if (!assignment.isActive()) {
            throw new IllegalArgumentException(
                    "Assignment is already inactive");
        }

        assignment.setActive(false);

        teacherAssignmentRepository.save(assignment);

        return "Teacher assignment deactivated successfully";
    }
}
