package ir.ac.sharif.selab.web;

import ir.ac.sharif.selab.service.AssignmentService;
import ir.ac.sharif.selab.service.SubmissionService;
import ir.ac.sharif.selab.web.dto.AssignmentDto;
import ir.ac.sharif.selab.web.dto.CreateAssignmentRequest;
import ir.ac.sharif.selab.web.dto.SubmissionDto;
import ir.ac.sharif.selab.web.dto.SubmitRequest;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api")
public class AssignmentController {

    private final AssignmentService assignments;
    private final SubmissionService submissions;

    public AssignmentController(AssignmentService assignments, SubmissionService submissions) {
        this.assignments = assignments;
        this.submissions = submissions;
    }

    @GetMapping("/courses/{courseId}/assignments")
    public List<AssignmentDto> listForCourse(
            @PathVariable Long courseId,
            @RequestHeader(name = "X-Demo-User-Id", required = false) Long userId) {
        return assignments.listForCourse(courseId, userId);
    }

    @PostMapping("/courses/{courseId}/assignments")
    public AssignmentDto create(
            @PathVariable Long courseId,
            @Valid @RequestBody CreateAssignmentRequest request,
            @RequestHeader(name = "X-Demo-User-Id", required = false) Long userId) {
        return assignments.create(courseId, userId, request);
    }

    @GetMapping("/assignments/{assignmentId}")
    public AssignmentDto get(
            @PathVariable Long assignmentId,
            @RequestHeader(name = "X-Demo-User-Id", required = false) Long userId) {
        return assignments.get(assignmentId, userId);
    }

    @PostMapping("/assignments/{assignmentId}/publish")
    public AssignmentDto publish(
            @PathVariable Long assignmentId,
            @RequestHeader(name = "X-Demo-User-Id", required = false) Long userId) {
        return assignments.publish(assignmentId, userId);
    }

    @GetMapping("/assignments/{assignmentId}/submissions")
    public List<SubmissionDto> listSubmissions(
            @PathVariable Long assignmentId,
            @RequestHeader(name = "X-Demo-User-Id", required = false) Long userId) {
        return submissions.listForAssignment(assignmentId, userId);
    }

    @PostMapping("/assignments/{assignmentId}/submissions")
    public SubmissionDto submit(
            @PathVariable Long assignmentId,
            @Valid @RequestBody SubmitRequest request,
            @RequestHeader(name = "X-Demo-User-Id", required = false) Long userId) {
        return submissions.submit(assignmentId, userId, request.content(), request.url());
    }
}
