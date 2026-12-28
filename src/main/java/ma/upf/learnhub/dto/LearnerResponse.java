package ma.upf.learnhub.dto;

import ma.upf.learnhub.domain.Learner;

public record LearnerResponse(Long id, String firstName, String lastName, String email) {
    public static LearnerResponse from(Learner l) {
        return new LearnerResponse(l.getId(), l.getFirstName(), l.getLastName(), l.getEmail());
    }
}
