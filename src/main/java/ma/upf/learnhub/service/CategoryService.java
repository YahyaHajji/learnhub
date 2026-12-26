package ma.upf.learnhub.service;

import java.util.List;
import ma.upf.learnhub.domain.Category;
import ma.upf.learnhub.dto.CategoryRequest;
import ma.upf.learnhub.dto.CategoryResponse;
import ma.upf.learnhub.exception.ConflictException;
import ma.upf.learnhub.exception.NotFoundException;
import ma.upf.learnhub.repository.CategoryRepository;
import ma.upf.learnhub.repository.CourseRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class CategoryService {
    private final CategoryRepository categories;
    private final CourseRepository courses;

    public CategoryService(CategoryRepository categories, CourseRepository courses) {
        this.categories = categories;
        this.courses = courses;
    }

    @Transactional(readOnly = true)
    public List<CategoryResponse> findAll() {
        return categories.findAll().stream().map(CategoryResponse::from).toList();
    }

    @Transactional(readOnly = true)
    public CategoryResponse findById(Long id) {
        return CategoryResponse.from(get(id));
    }

    public CategoryResponse create(CategoryRequest request) {
        String name = request.name().trim();
        if (categories.existsByNameIgnoreCase(name)) {
            throw new ConflictException("Category name already exists");
        }
        return CategoryResponse.from(categories.save(new Category(name)));
    }

    public CategoryResponse update(Long id, CategoryRequest request) {
        Category category = get(id);
        String name = request.name().trim();
        if (categories.existsByNameIgnoreCaseAndIdNot(name, id)) {
            throw new ConflictException("Category name already exists");
        }
        category.setName(name);
        return CategoryResponse.from(category);
    }

    public void delete(Long id) {
        Category category = get(id);
        if (courses.existsByCategoryId(id)) {
            throw new ConflictException("Category still has courses");
        }
        categories.delete(category);
    }

    private Category get(Long id) {
        return categories.findById(id)
                .orElseThrow(() -> new NotFoundException("Category not found: " + id));
    }
}
