package ir.ac.sharif.selab.regression;

import ir.ac.sharif.selab.domain.AppUser;
import ir.ac.sharif.selab.domain.Course;
import ir.ac.sharif.selab.domain.CourseStatus;
import ir.ac.sharif.selab.domain.Role;
import ir.ac.sharif.selab.web.BadRequestException;
import ir.ac.sharif.selab.web.ConflictException;
import ir.ac.sharif.selab.web.ForbiddenException;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class EnrollmentRegressionTest extends RegressionSupport {

    @Test
    void studentCanEnrollInPublishedCourse() {
        AppUser student = newUser(Role.STUDENT);
        Course course = newCourse(newUser(Role.INSTRUCTOR), CourseStatus.PUBLISHED);

        enrollmentService.enroll(course.getId(), student.getId());

        assertThat(enrollments.existsByCourseIdAndStudentId(course.getId(), student.getId())).isTrue();
    }

    @Test
    void duplicateEnrollmentIsRejected() {
        AppUser student = newUser(Role.STUDENT);
        Course course = newCourse(newUser(Role.INSTRUCTOR), CourseStatus.PUBLISHED);
        enrollmentService.enroll(course.getId(), student.getId());

        assertThatThrownBy(() -> enrollmentService.enroll(course.getId(), student.getId()))
                .isInstanceOf(ConflictException.class);
    }

    @Test
    void draftCourseRejectsEnrollment() {
        AppUser student = newUser(Role.STUDENT);
        Course course = newCourse(newUser(Role.INSTRUCTOR), CourseStatus.DRAFT);

        assertThatThrownBy(() -> enrollmentService.enroll(course.getId(), student.getId()))
                .isInstanceOf(BadRequestException.class);
    }

    @Test
    void instructorCannotEnrollAsStudent() {
        AppUser instructor = newUser(Role.INSTRUCTOR);
        Course course = newCourse(newUser(Role.INSTRUCTOR), CourseStatus.PUBLISHED);

        assertThatThrownBy(() -> enrollmentService.enroll(course.getId(), instructor.getId()))
                .isInstanceOf(ForbiddenException.class);
    }
}
