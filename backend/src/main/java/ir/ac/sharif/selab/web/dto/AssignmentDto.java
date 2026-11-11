package ir.ac.sharif.selab.web.dto;

import ir.ac.sharif.selab.domain.AssignmentStatus;

import java.time.Instant;

public record AssignmentDto(
        Long id,
        Long courseId,
        String courseTitle,
        String title,
        String description,
        Instant dueAt,
        AssignmentStatus status,
        boolean submitted,
        long submissionCount) {
}
