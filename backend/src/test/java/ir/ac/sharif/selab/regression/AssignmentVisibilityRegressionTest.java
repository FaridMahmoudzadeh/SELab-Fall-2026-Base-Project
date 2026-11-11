package ir.ac.sharif.selab.regression;

import ir.ac.sharif.selab.domain.AppUser;
import ir.ac.sharif.selab.domain.Assignment;
import ir.ac.sharif.selab.domain.AssignmentStatus;
import ir.ac.sharif.selab.domain.Course;
import ir.ac.sharif.selab.domain.CourseStatus;
import ir.ac.sharif.selab.domain.Role;
import ir.ac.sharif.selab.web.BadRequestException;
import ir.ac.sharif.selab.web.ConflictException;
import ir.ac.sharif.selab.web.ForbiddenException;
import ir.ac.sharif.selab.web.dto.AssignmentDto;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class AssignmentVisibilityRegressionTest extends RegressionSupport {

    @Test
    void publishedAssignmentIsVisibleToEnrolledStudent() {
        AppUser student = newUser(Role.STUDENT);
        Course course = newCourse(newUser(Role.INSTRUCTOR), CourseStatus.PUBLISHED);
        enroll(course, student);
        Assignment published = newAssignment(course, AssignmentStatus.PUBLISHED);

        List<AssignmentDto> visible = assignmentService.listForCourse(course.getId(), student.getId());

        assertThat(visible).extracting(AssignmentDto::id).containsExactly(published.getId());
    }

    @Test
    void draftAssignmentIsHiddenFromStudents() {
        AppUser student = newUser(Role.STUDENT);
        Course course = newCourse(newUser(Role.INSTRUCTOR), CourseStatus.PUBLISHED);
        enroll(course, student);
        newAssignment(course, AssignmentStatus.DRAFT);

        assertThat(assignmentService.listForCourse(course.getId(), student.getId())).isEmpty();
    }

    @Test
    void publishedAssignmentOfDraftCourseIsHidden() {
        AppUser student = newUser(Role.STUDENT);
        Course course = newCourse(newUser(Role.INSTRUCTOR), CourseStatus.DRAFT);
        enroll(course, student);
        newAssignment(course, AssignmentStatus.PUBLISHED);

        assertThat(assignmentService.listForCourse(course.getId(), student.getId())).isEmpty();
    }

    @Test
    void nonEnrolledStudentSeesNoAssignments() {
        AppUser student = newUser(Role.STUDENT);
        Course course = newCourse(newUser(Role.INSTRUCTOR), CourseStatus.PUBLISHED);
        newAssignment(course, AssignmentStatus.PUBLISHED);

        assertThat(assignmentService.listForCourse(course.getId(), student.getId())).isEmpty();
        assertThatThrownBy(() -> assignmentService.get(
                assignments.findByCourseIdOrderByDueAtAsc(course.getId()).get(0).getId(),
                student.getId()))
                .isInstanceOf(ForbiddenException.class);
    }

    @Test
    void instructorSeesOwnDraftAssignment() {
        AppUser instructor = newUser(Role.INSTRUCTOR);
        Course course = newCourse(instructor, CourseStatus.PUBLISHED);
        Assignment draft = newAssignment(course, AssignmentStatus.DRAFT);

        assertThat(assignmentService.listForCourse(course.getId(), instructor.getId()))
                .extracting(AssignmentDto::id)
                .containsExactly(draft.getId());
    }

    @Test
    void otherInstructorCannotListAssignments() {
        AppUser owner = newUser(Role.INSTRUCTOR);
        AppUser other = newUser(Role.INSTRUCTOR);
        Course course = newCourse(owner, CourseStatus.PUBLISHED);

        assertThatThrownBy(() -> assignmentService.listForCourse(course.getId(), other.getId()))
                .isInstanceOf(ForbiddenException.class);
    }

    @Test
    void assignmentCannotBePublishedBeforeItsCourse() {
        AppUser instructor = newUser(Role.INSTRUCTOR);
        Course course = newCourse(instructor, CourseStatus.DRAFT);
        Assignment assignment = newAssignment(course, AssignmentStatus.DRAFT);

        assertThatThrownBy(() -> assignmentService.publish(assignment.getId(), instructor.getId()))
                .isInstanceOf(BadRequestException.class);
    }

    @Test
    void publishingAnAssignmentTwiceIsRejected() {
        AppUser instructor = newUser(Role.INSTRUCTOR);
        Course course = newCourse(instructor, CourseStatus.PUBLISHED);
        Assignment assignment = newAssignment(course, AssignmentStatus.DRAFT);

        assignmentService.publish(assignment.getId(), instructor.getId());

        assertThatThrownBy(() -> assignmentService.publish(assignment.getId(), instructor.getId()))
                .isInstanceOf(ConflictException.class);
    }
}
