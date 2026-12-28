package ma.upf.learnhub.service;

import java.util.List;
import ma.upf.learnhub.domain.Learner;
import ma.upf.learnhub.dto.LearnerRequest;
import ma.upf.learnhub.dto.LearnerResponse;
import ma.upf.learnhub.exception.NotFoundException;
import ma.upf.learnhub.repository.LearnerRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class LearnerService {
    private final LearnerRepository learners;

    public LearnerService(LearnerRepository learners) {
        this.learners = learners;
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
        Learner learner = new Learner(request.firstName().trim(), request.lastName().trim(), request.email());
        return LearnerResponse.from(learners.save(learner));
    }

    public LearnerResponse update(Long id, LearnerRequest request) {
        Learner learner = get(id);
        learner.setFirstName(request.firstName().trim());
        learner.setLastName(request.lastName().trim());
        learner.setEmail(request.email());
        return LearnerResponse.from(learner);
    }

    public void delete(Long id) {
        learners.delete(get(id));
    }

    private Learner get(Long id) {
        return learners.findById(id)
                .orElseThrow(() -> new NotFoundException("Learner not found: " + id));
    }
}
