package ir.ac.sharif.selab.web.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record CreateCourseRequest(
        @NotBlank @Size(max = 20) String code,
        @NotBlank @Size(max = 200) String title) {
}
