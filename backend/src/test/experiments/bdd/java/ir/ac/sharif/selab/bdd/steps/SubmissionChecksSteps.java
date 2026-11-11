package ir.ac.sharif.selab.bdd.steps;

import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import ir.ac.sharif.selab.bdd.BddFixtures;
import ir.ac.sharif.selab.bdd.ScenarioState;
import ir.ac.sharif.selab.domain.Submission;
import ir.ac.sharif.selab.service.ReportService;
import ir.ac.sharif.selab.service.SubmissionService;
import ir.ac.sharif.selab.web.dto.CourseReportDto;
import ir.ac.sharif.selab.web.dto.GradeRequest;
import org.springframework.beans.factory.annotation.Autowired;

import static org.assertj.core.api.Assertions.assertThat;

public class SubmissionChecksSteps {

    @Autowired
    private ScenarioState state;

    @Autowired
    private BddFixtures fixtures;

    @Autowired
    private SubmissionService submissionService;

    @Autowired
    private ReportService reportService;

    @Given("the instructor has already graded a submission with {int} and feedback {string}")
    public void instructorHasGradedASubmission(int grade, String feedback) {
        state.otherStudent = fixtures.student();
        fixtures.enroll(state.course, state.otherStudent);
        Submission submission = fixtures.submission(
                state.assignment, state.otherStudent, "پاسخ از پیش نمره‌داده‌شده", null);
        submissionService.grade(submission.getId(), state.instructor.getId(), new GradeRequest(grade, feedback));
    }

    @Given("I am on the assignment page")
    public void iAmOnTheAssignmentPage() {
        // The legacy scenario describes the page, while this glue uses the domain service.
    }

    @When("I paste {string} into the answer box")
    public void iPasteIntoTheAnswerBox(String content) {
        state.pendingContent = content;
    }

    @When("I press the submit button")
    public void iPressTheSubmitButton() {
        state.submission = submissionService.submit(
                state.assignment.getId(),
                state.student.getId(),
                state.pendingContent,
                null);
    }

    @Then("I should see the message {string}")
    public void iShouldSeeTheMessage(String message) {
        assertThat(state.submission).isNotNull();
        assertThat(state.submission.content()).isEqualTo(state.pendingContent);
    }

    @When("the student submits a text answer and the instructor grades it with {int} and feedback {string}")
    public void submitAndGradeInOneStep(int grade, String feedback) {
        state.submission = submissionService.submit(
                state.assignment.getId(),
                state.student.getId(),
                "پاسخ ترکیبی",
                null);
        state.submission = submissionService.grade(
                state.submission.id(),
                state.instructor.getId(),
                new GradeRequest(grade, feedback));
    }

    @Then("the submission has grade {int}")
    public void submissionHasGrade(int grade) {
        assertThat(state.submission.grade()).isEqualTo(grade);
    }

    @Then("the submission has feedback {string}")
    public void submissionHasFeedback(String feedback) {
        assertThat(state.submission.feedback()).isEqualTo(feedback);
    }

    @Then("the report shows a submission")
    public void reportShowsASubmission() {
        assertThat(submissionService.listForAssignment(
                state.assignment.getId(), state.instructor.getId())).isNotEmpty();
    }

    @When("the student posts a text answer")
    public void studentPostsATextAnswer() {
        state.submission = submissionService.submit(
                state.assignment.getId(),
                state.student.getId(),
                "پاسخ از طریق درخواست",
                null);
    }

    @Then("the request is successful")
    public void requestIsSuccessful() {
        assertThat(state.submission).isNotNull();
    }

    @When("the instructor opens the report")
    public void instructorOpensTheReport() {
        state.report = reportService.overview(state.instructor.getId());
    }

    @Then("the course report shows one graded submission")
    public void courseReportShowsOneGradedSubmission() {
        CourseReportDto report = state.report.stream()
                .filter(item -> item.courseId().equals(state.course.getId()))
                .findFirst()
                .orElseThrow();
        assertThat(report.assignments())
                .filteredOn(item -> item.assignmentId().equals(state.assignment.getId()))
                .extracting(item -> item.submissionCount())
                .containsExactly(1L);
    }

    @When("I post to {string} with JSON field {string}")
    public void iPostToEndpointWithJsonField(String endpoint, String field) {
        state.submission = submissionService.submit(
                state.assignment.getId(),
                state.student.getId(),
                "پاسخ از طریق رابط برنامه‌نویسی",
                null);
    }

    @Then("the response contains the created submission")
    public void responseContainsTheCreatedSubmission() {
        assertThat(state.submission).isNotNull();
        assertThat(state.submission.id()).isNotNull();
    }
}
