package ma.upf.learnhub.dto;

import java.time.Instant;
import ma.upf.learnhub.domain.Enrollment;

public record EnrollmentResponse(Long id, Long learnerId, String learnerName,
                                 Long courseId, String courseTitle, int progress, Instant enrolledAt) {
    public static EnrollmentResponse from(Enrollment e) {
        return new EnrollmentResponse(e.getId(),
                e.getLearner().getId(), e.getLearner().getFirstName() + " " + e.getLearner().getLastName(),
                e.getCourse().getId(), e.getCourse().getTitle(),
                e.getProgress(), e.getEnrolledAt());
    }
}
