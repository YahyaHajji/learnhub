package ma.upf.learnhub.web;

import jakarta.validation.Valid;
import java.net.URI;
import java.util.List;
import ma.upf.learnhub.dto.EnrollmentRequest;
import ma.upf.learnhub.dto.EnrollmentResponse;
import ma.upf.learnhub.dto.ProgressRequest;
import ma.upf.learnhub.service.EnrollmentService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/enrollments")
public class EnrollmentController {
    private final EnrollmentService service;

    public EnrollmentController(EnrollmentService service) { this.service = service; }

    @GetMapping
    public List<EnrollmentResponse> findAll() { return service.findAll(); }

    @GetMapping("/{id}")
    public EnrollmentResponse findById(@PathVariable Long id) { return service.findById(id); }

    @PostMapping
    public ResponseEntity<EnrollmentResponse> create(@Valid @RequestBody EnrollmentRequest request) {
        EnrollmentResponse created = service.create(request);
        return ResponseEntity.created(URI.create("/api/enrollments/" + created.id())).body(created);
    }

    @PatchMapping("/{id}/progress")
    public EnrollmentResponse updateProgress(@PathVariable Long id, @Valid @RequestBody ProgressRequest request) {
        return service.updateProgress(id, request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) { service.delete(id); }
}
