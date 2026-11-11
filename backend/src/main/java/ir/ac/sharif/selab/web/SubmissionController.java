package ir.ac.sharif.selab.web;

import ir.ac.sharif.selab.service.SubmissionService;
import ir.ac.sharif.selab.web.dto.GradeRequest;
import ir.ac.sharif.selab.web.dto.SubmissionDto;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api")
public class SubmissionController {

    private final SubmissionService submissions;

    public SubmissionController(SubmissionService submissions) {
        this.submissions = submissions;
    }

    @PatchMapping("/submissions/{submissionId}/grade")
    public SubmissionDto grade(
            @PathVariable Long submissionId,
            @Valid @RequestBody GradeRequest request,
            @RequestHeader(name = "X-Demo-User-Id", required = false) Long userId) {
        return submissions.grade(submissionId, userId, request);
    }

    @GetMapping("/me/submissions")
    public List<SubmissionDto> mySubmissions(
            @RequestHeader(name = "X-Demo-User-Id", required = false) Long userId) {
        return submissions.mySubmissions(userId);
    }
}
