package ma.upf.learnhub.exception;

import java.time.Instant;
import java.util.stream.Collectors;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.context.request.ServletWebRequest;
import org.springframework.web.context.request.WebRequest;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;

/** Turns every exception into the same JSON shape, without the stack trace. */
@ControllerAdvice
public class GlobalExceptionHandler extends ResponseEntityExceptionHandler {
    private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    @ExceptionHandler(BadRequestException.class)
    public ResponseEntity<Object> badRequest(BadRequestException ex, WebRequest request) {
        return build(HttpStatus.BAD_REQUEST, ex.getMessage(), HttpHeaders.EMPTY, request);
    }

    @ExceptionHandler(NotFoundException.class)
    public ResponseEntity<Object> notFound(NotFoundException ex, WebRequest request) {
        return build(HttpStatus.NOT_FOUND, ex.getMessage(), HttpHeaders.EMPTY, request);
    }

    @ExceptionHandler(ConflictException.class)
    public ResponseEntity<Object> conflict(ConflictException ex, WebRequest request) {
        return build(HttpStatus.CONFLICT, ex.getMessage(), HttpHeaders.EMPTY, request);
    }

    /** Two requests at the same time can pass the service check: the database constraint stops the second. */
    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<Object> databaseConflict(DataIntegrityViolationException ex, WebRequest request) {
        log.warn("Database constraint violated", ex);
        return build(HttpStatus.CONFLICT, "The data conflicts with existing data", HttpHeaders.EMPTY, request);
    }

    /** Anything unexpected: details go to the log only, never to the client. */
    @ExceptionHandler(Exception.class)
    public ResponseEntity<Object> unexpected(Exception ex, WebRequest request) {
        log.error("Unexpected error", ex);
        return build(HttpStatus.INTERNAL_SERVER_ERROR, "Unexpected server error", HttpHeaders.EMPTY, request);
    }

    /** @Valid failed: list the wrong fields. */
    @Override
    protected ResponseEntity<Object> handleMethodArgumentNotValid(MethodArgumentNotValidException ex,
            HttpHeaders headers, HttpStatusCode status, WebRequest request) {
        String message = ex.getBindingResult().getFieldErrors().stream()
                .map(e -> e.getField() + ": " + e.getDefaultMessage())
                .sorted()
                .collect(Collectors.joining(", "));
        return build(status, message, headers, request);
    }

    /** Errors raised by Spring itself: unreadable JSON, wrong parameter type, unknown URL... */
    @Override
    protected ResponseEntity<Object> handleExceptionInternal(Exception ex, Object body,
            HttpHeaders headers, HttpStatusCode status, WebRequest request) {
        String message = "Request failed";
        if (body instanceof ProblemDetail problem) {
            message = problem.getDetail();
        } else if (ex instanceof org.springframework.web.ErrorResponse error) {
            message = error.getBody().getDetail();
        }
        return build(status, message, headers, request);
    }

    private ResponseEntity<Object> build(HttpStatusCode status, String message,
            HttpHeaders headers, WebRequest request) {
        HttpStatus known = HttpStatus.resolve(status.value());
        String error = known == null ? "Error" : known.getReasonPhrase();
        String path = ((ServletWebRequest) request).getRequest().getRequestURI();
        ApiError body = new ApiError(Instant.now(), status.value(), error, message, path);
        return ResponseEntity.status(status).headers(headers).body(body);
    }
}
