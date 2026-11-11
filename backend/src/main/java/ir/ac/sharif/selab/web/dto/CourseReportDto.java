package ir.ac.sharif.selab.web.dto;

import java.util.List;

public record CourseReportDto(
        Long courseId,
        String code,
        String title,
        long enrollmentCount,
        List<AssignmentRateDto> assignments) {
}
