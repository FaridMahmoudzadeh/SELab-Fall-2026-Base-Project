package ir.ac.sharif.selab.tdd;

import ir.ac.sharif.selab.domain.AppUser;
import ir.ac.sharif.selab.domain.Course;
import ir.ac.sharif.selab.domain.CourseStatus;
import ir.ac.sharif.selab.domain.Role;
import ir.ac.sharif.selab.repository.EnrollmentRepository;
import ir.ac.sharif.selab.service.EnrollmentService;
import ir.ac.sharif.selab.web.ConflictException;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@SpringBootTest
@Transactional
class EnrollmentRulesSmokeTest {

    @Autowired
    private EnrollmentFixtures fixtures;

    @Autowired
    private EnrollmentService enrollmentService;

    @Autowired
    private EnrollmentRepository enrollments;

    @Test
    void enrollmentIsRecordedAndDuplicateIsRejected() {
        AppUser instructor = fixtures.instructor();
        AppUser student = fixtures.student();
        Course course = fixtures.course(instructor, CourseStatus.PUBLISHED);

        enrollmentService.enroll(course.getId(), student.getId());

        assertThat(enrollments.existsByCourseIdAndStudentId(course.getId(), student.getId())).isTrue();
        assertThatThrownBy(() -> enrollmentService.enroll(course.getId(), student.getId()))
                .isInstanceOf(ConflictException.class);
    }
}
