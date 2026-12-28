package ma.upf.learnhub.repository;

import ma.upf.learnhub.domain.Enrollment;
import org.springframework.data.jpa.repository.JpaRepository;

public interface EnrollmentRepository extends JpaRepository<Enrollment, Long> {
    boolean existsByCourseId(Long courseId);
    boolean existsByLearnerId(Long learnerId);
    boolean existsByLearnerIdAndCourseId(Long learnerId, Long courseId);
    boolean existsByLearnerIdAndCourseIdAndProgress(Long learnerId, Long courseId, int progress);
}
