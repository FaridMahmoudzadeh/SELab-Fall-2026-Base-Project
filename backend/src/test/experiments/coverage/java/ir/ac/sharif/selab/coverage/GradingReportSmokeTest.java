package ir.ac.sharif.selab.coverage;

import ir.ac.sharif.selab.domain.AppUser;
import ir.ac.sharif.selab.domain.Assignment;
import ir.ac.sharif.selab.domain.Course;
import ir.ac.sharif.selab.domain.Submission;
import ir.ac.sharif.selab.service.ReportService;
import ir.ac.sharif.selab.service.SubmissionService;
import ir.ac.sharif.selab.web.dto.AssignmentRateDto;
import ir.ac.sharif.selab.web.dto.CourseReportDto;
import ir.ac.sharif.selab.web.dto.GradeRequest;
import ir.ac.sharif.selab.web.dto.SubmissionDto;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
@Transactional
class GradingReportSmokeTest {

    @Autowired
    private GradeReportFixtures fixtures;

    @Autowired
    private SubmissionService submissionService;

    @Autowired
    private ReportService reportService;

    @Test
    void gradeIsStoredWithItsLetter() {
        AppUser instructor = fixtures.instructor();
        AppUser student = fixtures.student();
        Course course = fixtures.publishedCourse(instructor);
        fixtures.enroll(course, student);
        Assignment assignment = fixtures.publishedAssignment(course);
        Submission submission = fixtures.submission(assignment, student, "پاسخ", null);

        SubmissionDto graded = submissionService.grade(
                submission.getId(), instructor.getId(), new GradeRequest(18, "عالی"));

        assertThat(graded.grade()).isEqualTo(18);
        assertThat(graded.letter()).isEqualTo("الف");
    }

    @Test
    void feedbackIsVisibleToTheStudent() {
        AppUser instructor = fixtures.instructor();
        AppUser student = fixtures.student();
        Course course = fixtures.publishedCourse(instructor);
        fixtures.enroll(course, student);
        Assignment assignment = fixtures.publishedAssignment(course);
        Submission submission = fixtures.submission(assignment, student, "پاسخ", null);

        submissionService.grade(submission.getId(), instructor.getId(), new GradeRequest(15, "خوب"));

        assertThat(submissionService.mySubmissions(student.getId()))
                .extracting(SubmissionDto::feedback)
                .containsExactly("خوب");
    }

    @Test
    void reportShowsTheEnrollmentCount() {
        AppUser instructor = fixtures.instructor();
        Course course = fixtures.publishedCourse(instructor);
        fixtures.enroll(course, fixtures.student());
        fixtures.enroll(course, fixtures.student());
        fixtures.publishedAssignment(course);

        List<CourseReportDto> report = reportService.overview(instructor.getId());

        assertThat(report)
                .filteredOn(item -> item.courseId().equals(course.getId()))
                .extracting(CourseReportDto::enrollmentCount)
                .containsExactly(2L);
    }

    @Test
    void reportComputesTheSubmissionRate() {
        AppUser instructor = fixtures.instructor();
        AppUser first = fixtures.student();
        Course course = fixtures.publishedCourse(instructor);
        fixtures.enroll(course, first);
        fixtures.enroll(course, fixtures.student());
        Assignment assignment = fixtures.publishedAssignment(course);
        fixtures.submission(assignment, first, "پاسخ", null);

        CourseReportDto report = reportService.overview(instructor.getId()).stream()
                .filter(item -> item.courseId().equals(course.getId()))
                .findFirst()
                .orElseThrow();

        AssignmentRateDto rate = report.assignments().stream()
                .filter(item -> item.assignmentId().equals(assignment.getId()))
                .findFirst()
                .orElseThrow();

        assertThat(rate.submissionCount()).isEqualTo(1);
        assertThat(rate.ratePercent()).isEqualTo(50.0);
    }
}
