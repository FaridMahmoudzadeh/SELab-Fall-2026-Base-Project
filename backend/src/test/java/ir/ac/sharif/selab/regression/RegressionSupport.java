package ir.ac.sharif.selab.regression;

import ir.ac.sharif.selab.domain.AppUser;
import ir.ac.sharif.selab.domain.Assignment;
import ir.ac.sharif.selab.domain.AssignmentStatus;
import ir.ac.sharif.selab.domain.Course;
import ir.ac.sharif.selab.domain.CourseStatus;
import ir.ac.sharif.selab.domain.Enrollment;
import ir.ac.sharif.selab.domain.Role;
import ir.ac.sharif.selab.domain.Submission;
import ir.ac.sharif.selab.repository.AppUserRepository;
import ir.ac.sharif.selab.repository.AssignmentRepository;
import ir.ac.sharif.selab.repository.CourseRepository;
import ir.ac.sharif.selab.repository.EnrollmentRepository;
import ir.ac.sharif.selab.repository.SubmissionRepository;
import ir.ac.sharif.selab.service.AnnouncementService;
import ir.ac.sharif.selab.service.AssignmentService;
import ir.ac.sharif.selab.service.CourseService;
import ir.ac.sharif.selab.service.EnrollmentService;
import ir.ac.sharif.selab.service.GradeScale;
import ir.ac.sharif.selab.service.ReportService;
import ir.ac.sharif.selab.service.SubmissionService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;
import java.time.Instant;
import java.util.concurrent.atomic.AtomicInteger;

@SpringBootTest
@Transactional
abstract class RegressionSupport {

    private static final AtomicInteger SEQUENCE = new AtomicInteger();

    @Autowired
    protected AppUserRepository users;

    @Autowired
    protected CourseRepository courses;

    @Autowired
    protected EnrollmentRepository enrollments;

    @Autowired
    protected AssignmentRepository assignments;

    @Autowired
    protected SubmissionRepository submissions;

    @Autowired
    protected CourseService courseService;

    @Autowired
    protected EnrollmentService enrollmentService;

    @Autowired
    protected AssignmentService assignmentService;

    @Autowired
    protected SubmissionService submissionService;

    @Autowired
    protected AnnouncementService announcementService;

    @Autowired
    protected ReportService reportService;

    @Autowired
    protected GradeScale gradeScale;

    protected AppUser newUser(Role role) {
        String prefix = role == Role.INSTRUCTOR ? "استاد آزمایشی " : "دانشجوی آزمایشی ";
        return users.save(new AppUser(prefix + SEQUENCE.incrementAndGet(), role));
    }

    protected Course newCourse(AppUser instructor, CourseStatus status) {
        Course course = new Course(
                "T" + SEQUENCE.incrementAndGet(),
                "درس آزمایشی " + SEQUENCE.get(),
                instructor);
        if (status == CourseStatus.PUBLISHED) {
            course.publish();
        }
        return courses.save(course);
    }

    protected void enroll(Course course, AppUser student) {
        enrollments.save(new Enrollment(course, student, Instant.now()));
    }

    protected Assignment newAssignment(Course course, AssignmentStatus status) {
        return newAssignment(course, status, Instant.now().plus(Duration.ofDays(3)));
    }

    protected Assignment newAssignment(Course course, AssignmentStatus status, Instant dueAt) {
        Assignment assignment = new Assignment(
                course,
                "تکلیف آزمایشی " + SEQUENCE.incrementAndGet(),
                "توضیح تکلیف آزمایشی",
                dueAt);
        if (status == AssignmentStatus.PUBLISHED) {
            assignment.publish();
        }
        return assignments.save(assignment);
    }

    protected Submission newSubmission(Assignment assignment, AppUser student, String content, String url) {
        return submissions.save(new Submission(assignment, student, content, url));
    }
}
