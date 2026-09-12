package com.recruitspeakers.app.error;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.context.request.ServletWebRequest;
import java.util.NoSuchElementException;
@RestControllerAdvice
public class GlobalExceptionHandler {
    private ResponseEntity<ApiError> error(HttpStatus status,String message,ServletWebRequest request) {
        return ResponseEntity.status(status).body(new ApiError(status.value(),status.getReasonPhrase(),message,request.getRequest().getRequestURI()));
    }
    @ExceptionHandler(IllegalArgumentException.class) public ResponseEntity<ApiError> bad(IllegalArgumentException e,ServletWebRequest r) {return error(HttpStatus.BAD_REQUEST,e.getMessage(),r);}
    @ExceptionHandler(NoSuchElementException.class) public ResponseEntity<ApiError> missing(NoSuchElementException e,ServletWebRequest r) {return error(HttpStatus.NOT_FOUND,e.getMessage(),r);}
    @ExceptionHandler(ConflictException.class) public ResponseEntity<ApiError> conflict(ConflictException e,ServletWebRequest r) {return error(HttpStatus.CONFLICT,e.getMessage(),r);}
    @ExceptionHandler(org.springframework.dao.DataIntegrityViolationException.class) public ResponseEntity<ApiError> data(Exception e,ServletWebRequest r) {return error(HttpStatus.CONFLICT,"Duplicate record or related data prevents this operation",r);}
    @ExceptionHandler(org.springframework.security.authentication.BadCredentialsException.class) public ResponseEntity<ApiError> login(Exception e,ServletWebRequest r) {return error(HttpStatus.UNAUTHORIZED,"Invalid email or password",r);}
    @ExceptionHandler({org.springframework.http.converter.HttpMessageNotReadableException.class,org.springframework.web.method.annotation.MethodArgumentTypeMismatchException.class})
    public ResponseEntity<ApiError> json(Exception e,ServletWebRequest r) {return error(HttpStatus.BAD_REQUEST,"Invalid JSON, date or parameter type",r);}
}
