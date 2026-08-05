package ru.morzevichka.competition_system.dto.competition.create;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import ru.morzevichka.competition_system.model.Competition;
import ru.morzevichka.competition_system.util.validation.LetterNumberField;

import java.time.LocalDateTime;

public record CreateCompetitionInfoRequest(
        @NotBlank(message = "Название не может быть пустым")
        @LetterNumberField
        String name,
        @NotNull(message = "Дата не может быть пустая")
        LocalDateTime date
) {}
