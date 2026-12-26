package ma.upf.learnhub.dto;

import java.util.List;
import ma.upf.learnhub.domain.Course;
import ma.upf.learnhub.domain.Level;

public record CourseResponse(Long id, String title, String description, Level level,
                             Long categoryId, String categoryName, List<Long> prerequisiteIds) {
    public static CourseResponse from(Course c) {
        return new CourseResponse(c.getId(), c.getTitle(), c.getDescription(), c.getLevel(),
                c.getCategory().getId(), c.getCategory().getName(),
                c.getPrerequisites().stream().map(Course::getId).sorted().toList());
    }
}
