package com.pmc.service;
import java.util.List;
import com.pmc.dto.TeacherAssignmentResponseDTO;
import com.pmc.dto.TeacherAssignmentRequestDTO;

public interface TeacherAssignmentService {

    String assignTeacherToCenter(TeacherAssignmentRequestDTO request);
    List<TeacherAssignmentResponseDTO> getAllAssignments();
    String deactivateAssignment(Long assignmentId);
}
