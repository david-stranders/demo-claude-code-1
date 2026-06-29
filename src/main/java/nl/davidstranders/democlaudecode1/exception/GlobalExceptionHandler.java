package nl.davidstranders.democlaudecode1.exception;

import jakarta.validation.ConstraintViolationException;
import nl.davidstranders.democlaudecode1.service.SpeakerService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.context.request.WebRequest;

import java.net.URI;
import java.util.HashMap;
import java.util.Map;

@RestControllerAdvice
public class GlobalExceptionHandler {

  @ExceptionHandler(MethodArgumentNotValidException.class)
  public ProblemDetail handleValidationException(MethodArgumentNotValidException ex, WebRequest request) {
    var problemDetail = ProblemDetail.forStatusAndDetail(
        HttpStatus.BAD_REQUEST,
        "Validation failed for one or more fields"
    );
    problemDetail.setTitle("Validation Error");
    problemDetail.setType(URI.create("https://api.example.com/errors/validation-error"));

    Map<String, String> errors = new HashMap<>();
    ex.getBindingResult().getFieldErrors().forEach(error ->
        errors.put(error.getField(), error.getDefaultMessage())
    );
    problemDetail.setProperty("errors", errors);

    return problemDetail;
  }

  @ExceptionHandler(ConstraintViolationException.class)
  public ProblemDetail handleConstraintViolation(ConstraintViolationException ex, WebRequest request) {
    var problemDetail = ProblemDetail.forStatusAndDetail(
        HttpStatus.BAD_REQUEST,
        "Constraint violation occurred"
    );
    problemDetail.setTitle("Constraint Violation");
    problemDetail.setType(URI.create("https://api.example.com/errors/constraint-violation"));

    Map<String, String> errors = new HashMap<>();
    ex.getConstraintViolations().forEach(violation ->
        errors.put(violation.getPropertyPath().toString(), violation.getMessage())
    );
    problemDetail.setProperty("errors", errors);

    return problemDetail;
  }

  @ExceptionHandler(BadCredentialsException.class)
  public ProblemDetail handleBadCredentials(BadCredentialsException ex, WebRequest request) {
    var problemDetail = ProblemDetail.forStatusAndDetail(
        HttpStatus.UNAUTHORIZED,
        "Invalid credentials provided"
    );
    problemDetail.setTitle("Authentication Failed");
    problemDetail.setType(URI.create("https://api.example.com/errors/authentication-failed"));

    return problemDetail;
  }

  @ExceptionHandler(SpeakerService.SpeakerNotFoundException.class)
  public ProblemDetail handleSpeakerNotFound(SpeakerService.SpeakerNotFoundException ex, WebRequest request) {
    var problemDetail = ProblemDetail.forStatusAndDetail(
        HttpStatus.NOT_FOUND,
        ex.getMessage()
    );
    problemDetail.setTitle("Speaker Not Found");
    problemDetail.setType(URI.create("https://api.example.com/errors/not-found"));

    return problemDetail;
  }

  @ExceptionHandler(Exception.class)
  public ProblemDetail handleGenericException(Exception ex, WebRequest request) {
    var problemDetail = ProblemDetail.forStatusAndDetail(
        HttpStatus.INTERNAL_SERVER_ERROR,
        "An unexpected error occurred"
    );
    problemDetail.setTitle("Internal Server Error");
    problemDetail.setType(URI.create("https://api.example.com/errors/internal-error"));
    problemDetail.setProperty("message", ex.getMessage());

    return problemDetail;
  }

}
