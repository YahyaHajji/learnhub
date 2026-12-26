package ma.upf.learnhub.repository;

import ma.upf.learnhub.domain.Course;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CourseRepository extends JpaRepository<Course, Long> {
    boolean existsByCategoryId(Long categoryId);
    boolean existsByPrerequisitesId(Long courseId);
}
