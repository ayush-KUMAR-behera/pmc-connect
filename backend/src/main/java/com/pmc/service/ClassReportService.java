
package com.pmc.service;

import com.pmc.dto.ClassReportRequestDTO;
import com.pmc.dto.ClassReportResponseDTO;
import java.time.LocalDate;
import java.util.List;
public interface ClassReportService {

    ClassReportResponseDTO createReport(
            ClassReportRequestDTO request,
            Long authenticatedTeacherId);
    
    List<ClassReportResponseDTO> searchReports(
            Long centerId,
            LocalDate startDate,
            LocalDate endDate);
    
}



