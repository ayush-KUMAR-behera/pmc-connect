package com.pmc.service;

import com.pmc.dto.TeacherAssignmentRequestDTO;

public interface TeacherAssignmentService {

    String assignTeacherToCenter(TeacherAssignmentRequestDTO request);
}
