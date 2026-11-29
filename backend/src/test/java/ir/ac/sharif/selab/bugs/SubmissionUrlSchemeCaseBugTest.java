package ir.ac.sharif.selab.bugs;

import ir.ac.sharif.selab.domain.AppUser;
import ir.ac.sharif.selab.domain.Assignment;
import ir.ac.sharif.selab.domain.AssignmentStatus;
import ir.ac.sharif.selab.domain.Course;
import ir.ac.sharif.selab.domain.CourseStatus;
import ir.ac.sharif.selab.domain.Role;
import ir.ac.sharif.selab.regression.RegressionSupport;
import ir.ac.sharif.selab.web.dto.SubmissionDto;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Bug #2 — SubmissionService#submit rejects syntactically valid submission
 * URLs whose scheme is not written in lowercase ("HTTP://...", "Https://...").
 * The URL scheme is case-insensitive per RFC 3986 §3.1, and students may
 * paste links exactly as copied from a browser's address bar or another
 * document, where the scheme is capitalized.
 *
 * RED: fails today because SubmissionService checks
 * trimmedUrl.startsWith("http://") / "https://" with exact-case matching.
 */
class SubmissionUrlSchemeCaseBugTest extends RegressionSupport {

    @ParameterizedTest
    @ValueSource(strings = {
            "HTTPS://example.com/answer",
            "Https://example.com/answer",
            "HTTP://example.com/answer",
            "hTTp://example.com/answer"
    })
    void uppercaseOrMixedCaseSchemeIsAccepted(String url) {
        AppUser student = newUser(Role.STUDENT);
        Course course = newCourse(newUser(Role.INSTRUCTOR), CourseStatus.PUBLISHED);
        enroll(course, student);
        Assignment assignment = newAssignment(course, AssignmentStatus.PUBLISHED);

        SubmissionDto dto = submissionService.submit(assignment.getId(), student.getId(), null, url);

        assertThat(dto.url()).isEqualTo(url);
    }

    @Test
    void lowercaseSchemeStillWorks() {
        AppUser student = newUser(Role.STUDENT);
        Course course = newCourse(newUser(Role.INSTRUCTOR), CourseStatus.PUBLISHED);
        enroll(course, student);
        Assignment assignment = newAssignment(course, AssignmentStatus.PUBLISHED);

        SubmissionDto dto = submissionService.submit(
                assignment.getId(), student.getId(), null, "https://example.com/ok");

        assertThat(dto.url()).isEqualTo("https://example.com/ok");
    }
}
