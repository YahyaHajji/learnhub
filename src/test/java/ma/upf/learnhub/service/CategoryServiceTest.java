package ma.upf.learnhub.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

import java.util.Optional;
import ma.upf.learnhub.domain.Category;
import ma.upf.learnhub.dto.CategoryRequest;
import ma.upf.learnhub.exception.ConflictException;
import ma.upf.learnhub.exception.NotFoundException;
import ma.upf.learnhub.repository.CategoryRepository;
import ma.upf.learnhub.repository.CourseRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class CategoryServiceTest {
    @Mock CategoryRepository categories;
    @Mock CourseRepository courses;
    @InjectMocks CategoryService service;

    @Test
    void createTrimsTheName() {
        when(categories.save(any())).thenAnswer(i -> i.getArgument(0));

        assertThat(service.create(new CategoryRequest("  DevOps ")).name()).isEqualTo("DevOps");
    }

    @Test
    void createRejectsDuplicateName() {
        when(categories.existsByNameIgnoreCase("DevOps")).thenReturn(true);

        assertThatThrownBy(() -> service.create(new CategoryRequest("DevOps")))
                .isInstanceOf(ConflictException.class);
        verify(categories, never()).save(any());
    }

    @Test
    void updateRejectsNameOfAnotherCategory() {
        when(categories.findById(1L)).thenReturn(Optional.of(new Category("Java")));
        when(categories.existsByNameIgnoreCaseAndIdNot("DevOps", 1L)).thenReturn(true);

        assertThatThrownBy(() -> service.update(1L, new CategoryRequest("DevOps")))
                .isInstanceOf(ConflictException.class);
    }

    @Test
    void deleteRejectsCategoryWithCourses() {
        when(categories.findById(1L)).thenReturn(Optional.of(new Category("Java")));
        when(courses.existsByCategoryId(1L)).thenReturn(true);

        assertThatThrownBy(() -> service.delete(1L)).isInstanceOf(ConflictException.class);
        verify(categories, never()).delete(any());
    }

    @Test
    void findByIdFailsWhenMissing() {
        when(categories.findById(9L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.findById(9L)).isInstanceOf(NotFoundException.class);
    }
}
