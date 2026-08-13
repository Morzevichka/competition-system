package ru.morzevichka.competition_system.dto.ws.qualification;

import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.UUID;

public record ChangeQualificationScoreCommand(
        @JsonProperty("competition_id")
        UUID competitionId,
        @JsonProperty("score_id")
        UUID scoreId,
        Integer score
) {}
