package ma.upf.learnhub.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

import java.util.Optional;
import ma.upf.learnhub.domain.Course;
import ma.upf.learnhub.domain.Enrollment;
import ma.upf.learnhub.domain.Learner;
import ma.upf.learnhub.dto.EnrollmentRequest;
import ma.upf.learnhub.dto.ProgressRequest;
import ma.upf.learnhub.exception.BadRequestException;
import ma.upf.learnhub.exception.ConflictException;
import ma.upf.learnhub.exception.NotFoundException;
import ma.upf.learnhub.repository.CourseRepository;
import ma.upf.learnhub.repository.EnrollmentRepository;
import ma.upf.learnhub.repository.LearnerRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

@ExtendWith(MockitoExtension.class)
class EnrollmentServiceTest {
    @Mock EnrollmentRepository enrollments;
    @Mock LearnerRepository learners;
    @Mock CourseRepository courses;
    @InjectMocks EnrollmentService service;

    private final Learner learner = new Learner("Sara", "Alami", "sara@example.com");
    private final Course docker = course(10, "Docker");
    private final Course kubernetes = course(20, "Kubernetes");
    private final EnrollmentRequest enrollInKubernetes = new EnrollmentRequest(1L, 20L);

    private static Course course(long id, String title) {
        Course c = new Course();
        ReflectionTestUtils.setField(c, "id", id);
        c.setTitle(title);
        return c;
    }

    @BeforeEach
    void setUp() {
        ReflectionTestUtils.setField(learner, "id", 1L);
        kubernetes.getPrerequisites().add(docker);
    }

    private void learnerAndCourseExist() {
        when(learners.findById(1L)).thenReturn(Optional.of(learner));
        when(courses.findById(20L)).thenReturn(Optional.of(kubernetes));
    }

    @Test
    void createEnrollsWhenPrerequisitesAreCompleted() {
        learnerAndCourseExist();
        when(enrollments.existsByLearnerIdAndCourseIdAndProgress(1L, 10L, 100)).thenReturn(true);
        when(enrollments.save(any())).thenAnswer(i -> i.getArgument(0));

        var result = service.create(enrollInKubernetes);

        assertThat(result.learnerId()).isEqualTo(1L);
        assertThat(result.courseId()).isEqualTo(20L);
        assertThat(result.progress()).isZero();
    }

    @Test
    void createRejectsMissingPrerequisites() {
        learnerAndCourseExist();
        when(enrollments.existsByLearnerIdAndCourseIdAndProgress(1L, 10L, 100)).thenReturn(false);

        assertThatThrownBy(() -> service.create(enrollInKubernetes))
                .isInstanceOf(ConflictException.class)
                .hasMessageContaining("Docker");
        verify(enrollments, never()).save(any());
    }

    @Test
    void createRejectsSecondEnrollmentInTheSameCourse() {
        learnerAndCourseExist();
        when(enrollments.existsByLearnerIdAndCourseId(1L, 20L)).thenReturn(true);

        assertThatThrownBy(() -> service.create(enrollInKubernetes)).isInstanceOf(ConflictException.class);
        verify(enrollments, never()).save(any());
    }

    @Test
    void createFailsWhenLearnerIsMissing() {
        when(learners.findById(1L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.create(enrollInKubernetes)).isInstanceOf(NotFoundException.class);
    }

    @Test
    void createFailsWhenCourseIsMissing() {
        when(learners.findById(1L)).thenReturn(Optional.of(learner));
        when(courses.findById(20L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.create(enrollInKubernetes)).isInstanceOf(NotFoundException.class);
    }

    @ParameterizedTest
    @ValueSource(ints = {0, 100})
    void progressAcceptsTheLimits(int progress) {
        when(enrollments.findById(5L)).thenReturn(Optional.of(new Enrollment(learner, docker)));

        assertThat(service.updateProgress(5L, new ProgressRequest(progress)).progress()).isEqualTo(progress);
    }

    @ParameterizedTest
    @ValueSource(ints = {-1, 101})
    void progressRejectsValuesOutsideTheLimits(int progress) {
        assertThatThrownBy(() -> service.updateProgress(5L, new ProgressRequest(progress)))
                .isInstanceOf(BadRequestException.class);
    }

    @Test
    void deleteCancelsTheEnrollment() {
        Enrollment enrollment = new Enrollment(learner, docker);
        when(enrollments.findById(5L)).thenReturn(Optional.of(enrollment));

        service.delete(5L);

        verify(enrollments).delete(enrollment);
    }
}
