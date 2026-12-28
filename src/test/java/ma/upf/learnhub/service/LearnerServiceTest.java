package ma.upf.learnhub.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

import jakarta.validation.Validation;
import jakarta.validation.ValidatorFactory;
import java.util.Optional;
import ma.upf.learnhub.domain.Learner;
import ma.upf.learnhub.dto.LearnerRequest;
import ma.upf.learnhub.exception.ConflictException;
import ma.upf.learnhub.exception.NotFoundException;
import ma.upf.learnhub.repository.EnrollmentRepository;
import ma.upf.learnhub.repository.LearnerRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class LearnerServiceTest {
    @Mock LearnerRepository learners;
    @Mock EnrollmentRepository enrollments;
    @InjectMocks LearnerService service;

    private final Learner sara = new Learner("Sara", "Alami", "sara@example.com");

    private LearnerRequest request(String email) {
        return new LearnerRequest(" Sara ", " Alami ", email);
    }

    @Test
    void createCleansNamesAndEmail() {
        when(learners.save(any())).thenAnswer(i -> i.getArgument(0));

        var result = service.create(request("Sara@Example.com"));

        assertThat(result.firstName()).isEqualTo("Sara");
        assertThat(result.lastName()).isEqualTo("Alami");
        assertThat(result.email()).isEqualTo("sara@example.com");
    }

    @Test
    void requestRejectsInvalidEmail() {
        try (ValidatorFactory factory = Validation.buildDefaultValidatorFactory()) {
            var validator = factory.getValidator();

            assertThat(validator.validate(request("not-an-email"))).hasSize(1);
            assertThat(validator.validate(request("sara@example.com"))).isEmpty();
        }
    }

    @Test
    void createRejectsDuplicateEmail() {
        when(learners.existsByEmailIgnoreCase("sara@example.com")).thenReturn(true);

        assertThatThrownBy(() -> service.create(request("sara@example.com")))
                .isInstanceOf(ConflictException.class);
        verify(learners, never()).save(any());
    }

    @Test
    void updateRejectsEmailOfAnotherLearner() {
        when(learners.findById(1L)).thenReturn(Optional.of(sara));
        when(learners.existsByEmailIgnoreCaseAndIdNot("omar@example.com", 1L)).thenReturn(true);

        assertThatThrownBy(() -> service.update(1L, request("omar@example.com")))
                .isInstanceOf(ConflictException.class);
        assertThat(sara.getEmail()).isEqualTo("sara@example.com");
    }

    @Test
    void updateChangesTheLearner() {
        when(learners.findById(1L)).thenReturn(Optional.of(sara));

        assertThat(service.update(1L, request("new@example.com")).email()).isEqualTo("new@example.com");
    }

    @Test
    void deleteRejectsLearnerWithEnrollments() {
        when(learners.findById(1L)).thenReturn(Optional.of(sara));
        when(enrollments.existsByLearnerId(1L)).thenReturn(true);

        assertThatThrownBy(() -> service.delete(1L)).isInstanceOf(ConflictException.class);
        verify(learners, never()).delete(any());
    }

    @Test
    void deleteRemovesLearnerWithoutEnrollments() {
        when(learners.findById(1L)).thenReturn(Optional.of(sara));

        service.delete(1L);

        verify(learners).delete(sara);
    }

    @Test
    void findByIdFailsWhenMissing() {
        when(learners.findById(9L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.findById(9L)).isInstanceOf(NotFoundException.class);
    }
}
