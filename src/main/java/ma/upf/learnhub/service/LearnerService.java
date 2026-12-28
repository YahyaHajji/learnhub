package ma.upf.learnhub.service;

import java.util.List;
import java.util.Locale;
import ma.upf.learnhub.domain.Learner;
import ma.upf.learnhub.dto.LearnerRequest;
import ma.upf.learnhub.dto.LearnerResponse;
import ma.upf.learnhub.exception.ConflictException;
import ma.upf.learnhub.exception.NotFoundException;
import ma.upf.learnhub.repository.EnrollmentRepository;
import ma.upf.learnhub.repository.LearnerRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class LearnerService {
    private final LearnerRepository learners;
    private final EnrollmentRepository enrollments;

    public LearnerService(LearnerRepository learners, EnrollmentRepository enrollments) {
        this.learners = learners;
        this.enrollments = enrollments;
    }

    @Transactional(readOnly = true)
    public List<LearnerResponse> findAll() {
        return learners.findAll().stream().map(LearnerResponse::from).toList();
    }

    @Transactional(readOnly = true)
    public LearnerResponse findById(Long id) {
        return LearnerResponse.from(get(id));
    }

    public LearnerResponse create(LearnerRequest request) {
        String email = normalize(request.email());
        if (learners.existsByEmailIgnoreCase(email)) {
            throw new ConflictException("Email already used");
        }
        Learner learner = new Learner(request.firstName().trim(), request.lastName().trim(), email);
        return LearnerResponse.from(learners.save(learner));
    }

    public LearnerResponse update(Long id, LearnerRequest request) {
        Learner learner = get(id);
        String email = normalize(request.email());
        if (learners.existsByEmailIgnoreCaseAndIdNot(email, id)) {
            throw new ConflictException("Email already used");
        }
        learner.setFirstName(request.firstName().trim());
        learner.setLastName(request.lastName().trim());
        learner.setEmail(email);
        return LearnerResponse.from(learner);
    }

    public void delete(Long id) {
        Learner learner = get(id);
        if (enrollments.existsByLearnerId(id)) {
            throw new ConflictException("Learner still has enrollments");
        }
        learners.delete(learner);
    }

    private String normalize(String email) {
        return email.trim().toLowerCase(Locale.ROOT);
    }

    private Learner get(Long id) {
        return learners.findById(id)
                .orElseThrow(() -> new NotFoundException("Learner not found: " + id));
    }
}
