package ir.ac.sharif.selab.web.dto;

public record AssignmentRateDto(
        Long assignmentId,
        String title,
        long submissionCount,
        double ratePercent) {
}
