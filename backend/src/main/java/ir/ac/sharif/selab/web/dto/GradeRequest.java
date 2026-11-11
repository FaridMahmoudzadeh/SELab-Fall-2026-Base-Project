package ir.ac.sharif.selab.web.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record GradeRequest(
        @NotNull @Min(0) @Max(20) Integer grade,
        @Size(max = 2000) String feedback) {
}
