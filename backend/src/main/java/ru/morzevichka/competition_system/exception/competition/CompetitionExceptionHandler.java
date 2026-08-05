package ru.morzevichka.competition_system.exception.competition;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import ru.morzevichka.competition_system.exception.ErrorResponse;

@ControllerAdvice
public class CompetitionExceptionHandler {

    @ExceptionHandler(CompetitionNotFoundException.class)
    public ResponseEntity<ErrorResponse> notFoundHandler(CompetitionNotFoundException ex) {
        return ErrorResponse.buildResponse(ex, HttpStatus.NOT_FOUND);
    }

    @ExceptionHandler(CompetitionAlreadyExistsException.class)
    public ResponseEntity<ErrorResponse> alreadyExistsHandler(CompetitionAlreadyExistsException ex) {
        return ErrorResponse.buildResponse(ex, HttpStatus.BAD_REQUEST);
    }
}
