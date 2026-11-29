package ir.ac.sharif.selab.feature;

import ir.ac.sharif.selab.domain.AppUser;
import ir.ac.sharif.selab.domain.Assignment;
import ir.ac.sharif.selab.domain.AssignmentStatus;
import ir.ac.sharif.selab.domain.Course;
import ir.ac.sharif.selab.domain.CourseStatus;
import ir.ac.sharif.selab.domain.Role;
import ir.ac.sharif.selab.domain.Submission;
import ir.ac.sharif.selab.regression.RegressionSupport;
import ir.ac.sharif.selab.web.BadRequestException;
import ir.ac.sharif.selab.web.ConflictException;
import ir.ac.sharif.selab.web.dto.GradeRequest;
import ir.ac.sharif.selab.web.dto.SubmissionDto;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/**
 * Second business feature (Option B): submission constraints & validation.
 *
 * New rules added on top of the existing submit() behaviour:
 *  1. Minimum text length: a non-empty text answer must be at least
 *     SubmissionService.MIN_CONTENT_LENGTH characters after trimming.
 *  2. URL pattern/domain validation: beyond the http(s) scheme check, the
 *     URL's host must look like a real domain (at least one dot, a
 *     letters-only TLD) — bare IP addresses and host-only URLs
 *     (e.g. "https://localhost/x") are rejected.
 *  3. Resubmission cap: an ungraded answer may be edited at most
 *     SubmissionService.MAX_REVISIONS times; further edits are rejected
 *     with a ConflictException, same family of error as the existing
 *     "graded answers can't be edited" rule.
 *
 * All three keep the existing atomic, single-transaction submit() method
 * and reuse its existing exception types/messages pattern.
 */
class SubmissionConstraintsTest extends RegressionSupport {

    // ---- boundary: minimum content length ----

    @Test
    void contentShorterThanMinimumIsRejected() {
        AppUser student = newUser(Role.STUDENT);
        Assignment assignment = publishedAssignmentWithEnrolledStudent(student);

        assertThatThrownBy(() -> submissionService.submit(
                assignment.getId(), student.getId(), "خوب", null)) // 3 chars, trimmed
                .isInstanceOf(BadRequestException.class);
    }

    @Test
    void contentExactlyAtMinimumLengthIsAccepted() {
        AppUser student = newUser(Role.STUDENT);
        Assignment assignment = publishedAssignmentWithEnrolledStudent(student);

        SubmissionDto dto = submissionService.submit(
                assignment.getId(), student.getId(), "ابجده", null); // exactly 5 chars

        assertThat(dto.content()).isEqualTo("ابجده");
    }

    @Test
    void contentAtTheUpperBoundaryOf5000CharsIsStillAccepted() {
        AppUser student = newUser(Role.STUDENT);
        Assignment assignment = publishedAssignmentWithEnrolledStudent(student);
        String exactly5000 = "a".repeat(5000);

        SubmissionDto dto = submissionService.submit(
                assignment.getId(), student.getId(), exactly5000, null);

        assertThat(dto.content()).hasSize(5000);
    }

    // ---- invalid input: URL pattern / domain validation ----

    @Test
    void urlWithoutADottedDomainIsRejected() {
        AppUser student = newUser(Role.STUDENT);
        Assignment assignment = publishedAssignmentWithEnrolledStudent(student);

        assertThatThrownBy(() -> submissionService.submit(
                assignment.getId(), student.getId(), null, "https://localhost/answer"))
                .isInstanceOf(BadRequestException.class);
    }

    @Test
    void urlWithABareIpAddressIsRejected() {
        AppUser student = newUser(Role.STUDENT);
        Assignment assignment = publishedAssignmentWithEnrolledStudent(student);

        assertThatThrownBy(() -> submissionService.submit(
                assignment.getId(), student.getId(), null, "http://192.168.0.10/answer"))
                .isInstanceOf(BadRequestException.class);
    }

    @Test
    void urlWithAProperDomainIsAccepted() {
        AppUser student = newUser(Role.STUDENT);
        Assignment assignment = publishedAssignmentWithEnrolledStudent(student);

        SubmissionDto dto = submissionService.submit(
                assignment.getId(), student.getId(), null, "https://github.com/some/repo");

        assertThat(dto.url()).isEqualTo("https://github.com/some/repo");
    }

    // ---- boundary + invalid input: resubmission cap ----

    @Test
    void resubmittingUpToTheCapSucceeds() {
        AppUser student = newUser(Role.STUDENT);
        Assignment assignment = publishedAssignmentWithEnrolledStudent(student);
        submissionService.submit(assignment.getId(), student.getId(), "نسخه شماره یک", null);
        submissionService.submit(assignment.getId(), student.getId(), "نسخه شماره دو", null);
        submissionService.submit(assignment.getId(), student.getId(), "نسخه شماره سه", null);

        SubmissionDto dto = submissionService.submit(
                assignment.getId(), student.getId(), "نسخه شماره چهار", null);

        assertThat(dto.content()).isEqualTo("نسخه شماره چهار");
        Submission stored = submissions.findByAssignmentIdAndStudentId(
                assignment.getId(), student.getId()).orElseThrow();
        assertThat(stored.getRevisionCount()).isEqualTo(3);
    }

    @Test
    void resubmittingBeyondTheCapIsRejected() {
        AppUser student = newUser(Role.STUDENT);
        Assignment assignment = publishedAssignmentWithEnrolledStudent(student);
        submissionService.submit(assignment.getId(), student.getId(), "نسخه شماره یک", null);
        submissionService.submit(assignment.getId(), student.getId(), "نسخه شماره دو", null);
        submissionService.submit(assignment.getId(), student.getId(), "نسخه شماره سه", null);
        submissionService.submit(assignment.getId(), student.getId(), "نسخه شماره چهار", null);

        assertThatThrownBy(() -> submissionService.submit(
                assignment.getId(), student.getId(), "نسخه شماره پنج", null))
                .isInstanceOf(ConflictException.class);
    }

    // ---- interaction with the existing "graded answers are locked" feature ----

    @Test
    void gradingLocksTheAnswerBeforeTheRevisionCapWouldEvenMatter() {
        AppUser student = newUser(Role.STUDENT);
        Assignment assignment = publishedAssignmentWithEnrolledStudent(student);
        SubmissionDto created = submissionService.submit(
                assignment.getId(), student.getId(), "نسخه شماره یک", null);
        // Only one revision used out of the cap of 3 — well within the limit.
        submissionService.grade(created.id(),
                assignment.getCourse().getInstructor().getId(),
                new GradeRequest(18, "عالی"));

        assertThatThrownBy(() -> submissionService.submit(
                assignment.getId(), student.getId(), "تلاش برای ویرایش بعد از نمره", null))
                .isInstanceOf(ConflictException.class);
    }

    private Assignment publishedAssignmentWithEnrolledStudent(AppUser student) {
        Course course = newCourse(newUser(Role.INSTRUCTOR), CourseStatus.PUBLISHED);
        enroll(course, student);
        return newAssignment(course, AssignmentStatus.PUBLISHED);
    }
}
