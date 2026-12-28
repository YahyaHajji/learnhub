package ma.upf.learnhub.service;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import ma.upf.learnhub.domain.Category;
import ma.upf.learnhub.domain.Course;
import ma.upf.learnhub.domain.Level;
import ma.upf.learnhub.dto.CourseRequest;
import ma.upf.learnhub.dto.CourseResponse;
import ma.upf.learnhub.exception.BadRequestException;
import ma.upf.learnhub.exception.ConflictException;
import ma.upf.learnhub.exception.NotFoundException;
import ma.upf.learnhub.repository.CategoryRepository;
import ma.upf.learnhub.repository.CourseRepository;
import ma.upf.learnhub.repository.CourseSpecifications;
import ma.upf.learnhub.repository.EnrollmentRepository;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class CourseService {
    private final CourseRepository courses;
    private final CategoryRepository categories;
    private final EnrollmentRepository enrollments;

    public CourseService(CourseRepository courses, CategoryRepository categories,
                         EnrollmentRepository enrollments) {
        this.courses = courses;
        this.categories = categories;
        this.enrollments = enrollments;
    }

    @Transactional(readOnly = true)
    public List<CourseResponse> search(String title, Level level, Long categoryId) {
        List<Specification<Course>> filters = new ArrayList<>();
        if (title != null && !title.isBlank()) {
            filters.add(CourseSpecifications.titleContains(title));
        }
        if (level != null) {
            filters.add(CourseSpecifications.hasLevel(level));
        }
        if (categoryId != null) {
            filters.add(CourseSpecifications.inCategory(categoryId));
        }
        return courses.findAll(Specification.allOf(filters)).stream().map(CourseResponse::from).toList();
    }

    @Transactional(readOnly = true)
    public CourseResponse findById(Long id) {
        return CourseResponse.from(get(id));
    }

    public CourseResponse create(CourseRequest request) {
        Course course = new Course();
        apply(course, request);
        return CourseResponse.from(courses.save(course));
    }

    public CourseResponse update(Long id, CourseRequest request) {
        Course course = get(id);
        apply(course, request);
        return CourseResponse.from(course);
    }

    public void delete(Long id) {
        Course course = get(id);
        if (enrollments.existsByCourseId(id)) {
            throw new ConflictException("Course has enrollments");
        }
        if (courses.existsByPrerequisitesId(id)) {
            throw new ConflictException("Course is a prerequisite of another course");
        }
        courses.delete(course);
    }

    private void apply(Course course, CourseRequest request) {
        Category category = categories.findById(request.categoryId())
                .orElseThrow(() -> new NotFoundException("Category not found: " + request.categoryId()));
        Set<Course> prerequisites = new HashSet<>();
        if (request.prerequisiteIds() != null) {
            for (Long prerequisiteId : request.prerequisiteIds()) {
                Course prerequisite = get(prerequisiteId);
                if (course.getId() != null && leadsTo(prerequisite, course.getId(), new HashSet<>())) {
                    throw new BadRequestException("Prerequisites cannot create a loop");
                }
                prerequisites.add(prerequisite);
            }
        }
        course.setTitle(request.title().trim());
        course.setDescription(request.description());
        course.setLevel(request.level());
        course.setCategory(category);
        course.getPrerequisites().clear();
        course.getPrerequisites().addAll(prerequisites);
    }

    /** True if "from" is the target course, or needs it directly or indirectly. */
    private boolean leadsTo(Course from, Long targetId, Set<Long> visited) {
        if (targetId.equals(from.getId())) {
            return true;
        }
        if (!visited.add(from.getId())) {
            return false;
        }
        return from.getPrerequisites().stream().anyMatch(next -> leadsTo(next, targetId, visited));
    }

    private Course get(Long id) {
        return courses.findById(id)
                .orElseThrow(() -> new NotFoundException("Course not found: " + id));
    }
}
