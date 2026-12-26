package ma.upf.learnhub.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

import java.util.Optional;
import java.util.Set;
import ma.upf.learnhub.domain.Category;
import ma.upf.learnhub.domain.Course;
import ma.upf.learnhub.domain.Level;
import ma.upf.learnhub.dto.CourseRequest;
import ma.upf.learnhub.exception.BadRequestException;
import ma.upf.learnhub.exception.ConflictException;
import ma.upf.learnhub.exception.NotFoundException;
import ma.upf.learnhub.repository.CategoryRepository;
import ma.upf.learnhub.repository.CourseRepository;
import ma.upf.learnhub.repository.EnrollmentRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

@ExtendWith(MockitoExtension.class)
class CourseServiceTest {
    @Mock CourseRepository courses;
    @Mock CategoryRepository categories;
    @Mock EnrollmentRepository enrollments;
    @InjectMocks CourseService service;

    private final Category category = new Category("DevOps");

    private Course course(long id) {
        Course c = new Course();
        ReflectionTestUtils.setField(c, "id", id);
        c.setTitle("Course " + id);
        c.setLevel(Level.BEGINNER);
        c.setCategory(category);
        return c;
    }

    private CourseRequest request(Set<Long> prerequisites) {
        return new CourseRequest(" Docker ", null, Level.BEGINNER, 1L, prerequisites);
    }

    @Test
    void createSavesCourseWithPrerequisites() {
        Course basics = course(2);
        when(categories.findById(1L)).thenReturn(Optional.of(category));
        when(courses.findById(2L)).thenReturn(Optional.of(basics));
        when(courses.save(any())).thenAnswer(i -> i.getArgument(0));

        var result = service.create(request(Set.of(2L)));

        assertThat(result.title()).isEqualTo("Docker");
        assertThat(result.prerequisiteIds()).containsExactly(2L);
    }

    @Test
    void createFailsWhenCategoryIsMissing() {
        when(categories.findById(1L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.create(request(null))).isInstanceOf(NotFoundException.class);
    }

    @Test
    void courseCannotRequireItself() {
        Course c = course(5);
        when(categories.findById(1L)).thenReturn(Optional.of(category));
        when(courses.findById(5L)).thenReturn(Optional.of(c));

        assertThatThrownBy(() -> service.update(5L, request(Set.of(5L))))
                .isInstanceOf(BadRequestException.class);
    }

    @Test
    void prerequisitesCannotCreateALoop() {
        Course first = course(1);
        Course second = course(2);
        second.getPrerequisites().add(first);
        when(categories.findById(1L)).thenReturn(Optional.of(category));
        when(courses.findById(1L)).thenReturn(Optional.of(first));
        when(courses.findById(2L)).thenReturn(Optional.of(second));

        assertThatThrownBy(() -> service.update(1L, request(Set.of(2L))))
                .isInstanceOf(BadRequestException.class);
    }

    @Test
    void deleteRejectsCourseWithEnrollments() {
        when(courses.findById(1L)).thenReturn(Optional.of(course(1)));
        when(enrollments.existsByCourseId(1L)).thenReturn(true);

        assertThatThrownBy(() -> service.delete(1L)).isInstanceOf(ConflictException.class);
    }

    @Test
    void deleteRejectsCourseUsedAsPrerequisite() {
        when(courses.findById(1L)).thenReturn(Optional.of(course(1)));
        when(courses.existsByPrerequisitesId(1L)).thenReturn(true);

        assertThatThrownBy(() -> service.delete(1L)).isInstanceOf(ConflictException.class);
    }

    @Test
    void deleteRemovesFreeCourse() {
        Course c = course(1);
        when(courses.findById(1L)).thenReturn(Optional.of(c));

        service.delete(1L);

        verify(courses).delete(c);
    }
}
