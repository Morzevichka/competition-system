package ru.morzevichka.competition_system.dto.competition.create;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.NotNull;

import java.util.UUID;

public record CreateCompetitionJudgeRequest(
        @JsonProperty("judge_id")
        @NotNull(message = "judge_id не может быть пустым")
        UUID judgeId
) {
}
