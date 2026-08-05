package ru.morzevichka.competition_system.exception;

public record ValidationError(
        String field,
        String message
) {}
