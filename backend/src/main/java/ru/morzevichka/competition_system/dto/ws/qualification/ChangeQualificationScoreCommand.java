package ru.morzevichka.competition_system.dto.ws.qualification;

import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.UUID;
import jakarta.validation.constraints.*;

public record ChangeQualificationScoreCommand(
        @JsonProperty("competition_id")
        @NotNull UUID competitionId,
        @JsonProperty("score_id")
        @NotNull UUID scoreId,
        @NotNull @Min(0) Integer score
) {}
