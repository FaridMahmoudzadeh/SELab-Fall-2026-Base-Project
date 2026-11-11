package ir.ac.sharif.selab.web.dto;

import ir.ac.sharif.selab.domain.CourseStatus;

public record CourseDto(
        Long id,
        String code,
        String title,
        String instructorName,
        CourseStatus status,
        long enrollmentCount,
        boolean enrolled) {
}
