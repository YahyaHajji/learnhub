package ma.upf.learnhub.repository;

import java.util.Locale;
import ma.upf.learnhub.domain.Course;
import ma.upf.learnhub.domain.Level;
import org.springframework.data.jpa.domain.Specification;

/** One small filter per search parameter. The service combines the ones it needs. */
public final class CourseSpecifications {
    private CourseSpecifications() {}

    public static Specification<Course> titleContains(String title) {
        // Escape % and _ so that they are searched as normal characters.
        String text = title.trim().toLowerCase(Locale.ROOT)
                .replace("\\", "\\\\").replace("%", "\\%").replace("_", "\\_");
        return (course, query, cb) -> cb.like(cb.lower(course.get("title")), "%" + text + "%", '\\');
    }

    public static Specification<Course> hasLevel(Level level) {
        return (course, query, cb) -> cb.equal(course.get("level"), level);
    }

    public static Specification<Course> inCategory(Long categoryId) {
        return (course, query, cb) -> cb.equal(course.get("category").get("id"), categoryId);
    }
}
