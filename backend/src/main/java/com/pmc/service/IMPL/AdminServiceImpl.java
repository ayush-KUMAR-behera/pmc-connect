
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
}
