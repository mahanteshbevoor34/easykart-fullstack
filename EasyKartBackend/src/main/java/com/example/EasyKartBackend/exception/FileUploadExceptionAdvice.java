package com.example.EasyKartBackend.exception;
import io.swagger.v3.oas.annotations.Hidden;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MaxUploadSizeExceededException;
/**
 * Handles file upload-related exceptions globally.
 */
@RestControllerAdvice
@Hidden
public class FileUploadExceptionAdvice {
    @ExceptionHandler(MaxUploadSizeExceededException.class)
    public ResponseEntity<String> handleMaxSize(MaxUploadSizeExceededException ex) {
        return ResponseEntity
                .badRequest()
                .body("File too large! Maximum allowed size is 10MB.");
    }
}