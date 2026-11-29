package ir.ac.sharif.selab.bugs;

import ir.ac.sharif.selab.web.dto.SubmitRequest;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.ValidatorFactory;
import org.junit.jupiter.api.Test;

import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Bug #3 — content-length limit is enforced inconsistently between layers.
 *
 * SubmissionService's business rule (see submit()) is: the answer text is
 * valid as long as content.trim().length() <= 5000 — i.e. surrounding
 * whitespace does not count against the limit.
 *
 * SubmitRequest instead applies @Size(max = 5000) to the RAW, untrimmed
 * string. A perfectly valid answer (5000 meaningful characters) that a
 * student pastes with a few leading/trailing spaces or a trailing newline
 * is therefore rejected by bean validation at the HTTP boundary before it
 * ever reaches SubmissionService's (more permissive, intended) rule.
 *
 * RED: this test fails today because the raw string (5000 chars + padding)
 * is reported as a violation, even though it is business-valid.
 */
class SubmitRequestLengthMismatchBugTest {

    private final Validator validator;

    SubmitRequestLengthMismatchBugTest() {
        try (ValidatorFactory factory = Validation.buildDefaultValidatorFactory()) {
            this.validator = factory.getValidator();
        }
    }

    @Test
    void contentThatIsValidAfterTrimmingIsNotRejectedByTheApiLayer() {
        String meaningfulContent = "a".repeat(5000);
        String paddedContent = "  " + meaningfulContent + "  "; // trims back down to 5000

        SubmitRequest request = new SubmitRequest(paddedContent, null);

        Set<ConstraintViolation<SubmitRequest>> violations = validator.validate(request);

        assertThat(violations).isEmpty();
    }

    @Test
    void contentOverTheLimitAfterTrimmingIsStillRejected() {
        String tooLong = "a".repeat(5001);

        SubmitRequest request = new SubmitRequest(tooLong, null);

        assertThat(validator.validate(request)).isNotEmpty();
    }
}
