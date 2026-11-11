package ir.ac.sharif.selab;

import ir.ac.sharif.selab.domain.CourseStatus;
import ir.ac.sharif.selab.domain.Role;
import ir.ac.sharif.selab.repository.AnnouncementRepository;
import ir.ac.sharif.selab.repository.AppUserRepository;
import ir.ac.sharif.selab.repository.AssignmentRepository;
import ir.ac.sharif.selab.repository.CourseRepository;
import ir.ac.sharif.selab.repository.EnrollmentRepository;
import ir.ac.sharif.selab.repository.SubmissionRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
class DemoDataSmokeTest {

    @Autowired
    private AppUserRepository users;

    @Autowired
    private CourseRepository courses;

    @Autowired
    private EnrollmentRepository enrollments;

    @Autowired
    private AssignmentRepository assignments;

    @Autowired
    private SubmissionRepository submissions;

    @Autowired
    private AnnouncementRepository announcements;

    @Test
    void demoDataIsSeededOnce() {
        assertThat(users.count()).isEqualTo(6);
        assertThat(users.findAll().stream().filter(user -> user.getRole() == Role.INSTRUCTOR).count())
                .isEqualTo(2);
        assertThat(courses.count()).isEqualTo(5);
        assertThat(courses.findByStatusOrderByCodeAsc(CourseStatus.PUBLISHED)).hasSize(3);
        assertThat(enrollments.count()).isEqualTo(7);
        assertThat(assignments.count()).isEqualTo(8);
        assertThat(submissions.count()).isEqualTo(6);
        assertThat(announcements.count()).isEqualTo(2);
    }
}
