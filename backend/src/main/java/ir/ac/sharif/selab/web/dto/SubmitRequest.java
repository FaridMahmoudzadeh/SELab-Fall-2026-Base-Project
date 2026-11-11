package ir.ac.sharif.selab.web.dto;

import jakarta.validation.constraints.Size;

public record SubmitRequest(
        @Size(max = 5000) String content,
        @Size(max = 2000) String url) {
}
