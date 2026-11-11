package ir.ac.sharif.selab.web.dto;

import java.time.Instant;

public record AnnouncementDto(
        Long id,
        String title,
        String body,
        Instant createdAt,
        int audienceCount,
        String audienceSummary) {
}
