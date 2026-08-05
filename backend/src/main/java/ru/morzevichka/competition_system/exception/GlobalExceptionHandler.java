package ru.morzevichka.competition_system.exception;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErrorValidationResponse> validationError(
            MethodArgumentNotValidException ex
    ) {
        return ErrorValidationResponse.buildResponse(ex);
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorResponse> globalErrorValidation(Exception ex) {
        return ErrorResponse.buildResponse(new RuntimeException(ex.getMessage()), HttpStatus.INTERNAL_SERVER_ERROR);
    }
}
