package com.pmc.service;

import java.util.List;

import com.pmc.dto.TeacherProfileResponseDTO;
import com.pmc.dto.TeacherCenterResponseDTO;

public interface TeacherService {

    TeacherProfileResponseDTO getMyProfile(
            String authenticatedEmail);

    List<TeacherCenterResponseDTO> getMyCenters(
            String authenticatedEmail);
}