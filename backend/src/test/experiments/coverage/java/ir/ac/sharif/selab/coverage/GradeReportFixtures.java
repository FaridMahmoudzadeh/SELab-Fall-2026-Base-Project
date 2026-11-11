package ir.ac.sharif.selab.coverage;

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
import org.springframework.stereotype.Component;

import java.time.Duration;
import java.time.Instant;
import java.util.concurrent.atomic.AtomicInteger;

@Component
public class GradeReportFixtures {

    private static final AtomicInteger SEQUENCE = new AtomicInteger();

    private final AppUserRepository users;
    private final CourseRepository courses;
    private final EnrollmentRepository enrollments;
    private final AssignmentRepository assignments;
    private final SubmissionRepository submissions;

    public GradeReportFixtures(AppUserRepository users,
                               CourseRepository courses,
                               EnrollmentRepository enrollments,
                               AssignmentRepository assignments,
                               SubmissionRepository submissions) {
        this.users = users;
        this.courses = courses;
        this.enrollments = enrollments;
        this.assignments = assignments;
        this.submissions = submissions;
    }

    public AppUser student() {
        return users.save(new AppUser("دانشجوی پوشش " + SEQUENCE.incrementAndGet(), Role.STUDENT));
    }

    public AppUser instructor() {
        return users.save(new AppUser("استاد پوشش " + SEQUENCE.incrementAndGet(), Role.INSTRUCTOR));
    }

    public Course publishedCourse(AppUser instructor) {
        Course course = new Course(
                "COV" + SEQUENCE.incrementAndGet(),
                "درس پوشش " + SEQUENCE.get(),
                instructor);
        course.publish();
        return courses.save(course);
    }

    public void enroll(Course course, AppUser student) {
        enrollments.save(new Enrollment(course, student, Instant.now()));
    }

    public Assignment publishedAssignment(Course course) {
        Assignment assignment = new Assignment(
                course,
                "تکلیف پوشش " + SEQUENCE.incrementAndGet(),
                "توضیح تکلیف پوشش",
                Instant.now().plus(Duration.ofDays(4)));
        assignment.publish();
        return assignments.save(assignment);
    }

    public Submission submission(Assignment assignment, AppUser student, String content, String url) {
        return submissions.save(new Submission(assignment, student, content, url));
    }
}
