package com.example.customermanagement.exception;
import com.example.customermanagement.dto.ErrorResponse;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.ConstraintViolationException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

@RestControllerAdvice
public class GlobalExceptionHandler {
    private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);
    @ExceptionHandler(CustomerNotFoundException.class)
    public ResponseEntity<ErrorResponse> handleNotFound(CustomerNotFoundException ex, HttpServletRequest req) {
        log.warn("Customer not found path={} message={}", req.getRequestURI(), ex.getMessage());
        return build(HttpStatus.NOT_FOUND, ex.getMessage(), req.getRequestURI(), null);
    }
    @ExceptionHandler(DuplicateEmailException.class)
    public ResponseEntity<ErrorResponse> handleDuplicate(DuplicateEmailException ex, HttpServletRequest req) {
        log.warn("Duplicate customer request path={} message={}", req.getRequestURI(), ex.getMessage());
        return build(HttpStatus.CONFLICT, ex.getMessage(), req.getRequestURI(), null);
    }
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErrorResponse> handleValidation(MethodArgumentNotValidException ex, HttpServletRequest req) {
        Map<String,String> errors = new HashMap<>();
        for (FieldError fe : ex.getBindingResult().getFieldErrors()) errors.put(fe.getField(), fe.getDefaultMessage());
        log.debug("Validation failed path={} errors={}", req.getRequestURI(), errors);
        return build(HttpStatus.BAD_REQUEST, "Validation failed", req.getRequestURI(), errors);
    }
    @ExceptionHandler(ConstraintViolationException.class)
    public ResponseEntity<ErrorResponse> handleConstraint(ConstraintViolationException ex, HttpServletRequest req) {
        Map<String,String> errors = new HashMap<>();
        ex.getConstraintViolations().forEach(cv -> {
            String p = cv.getPropertyPath().toString();
            errors.put(p.contains(".") ? p.substring(p.lastIndexOf('.')+1) : p, cv.getMessage());
        });
        log.debug("Constraint violation path={} errors={}", req.getRequestURI(), errors);
        return build(HttpStatus.BAD_REQUEST, "Constraint violation", req.getRequestURI(), errors);
    }
    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ResponseEntity<ErrorResponse> handleTypeMismatch(MethodArgumentTypeMismatchException ex, HttpServletRequest req) {
        log.debug("Type mismatch path={} param={} value={}", req.getRequestURI(), ex.getName(), ex.getValue());
        return build(HttpStatus.BAD_REQUEST, "Invalid value for parameter: " + ex.getName(), req.getRequestURI(), null);
    }
    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorResponse> handleGeneric(Exception ex, HttpServletRequest req) {
        log.error("Unexpected error", ex);
        return build(HttpStatus.INTERNAL_SERVER_ERROR, "An unexpected error occurred", req.getRequestURI(), null);
    }
    private ResponseEntity<ErrorResponse> build(HttpStatus status, String message, String path, Map<String,String> errs) {
        return ResponseEntity.status(status).body(ErrorResponse.builder()
            .status(status.value()).error(status.getReasonPhrase())
            .message(message).path(path).timestamp(LocalDateTime.now()).validationErrors(errs).build());
    }
}
