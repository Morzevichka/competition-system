package ru.morzevichka.competition_system.dto.competition.create;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;

import java.util.List;

public record CreateCompetitionRequest(
        @Valid @NotNull CreateCompetitionInfoRequest info,

        @NotEmpty(message = "Для создания нужен минимум один участник")
        @Valid List<CreateCompetitionParticipantRequest> participants,

        @NotEmpty(message = "Для создания нужен минимум один судья")
        @Valid List<CreateCompetitionJudgeRequest> judges,

        @NotEmpty(message = "Для создания нужен минимум один критерий")
        @Valid List<CreateCompetitionCriteriaRequest> criteria,

//        @NotEmpty(message = "Для создания нужен минимум одно расписание")
        @Valid List<CreateCompetitionScheduleRequest> schedule
) {}
