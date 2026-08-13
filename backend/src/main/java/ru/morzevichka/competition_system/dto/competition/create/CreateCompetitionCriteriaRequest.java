package ru.morzevichka.competition_system.dto.competition.create;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.NotNull;

import java.util.UUID;

public record CreateCompetitionCriteriaRequest(
        @JsonProperty("max_score")
        @NotNull(message = "max_score не может быть пустым")
        Integer maxScore,

        @NotNull(message = "position не может быть пустым")
        Integer position,

        @JsonProperty("criteria_id")
        @NotNull(message = "criteria_id не может быть пустым")
        UUID criteriaId,

        @JsonProperty("judge_id")
        @NotNull(message = "judge_id не может быть пустым")
        UUID judgeId
) {
}
