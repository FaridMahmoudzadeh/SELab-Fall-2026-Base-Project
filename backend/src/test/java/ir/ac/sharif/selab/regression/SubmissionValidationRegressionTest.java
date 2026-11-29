package ir.ac.sharif.selab.regression;

import ir.ac.sharif.selab.domain.AppUser;
import ir.ac.sharif.selab.domain.Assignment;
import ir.ac.sharif.selab.domain.AssignmentStatus;
import ir.ac.sharif.selab.domain.Course;
import ir.ac.sharif.selab.domain.CourseStatus;
import ir.ac.sharif.selab.domain.Role;
import ir.ac.sharif.selab.domain.Submission;
import ir.ac.sharif.selab.web.BadRequestException;
import ir.ac.sharif.selab.web.ConflictException;
import ir.ac.sharif.selab.web.ForbiddenException;
import ir.ac.sharif.selab.web.dto.GradeRequest;
import ir.ac.sharif.selab.web.dto.SubmissionDto;
import org.junit.jupiter.api.Test;

import java.time.Duration;
import java.time.Instant;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class SubmissionValidationRegressionTest extends RegressionSupport {

    @Test
    void textOnlyAnswerIsAccepted() {
        AppUser student = newUser(Role.STUDENT);
        Assignment assignment = publishedAssignmentWithEnrolledStudent(student);

        SubmissionDto dto = submissionService.submit(
                assignment.getId(), student.getId(), "  پاسخ متنی من  ", null);

        assertThat(dto.content()).isEqualTo("پاسخ متنی من");
        assertThat(dto.url()).isNull();
    }

    @Test
    void urlOnlyAnswerIsAccepted() {
        AppUser student = newUser(Role.STUDENT);
        Assignment assignment = publishedAssignmentWithEnrolledStudent(student);

        SubmissionDto dto = submissionService.submit(
                assignment.getId(), student.getId(), null, "https://example.com/answer");

        assertThat(dto.url()).isEqualTo("https://example.com/answer");
        assertThat(dto.content()).isNull();
    }

    @Test
    void answerWithBothFieldsIsRejected() {
        AppUser student = newUser(Role.STUDENT);
        Assignment assignment = publishedAssignmentWithEnrolledStudent(student);

        assertThatThrownBy(() -> submissionService.submit(
                assignment.getId(), student.getId(), "متن", "https://example.com"))
                .isInstanceOf(BadRequestException.class);
    }

    @Test
    void emptyAnswerIsRejected() {
        AppUser student = newUser(Role.STUDENT);
        Assignment assignment = publishedAssignmentWithEnrolledStudent(student);

        assertThatThrownBy(() -> submissionService.submit(
                assignment.getId(), student.getId(), "   ", null))
                .isInstanceOf(BadRequestException.class);
    }

    @Test
    void nonHttpUrlIsRejected() {
        AppUser student = newUser(Role.STUDENT);
        Assignment assignment = publishedAssignmentWithEnrolledStudent(student);

        assertThatThrownBy(() -> submissionService.submit(
                assignment.getId(), student.getId(), null, "ftp://example.com/file"))
                .isInstanceOf(BadRequestException.class);
    }

    @Test
    void pastDeadlineIsRejected() {
        AppUser student = newUser(Role.STUDENT);
        AppUser instructor = newUser(Role.INSTRUCTOR);
        Course course = newCourse(instructor, CourseStatus.PUBLISHED);
        enroll(course, student);
        Assignment assignment = newAssignment(
                course, AssignmentStatus.PUBLISHED, Instant.now().minus(Duration.ofDays(1)));

        assertThatThrownBy(() -> submissionService.submit(
                assignment.getId(), student.getId(), "پاسخ دیرهنگام", null))
                .isInstanceOf(BadRequestException.class);
    }

    @Test
    void nonEnrolledStudentIsRejected() {
        AppUser student = newUser(Role.STUDENT);
        AppUser instructor = newUser(Role.INSTRUCTOR);
        Course course = newCourse(instructor, CourseStatus.PUBLISHED);
        Assignment assignment = newAssignment(course, AssignmentStatus.PUBLISHED);

        assertThatThrownBy(() -> submissionService.submit(
                assignment.getId(), student.getId(), "پاسخ", null))
                .isInstanceOf(ForbiddenException.class);
    }

    @Test
    void resubmissionBeforeGradingUpdatesTheAnswer() {
        AppUser student = newUser(Role.STUDENT);
        Assignment assignment = publishedAssignmentWithEnrolledStudent(student);
        submissionService.submit(assignment.getId(), student.getId(), "نسخه اول", null);

        submissionService.submit(assignment.getId(), student.getId(), "نسخه دوم", null);

        Submission stored = submissions.findByAssignmentIdAndStudentId(
                assignment.getId(), student.getId()).orElseThrow();
        assertThat(stored.getContent()).isEqualTo("نسخه دوم");
        assertThat(submissions.findByAssignmentIdOrderBySubmittedAtAsc(assignment.getId())).hasSize(1);
    }

    @Test
    void gradedAnswerCannotBeResubmitted() {
        AppUser student = newUser(Role.STUDENT);
        Assignment assignment = publishedAssignmentWithEnrolledStudent(student);
        SubmissionDto created = submissionService.submit(
                assignment.getId(), student.getId(), "پاسخ اول", null);
        submissionService.grade(created.id(),
                assignment.getCourse().getInstructor().getId(),
                new GradeRequest(17, "خوب"));

        assertThatThrownBy(() -> submissionService.submit(
                assignment.getId(), student.getId(), "پاسخ جدید", null))
                .isInstanceOf(ConflictException.class);
    }

    private Assignment publishedAssignmentWithEnrolledStudent(AppUser student) {
        Course course = newCourse(newUser(Role.INSTRUCTOR), CourseStatus.PUBLISHED);
        enroll(course, student);
        return newAssignment(course, AssignmentStatus.PUBLISHED);
    }
}
