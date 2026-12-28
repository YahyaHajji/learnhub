package ma.upf.learnhub.service;

import java.util.List;
import ma.upf.learnhub.domain.Course;
import ma.upf.learnhub.domain.Enrollment;
import ma.upf.learnhub.domain.Learner;
import ma.upf.learnhub.dto.EnrollmentRequest;
import ma.upf.learnhub.dto.EnrollmentResponse;
import ma.upf.learnhub.dto.ProgressRequest;
import ma.upf.learnhub.exception.NotFoundException;
import ma.upf.learnhub.repository.CourseRepository;
import ma.upf.learnhub.repository.EnrollmentRepository;
import ma.upf.learnhub.repository.LearnerRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class EnrollmentService {
    private final EnrollmentRepository enrollments;
    private final LearnerRepository learners;
    private final CourseRepository courses;

    public EnrollmentService(EnrollmentRepository enrollments, LearnerRepository learners,
                             CourseRepository courses) {
        this.enrollments = enrollments;
        this.learners = learners;
        this.courses = courses;
    }

    @Transactional(readOnly = true)
    public List<EnrollmentResponse> findAll() {
        return enrollments.findAll().stream().map(EnrollmentResponse::from).toList();
    }

    @Transactional(readOnly = true)
    public EnrollmentResponse findById(Long id) {
        return EnrollmentResponse.from(get(id));
    }

    public EnrollmentResponse create(EnrollmentRequest request) {
        Learner learner = learners.findById(request.learnerId())
                .orElseThrow(() -> new NotFoundException("Learner not found: " + request.learnerId()));
        Course course = courses.findById(request.courseId())
                .orElseThrow(() -> new NotFoundException("Course not found: " + request.courseId()));
        return EnrollmentResponse.from(enrollments.save(new Enrollment(learner, course)));
    }

    public EnrollmentResponse updateProgress(Long id, ProgressRequest request) {
        Enrollment enrollment = get(id);
        enrollment.setProgress(request.progress());
        return EnrollmentResponse.from(enrollment);
    }

    public void delete(Long id) {
        enrollments.delete(get(id));
    }

    private Enrollment get(Long id) {
        return enrollments.findById(id)
                .orElseThrow(() -> new NotFoundException("Enrollment not found: " + id));
    }
}
