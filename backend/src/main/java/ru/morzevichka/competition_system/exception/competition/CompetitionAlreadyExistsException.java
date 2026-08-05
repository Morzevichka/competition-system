package ru.morzevichka.competition_system.exception.competition;

public class CompetitionAlreadyExistsException extends CompetitionException {
    public CompetitionAlreadyExistsException(String message) {
        super(message);
    }
}
