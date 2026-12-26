package ma.upf.learnhub.repository;

import ma.upf.learnhub.domain.Enrollment;
import org.springframework.data.jpa.repository.JpaRepository;

public interface EnrollmentRepository extends JpaRepository<Enrollment, Long> {
    boolean existsByCourseId(Long courseId);
}
