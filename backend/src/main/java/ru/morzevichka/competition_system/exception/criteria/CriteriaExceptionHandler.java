package ru.morzevichka.competition_system.exception.criteria;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import ru.morzevichka.competition_system.exception.ErrorResponse;

@ControllerAdvice
public class CriteriaExceptionHandler {

    @ExceptionHandler(CriteriaAlreadyExistsException.class)
    public ResponseEntity<ErrorResponse> alreadyExistsHandler(CriteriaAlreadyExistsException ex) {
        return ErrorResponse.buildResponse(ex, HttpStatus.NOT_FOUND);
    }
}
