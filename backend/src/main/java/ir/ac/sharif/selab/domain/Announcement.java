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

import java.time.Instant;

@Entity
@Table(name = "announcements")
public class Announcement {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "course_id", nullable = false)
    private Course course;

    @Column(nullable = false, length = 200)
    private String title;

    @Column(nullable = false, length = 4000)
    private String body;

    @Column(nullable = false, length = 2000)
    private String audienceSummary;

    @Column(nullable = false)
    private int audienceCount;

    @Column(nullable = false)
    private Instant createdAt;

    protected Announcement() {
    }

    public Announcement(Course course, String title, String body, String audienceSummary, int audienceCount) {
        this.course = course;
        this.title = title;
        this.body = body;
        this.audienceSummary = audienceSummary;
        this.audienceCount = audienceCount;
        this.createdAt = Instant.now();
    }

    public Long getId() {
        return id;
    }

    public Course getCourse() {
        return course;
    }

    public String getTitle() {
        return title;
    }

    public String getBody() {
        return body;
    }

    public String getAudienceSummary() {
        return audienceSummary;
    }

    public int getAudienceCount() {
        return audienceCount;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }
}
