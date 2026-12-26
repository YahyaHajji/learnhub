package ma.upf.learnhub.domain;

import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(uniqueConstraints = @UniqueConstraint(columnNames = {"learner_id", "course_id"}))
public class Enrollment {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    private Learner learner;

    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    private Course course;

    @Column(nullable = false)
    private int progress = 0;

    @Column(nullable = false, updatable = false)
    private Instant enrolledAt = Instant.now();

    protected Enrollment() {}

    public Enrollment(Learner learner, Course course) {
        this.learner = learner;
        this.course = course;
    }

    public Long getId() { return id; }
    public Learner getLearner() { return learner; }
    public Course getCourse() { return course; }
    public int getProgress() { return progress; }
    public void setProgress(int progress) { this.progress = progress; }
    public Instant getEnrolledAt() { return enrolledAt; }
}
