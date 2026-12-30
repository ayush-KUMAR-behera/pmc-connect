
package com.pmc.service.IMPL;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.pmc.entity.Role;
import com.pmc.entity.User;
import com.pmc.entity.UserStatus;
import com.pmc.repository.UserRepository;
import com.pmc.service.AdminService;
import com.pmc.exception.ResourceNotFoundException;

import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import com.pmc.dto.TeacherResponseDTO;
@Service
@RequiredArgsConstructor
public class AdminServiceImpl implements AdminService {

    private final UserRepository userRepository;

    @Override
    @Transactional
    public String approveTeacher(Long teacherId) {

        User teacher = userRepository.findById(teacherId)
                .orElseThrow(() ->
                        new ResourceNotFoundException("User not found"));

        if (teacher.getRole() != Role.TEACHER) {
            throw new IllegalArgumentException(
                    "Only teacher accounts can be approved");
        }

        if (teacher.getStatus() != UserStatus.PENDING) {
            throw new IllegalArgumentException(
                    "Only pending teachers can be approved");
        }

        teacher.setStatus(UserStatus.APPROVED);
        userRepository.save(teacher);

        return "Teacher approved successfully";
    }

    @Override
    @Transactional
    public String rejectTeacher(Long teacherId) {

        User teacher = userRepository.findById(teacherId)
                .orElseThrow(() ->
                        new ResourceNotFoundException("User not found"));

        if (teacher.getRole() != Role.TEACHER) {
            throw new IllegalArgumentException(
                    "Only teacher accounts can be rejected");
        }

        if (teacher.getStatus() != UserStatus.PENDING) {
            throw new IllegalArgumentException(
                    "Only pending teachers can be rejected");
        }

        teacher.setStatus(UserStatus.REJECTED);
        userRepository.save(teacher);

        return "Teacher rejected successfully";
    }
    @Override
    @Transactional(readOnly = true)
    public Page<TeacherResponseDTO> searchTeachers(
            UserStatus status,
            String search,
            Pageable pageable) {

        if (search != null) {
            search = search.trim();

            if (search.isEmpty()) {
                search = null;
            } else if (search.length() > 150) {
                throw new IllegalArgumentException(
                        "Search cannot exceed 150 characters");
            }
        }

        return userRepository
                .searchTeachers(
                        Role.TEACHER,
                        status,
                        search,
                        pageable)
                .map(this::toTeacherResponseDTO);
    }

    @Override
    @Transactional(readOnly = true)
    public TeacherResponseDTO getTeacherById(Long teacherId) {

        User teacher = findTeacher(teacherId);

        return toTeacherResponseDTO(teacher);
    }

    @Override
    @Transactional
    public TeacherResponseDTO deactivateTeacher(Long teacherId) {

        User teacher = findTeacher(teacherId);

        if (teacher.getStatus() != UserStatus.APPROVED) {
            throw new IllegalArgumentException(
                    "Only approved teachers can be deactivated");
        }

        teacher.setStatus(UserStatus.INACTIVE);

        User updatedTeacher =
                userRepository.saveAndFlush(teacher);

        return toTeacherResponseDTO(updatedTeacher);
    }

    @Override
    @Transactional
    public TeacherResponseDTO reactivateTeacher(Long teacherId) {

        User teacher = findTeacher(teacherId);

        if (teacher.getStatus() != UserStatus.INACTIVE) {
            throw new IllegalArgumentException(
                    "Only inactive teachers can be reactivated");
        }

        teacher.setStatus(UserStatus.APPROVED);

        User updatedTeacher =
                userRepository.saveAndFlush(teacher);

        return toTeacherResponseDTO(updatedTeacher);
    }

    private User findTeacher(Long teacherId) {

        if (teacherId == null || teacherId <= 0) {
            throw new IllegalArgumentException(
                    "Teacher ID must be a positive number");
        }

        return userRepository
                .findByIdAndRole(teacherId, Role.TEACHER)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Teacher not found with ID: "
                                + teacherId));
    }

    private TeacherResponseDTO toTeacherResponseDTO(User teacher) {

        return new TeacherResponseDTO(
                teacher.getId(),
                teacher.getFullName(),
                teacher.getEmail(),
                teacher.getStatus(),
                teacher.getCreatedAt(),
                teacher.getUpdatedAt()
        );
    }
}
