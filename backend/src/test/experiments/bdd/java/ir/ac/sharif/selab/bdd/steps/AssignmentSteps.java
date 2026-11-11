package ir.ac.sharif.selab.bdd.steps;

import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import ir.ac.sharif.selab.bdd.BddFixtures;
import ir.ac.sharif.selab.bdd.ScenarioState;
import ir.ac.sharif.selab.domain.Submission;
import ir.ac.sharif.selab.repository.SubmissionRepository;
import ir.ac.sharif.selab.service.SubmissionService;
import ir.ac.sharif.selab.web.dto.GradeRequest;
import ir.ac.sharif.selab.web.dto.SubmissionDto;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

public class AssignmentSteps {

    @Autowired
    private ScenarioState state;

    @Autowired
    private BddFixtures fixtures;

    @Autowired
    private SubmissionService submissionService;

    @Autowired
    private SubmissionRepository submissionRepository;

    @Given("a published course with an enrolled student and a published assignment")
    public void publishedCourseWithEnrolledStudent() {
        state.instructor = fixtures.instructor();
        state.student = fixtures.student();
        state.course = fixtures.publishedCourse(state.instructor);
        fixtures.enroll(state.course, state.student);
        state.assignment = fixtures.publishedAssignment(state.course);
    }

    @Given("the student has submitted a text answer")
    public void studentHasSubmittedATextAnswer() {
        submitTextAnswer();
    }

    @When("the student submits a text answer")
    public void studentSubmitsATextAnswer() {
        submitTextAnswer();
    }

    @When("the student submits a link answer")
    public void studentSubmitsALinkAnswer() {
        state.submission = submissionService.submit(
                state.assignment.getId(),
                state.student.getId(),
                null,
                "https://example.com/answers/bdd");
    }

    @Then("the submission is stored for the assignment")
    public void submissionIsStored() {
        Submission stored = submissionRepository
                .findByAssignmentIdAndStudentId(state.assignment.getId(), state.student.getId())
                .orElseThrow();
        assertThat(stored.getContent() != null ? stored.getContent() : stored.getUrl()).isNotBlank();
        assertThat(state.submission).isNotNull();
    }

    @Then("the instructor sees the submission in the review list")
    public void instructorSeesSubmissionInReviewList() {
        List<SubmissionDto> review = submissionService.listForAssignment(
                state.assignment.getId(), state.instructor.getId());
        assertThat(review)
                .extracting(SubmissionDto::studentName)
                .contains(state.student.getFullName());
    }

    @When("the instructor grades the submission with {int} and feedback {string}")
    public void instructorGradesSubmission(int grade, String feedback) {
        state.submission = submissionService.grade(
                state.submission.id(),
                state.instructor.getId(),
                new GradeRequest(grade, feedback));
    }

    @Then("the student sees grade {int} and feedback {string}")
    public void studentSeesGradeAndFeedback(int grade, String feedback) {
        SubmissionDto visible = submissionService.mySubmissions(state.student.getId()).stream()
                .filter(item -> item.assignmentId().equals(state.assignment.getId()))
                .findFirst()
                .orElseThrow();
        assertThat(visible.grade()).isEqualTo(grade);
        assertThat(visible.feedback()).isEqualTo(feedback);
    }

    @Then("the grade letter is {string}")
    public void gradeLetterIs(String expected) {
        assertThat(state.submission.letter()).isEqualTo(expected);
    }

    private void submitTextAnswer() {
        state.submission = submissionService.submit(
                state.assignment.getId(),
                state.student.getId(),
                "پاسخ متنی دانشجو",
                null);
    }
}
