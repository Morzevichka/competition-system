package ru.morzevichka.competition_system.listener.event;

import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.UUID;

public record QualificationScoreChangedEvent(
        @JsonProperty("competition_id")
        UUID competitionId,
        @JsonProperty("score_id")
        UUID scoreId,
        Integer score
) {}
