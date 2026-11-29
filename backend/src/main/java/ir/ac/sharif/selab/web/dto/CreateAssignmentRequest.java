package ir.ac.sharif.selab.web.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import java.time.Instant;

/**
 * dueAt is intentionally NOT @NotNull: "تکلیف بدون مهلت" (a deadline-free
 * assignment) is a documented, supported scenario — see
 * AssignmentService / SubmissionService, which both treat a null due date
 * as "no deadline" rather than as invalid input. See bugs.CreateAssignmentRequestDeadlineBugTest.
 */
public record CreateAssignmentRequest(
        @NotBlank @Size(max = 200) String title,
        @Size(max = 2000) String description,
        Instant dueAt) {
}
