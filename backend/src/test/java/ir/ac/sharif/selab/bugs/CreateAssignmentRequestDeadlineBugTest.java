package ir.ac.sharif.selab.bugs;

import ir.ac.sharif.selab.web.dto.CreateAssignmentRequest;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.ValidatorFactory;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Bug #1 — "تکلیف بدون مهلت" (an assignment with no due date) is an explicitly
 * required scenario (see AssignmentService.submit / SubmissionService.submit,
 * which both treat assignment.getDueAt() == null as a valid, deadline-free
 * assignment). However CreateAssignmentRequest.dueAt is annotated @NotNull,
 * so the public API has no way to ever create such an assignment: every
 * POST /api/courses/{id}/assignments is rejected with HTTP 400 when dueAt
 * is omitted, even though the domain and service layers fully support it.
 *
 * RED: this test fails against the original DTO (a violation is reported for
 * "dueAt" when it should be allowed to be null).
 */
class CreateAssignmentRequestDeadlineBugTest {

    private final Validator validator;

    CreateAssignmentRequestDeadlineBugTest() {
        try (ValidatorFactory factory = Validation.buildDefaultValidatorFactory()) {
            this.validator = factory.getValidator();
        }
    }

    @Test
    void deadlineFreeAssignmentRequestIsAccepted() {
        CreateAssignmentRequest request = new CreateAssignmentRequest(
                "تکلیف بدون مهلت", "توضیح تکلیف", null);

        Set<ConstraintViolation<CreateAssignmentRequest>> violations = validator.validate(request);

        assertThat(violations).isEmpty();
    }

    @Test
    void assignmentWithADeadlineIsStillAccepted() {
        CreateAssignmentRequest request = new CreateAssignmentRequest(
                "تکلیف با مهلت", "توضیح تکلیف", Instant.now());

        assertThat(validator.validate(request)).isEmpty();
    }

    @Test
    void blankTitleIsStillRejected() {
        CreateAssignmentRequest request = new CreateAssignmentRequest("   ", null, null);

        assertThat(validator.validate(request)).isNotEmpty();
    }
}
