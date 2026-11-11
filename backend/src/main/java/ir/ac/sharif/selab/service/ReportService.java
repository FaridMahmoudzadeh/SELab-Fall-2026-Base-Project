package ir.ac.sharif.selab.service;

import ir.ac.sharif.selab.domain.AppUser;
import ir.ac.sharif.selab.domain.Assignment;
import ir.ac.sharif.selab.domain.Course;
import ir.ac.sharif.selab.domain.CourseStatus;
import ir.ac.sharif.selab.domain.Role;
import ir.ac.sharif.selab.repository.AssignmentRepository;
import ir.ac.sharif.selab.repository.CourseRepository;
import ir.ac.sharif.selab.repository.EnrollmentRepository;
import ir.ac.sharif.selab.repository.SubmissionRepository;
import ir.ac.sharif.selab.web.dto.AssignmentRateDto;
import ir.ac.sharif.selab.web.dto.CourseReportDto;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

@Service
public class ReportService {

    private final CourseRepository courses;
    private final AssignmentRepository assignments;
    private final EnrollmentRepository enrollments;
    private final SubmissionRepository submissions;
    private final DemoUserResolver demoUsers;

    public ReportService(CourseRepository courses,
                         AssignmentRepository assignments,
                         EnrollmentRepository enrollments,
                         SubmissionRepository submissions,
                         DemoUserResolver demoUsers) {
        this.courses = courses;
        this.assignments = assignments;
        this.enrollments = enrollments;
        this.submissions = submissions;
        this.demoUsers = demoUsers;
    }

    @Transactional(readOnly = true)
    public List<CourseReportDto> overview(Long userId) {
        AppUser user = demoUsers.require(userId);
        List<Course> visible = user.getRole() == Role.INSTRUCTOR
                ? courses.findByInstructorIdOrderByCodeAsc(user.getId())
                : courses.findByStatusOrderByCodeAsc(CourseStatus.PUBLISHED);
        List<CourseReportDto> report = new ArrayList<>();
        for (Course course : visible) {
            long enrollmentCount = enrollments.countByCourseId(course.getId());
            List<AssignmentRateDto> assignmentRates = new ArrayList<>();
            for (Assignment assignment : assignments.findByCourseIdOrderByDueAtAsc(course.getId())) {
                long submissionCount = submissions.countByAssignmentId(assignment.getId());
                double rate = enrollmentCount == 0
                        ? 0.0
                        : Math.round(submissionCount * 10000.0 / enrollmentCount) / 100.0;
                assignmentRates.add(new AssignmentRateDto(
                        assignment.getId(),
                        assignment.getTitle(),
                        submissionCount,
                        rate));
            }
            report.add(new CourseReportDto(
                    course.getId(),
                    course.getCode(),
                    course.getTitle(),
                    enrollmentCount,
                    assignmentRates));
        }
        return report;
    }
}
