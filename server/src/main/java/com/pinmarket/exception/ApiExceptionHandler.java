package com.pinmarket.exception;
import java.util.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;import org.springframework.dao.DataIntegrityViolationException;import org.springframework.http.*;import org.springframework.security.access.AccessDeniedException;import org.springframework.web.bind.MethodArgumentNotValidException;import org.springframework.http.converter.HttpMessageNotReadableException;import org.springframework.web.bind.annotation.*;
@RestControllerAdvice public class ApiExceptionHandler {
 private static final Logger log = LoggerFactory.getLogger(ApiExceptionHandler.class);
 @ExceptionHandler(NoSuchElementException.class) ResponseEntity<?> missing(RuntimeException e){return ResponseEntity.status(404).body(Map.of("error",e.getMessage()));}
 @ExceptionHandler(IllegalArgumentException.class) ResponseEntity<?> bad(IllegalArgumentException e){return ResponseEntity.badRequest().body(Map.of("error",e.getMessage()));}
 @ExceptionHandler(AccessDeniedException.class) ResponseEntity<?> denied(AccessDeniedException e){return ResponseEntity.status(403).body(Map.of("error",e.getMessage()));}
 @ExceptionHandler(org.springframework.security.core.AuthenticationException.class) ResponseEntity<?> unauthorized(){return ResponseEntity.status(401).body(Map.of("error","Invalid email or password"));}
 @ExceptionHandler(MethodArgumentNotValidException.class) ResponseEntity<?> invalid(MethodArgumentNotValidException e){String message=e.getBindingResult().getFieldErrors().stream().findFirst().map(f->f.getField()+" "+f.getDefaultMessage()).orElse("Invalid request");return ResponseEntity.badRequest().body(Map.of("error",message));}
 @ExceptionHandler(DataIntegrityViolationException.class) ResponseEntity<?> conflict(){return ResponseEntity.status(409).body(Map.of("error","Email or record already exists"));}
 @ExceptionHandler(com.pinmarket.exception.StoryLimitExceededException.class)
 ResponseEntity<?> storyLimit(com.pinmarket.exception.StoryLimitExceededException e){
  return ResponseEntity.status(409).body(Map.of("error",e.getMessage()));
 }
 @ExceptionHandler(HttpMessageNotReadableException.class)
 ResponseEntity<?> unreadable(HttpMessageNotReadableException e){
  return ResponseEntity.badRequest().body(Map.of("error","Invalid request body"));
 }
 @ExceptionHandler(Exception.class)
 ResponseEntity<?> internal(Exception e){
  log.error("Unhandled API exception", e);
  return ResponseEntity.status(500).body(Map.of("error","Internal server error"));
 }
}
