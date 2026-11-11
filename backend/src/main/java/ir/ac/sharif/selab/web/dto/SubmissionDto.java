package ir.ac.sharif.selab.web.dto;

import java.time.Instant;

public record SubmissionDto(
        Long id,
        Long assignmentId,
        String assignmentTitle,
        String studentName,
        String content,
        String url,
        Instant submittedAt,
        Integer grade,
        String letter,
        String feedback,
        Instant reviewedAt) {
}
