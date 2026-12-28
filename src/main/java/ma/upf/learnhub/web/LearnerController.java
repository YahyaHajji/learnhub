package ma.upf.learnhub.web;

import jakarta.validation.Valid;
import java.net.URI;
import java.util.List;
import ma.upf.learnhub.dto.LearnerRequest;
import ma.upf.learnhub.dto.LearnerResponse;
import ma.upf.learnhub.service.LearnerService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/learners")
public class LearnerController {
    private final LearnerService service;

    public LearnerController(LearnerService service) { this.service = service; }

    @GetMapping
    public List<LearnerResponse> findAll() { return service.findAll(); }

    @GetMapping("/{id}")
    public LearnerResponse findById(@PathVariable Long id) { return service.findById(id); }

    @PostMapping
    public ResponseEntity<LearnerResponse> create(@Valid @RequestBody LearnerRequest request) {
        LearnerResponse created = service.create(request);
        return ResponseEntity.created(URI.create("/api/learners/" + created.id())).body(created);
    }

    @PutMapping("/{id}")
    public LearnerResponse update(@PathVariable Long id, @Valid @RequestBody LearnerRequest request) {
        return service.update(id, request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) { service.delete(id); }
}
