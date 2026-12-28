package ma.upf.learnhub.web;

import jakarta.validation.Valid;
import java.net.URI;
import java.util.List;
import ma.upf.learnhub.domain.Level;
import ma.upf.learnhub.dto.CourseRequest;
import ma.upf.learnhub.dto.CourseResponse;
import ma.upf.learnhub.service.CourseService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/courses")
public class CourseController {
    private final CourseService service;

    public CourseController(CourseService service) { this.service = service; }

    @GetMapping
    public List<CourseResponse> search(@RequestParam(required = false) String title,
                                       @RequestParam(required = false) Level level,
                                       @RequestParam(required = false) Long categoryId) {
        return service.search(title, level, categoryId);
    }

    @GetMapping("/{id}")
    public CourseResponse findById(@PathVariable Long id) { return service.findById(id); }

    @PostMapping
    public ResponseEntity<CourseResponse> create(@Valid @RequestBody CourseRequest request) {
        CourseResponse created = service.create(request);
        return ResponseEntity.created(URI.create("/api/courses/" + created.id())).body(created);
    }

    @PutMapping("/{id}")
    public CourseResponse update(@PathVariable Long id, @Valid @RequestBody CourseRequest request) {
        return service.update(id, request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) { service.delete(id); }
}
