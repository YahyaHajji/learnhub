package ma.upf.learnhub.repository;

import ma.upf.learnhub.domain.Course;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface CourseRepository extends JpaRepository<Course, Long>, JpaSpecificationExecutor<Course> {
    boolean existsByCategoryId(Long categoryId);
    boolean existsByPrerequisitesId(Long courseId);
}
