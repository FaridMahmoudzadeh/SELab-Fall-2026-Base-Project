package ir.ac.sharif.selab.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;

import java.time.Instant;

@Entity
@Table(name = "submissions",
        uniqueConstraints = @UniqueConstraint(columnNames = {"assignment_id", "student_id"}))
public class Submission {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "assignment_id", nullable = false)
    private Assignment assignment;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "student_id", nullable = false)
    private AppUser student;

    @Column(length = 5000)
    private String content;

    @Column(length = 2000)
    private String url;

    @Column(nullable = false)
    private Instant submittedAt;

    private Integer grade;

    @Column(length = 2000)
    private String feedback;

    private Instant reviewedAt;

    @Column(nullable = false)
    private int revisionCount;

    protected Submission() {
    }

    public Submission(Assignment assignment, AppUser student, String content, String url) {
        this.assignment = assignment;
        this.student = student;
        this.content = content;
        this.url = url;
        this.submittedAt = Instant.now();
        this.revisionCount = 0;
    }

    public void updateAnswer(String content, String url) {
        this.content = content;
        this.url = url;
        this.submittedAt = Instant.now();
        this.revisionCount++;
    }

    public int getRevisionCount() {
        return revisionCount;
    }

    public void review(Integer grade, String feedback, Instant reviewedAt) {
        this.grade = grade;
        this.feedback = feedback;
        this.reviewedAt = reviewedAt;
    }

    public Long getId() {
        return id;
    }

    public Assignment getAssignment() {
        return assignment;
    }

    public AppUser getStudent() {
        return student;
    }

    public String getContent() {
        return content;
    }

    public String getUrl() {
        return url;
    }

    public Instant getSubmittedAt() {
        return submittedAt;
    }

    public Integer getGrade() {
        return grade;
    }

    public String getFeedback() {
        return feedback;
    }

    public Instant getReviewedAt() {
        return reviewedAt;
    }
}
