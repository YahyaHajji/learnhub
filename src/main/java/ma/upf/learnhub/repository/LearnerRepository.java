package ma.upf.learnhub.repository;

import ma.upf.learnhub.domain.Learner;
import org.springframework.data.jpa.repository.JpaRepository;

public interface LearnerRepository extends JpaRepository<Learner, Long> {
}
