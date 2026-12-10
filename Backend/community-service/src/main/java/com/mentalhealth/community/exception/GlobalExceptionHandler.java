package com.mentalhealth.community.exception;
import org.springframework.http.*; import org.springframework.web.bind.annotation.*; import java.time.LocalDateTime;
@RestControllerAdvice
public class GlobalExceptionHandler {
    @ExceptionHandler(NotFoundException.class)
    public ResponseEntity<ApiError> notFound(NotFoundException e, jakarta.servlet.http.HttpServletRequest req){
        return ResponseEntity.status(404).body(ApiError.builder().status(404).message(e.getMessage()).timestamp(LocalDateTime.now()).path(req.getRequestURI()).build());
    }
    @ExceptionHandler(Exception.class)
    public ResponseEntity<ApiError> generic(Exception e, jakarta.servlet.http.HttpServletRequest req){
        return ResponseEntity.status(500).body(ApiError.builder().status(500).message(e.getMessage()).timestamp(LocalDateTime.now()).path(req.getRequestURI()).build());
    }
}
