package com.syncspace.exception;
import com.syncspace.dto.ApiResponse;
import org.springframework.http.*;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.web.bind.annotation.*;
import org.slf4j.Logger; import org.slf4j.LoggerFactory;
@RestControllerAdvice
public class GlobalExceptionHandler {
 private static final Logger log=LoggerFactory.getLogger(GlobalExceptionHandler.class);
 @ExceptionHandler(ApiException.class) ResponseEntity<ApiResponse<Void>> api(ApiException e){return ResponseEntity.status(e.getStatus()).body(ApiResponse.error(e.getMessage()));}
 @ExceptionHandler(MethodArgumentNotValidException.class) ResponseEntity<ApiResponse<Void>> validation(MethodArgumentNotValidException e){String msg=e.getBindingResult().getFieldErrors().stream().findFirst().map(x->x.getField()+": "+x.getDefaultMessage()).orElse("Validation failed");return ResponseEntity.badRequest().body(ApiResponse.error(msg));}
 @ExceptionHandler(HttpMessageNotReadableException.class) ResponseEntity<ApiResponse<Void>> unreadable(HttpMessageNotReadableException e){return ResponseEntity.badRequest().body(ApiResponse.error("Request body is invalid"));}
 @ExceptionHandler(AccessDeniedException.class) ResponseEntity<ApiResponse<Void>> denied(AccessDeniedException e){return ResponseEntity.status(HttpStatus.FORBIDDEN).body(ApiResponse.error("Access denied"));}
 @ExceptionHandler(Exception.class) ResponseEntity<ApiResponse<Void>> generic(Exception e){log.error("Unhandled request error",e);return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(ApiResponse.error("An unexpected error occurred"));}
}
