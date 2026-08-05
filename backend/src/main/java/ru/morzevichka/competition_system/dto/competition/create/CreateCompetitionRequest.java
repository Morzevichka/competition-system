package ru.morzevichka.competition_system.dto.competition.create;

import jakarta.validation.constraints.NotEmpty;

import java.util.List;

public record CreateCompetitionRequest(
        CreateCompetitionInfoRequest info,

        @NotEmpty(message = "Для создания нужен минимум один участник")
        List<CreateCompetitionParticipantRequest> participants,

        @NotEmpty(message = "Для создания нужен минимум один судья")
        List<CreateCompetitionJudgeRequest> judges,

        @NotEmpty(message = "Для создания нужен минимум один критерий")
        List<CreateCompetitionCriteriaRequest> criteria,

//        @NotEmpty(message = "Для создания нужен минимум одно расписание")
        List<CreateCompetitionScheduleRequest> schedule
) {}
