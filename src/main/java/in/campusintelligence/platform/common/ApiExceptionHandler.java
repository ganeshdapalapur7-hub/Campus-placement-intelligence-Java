package in.campusintelligence.platform.common;

import jakarta.persistence.EntityNotFoundException;
import org.springframework.http.*;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.*;
import java.time.Instant;import java.util.*;

@RestControllerAdvice
public class ApiExceptionHandler {
 @ExceptionHandler(EntityNotFoundException.class) public ResponseEntity<Map<String,Object>> notFound(Exception ex){return body(HttpStatus.NOT_FOUND,ex.getMessage());}
 @ExceptionHandler(AccessDeniedException.class) public ResponseEntity<Map<String,Object>> forbidden(Exception ex){return body(HttpStatus.FORBIDDEN,"You do not have permission to perform this action.");}
 @ExceptionHandler(BadCredentialsException.class) public ResponseEntity<Map<String,Object>> unauthorized(Exception ex){return body(HttpStatus.UNAUTHORIZED,"Invalid email or password.");}
 @ExceptionHandler(IllegalArgumentException.class) public ResponseEntity<Map<String,Object>> badRequest(Exception ex){return body(HttpStatus.BAD_REQUEST,ex.getMessage());}
 @ExceptionHandler(MethodArgumentNotValidException.class) public ResponseEntity<Map<String,Object>> validation(MethodArgumentNotValidException ex){String message=ex.getBindingResult().getFieldErrors().stream().findFirst().map(e->e.getField()+": "+e.getDefaultMessage()).orElse("Request validation failed.");return body(HttpStatus.BAD_REQUEST,message);}
 private ResponseEntity<Map<String,Object>> body(HttpStatus status,String message){Map<String,Object> m=new LinkedHashMap<>();m.put("timestamp",Instant.now().toString());m.put("status",status.value());m.put("error",status.getReasonPhrase());m.put("message",message);return ResponseEntity.status(status).body(m);}
}
