package ru.morzevichka.competition_system.dto.ws.qualification;

import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.UUID;
import jakarta.validation.constraints.*;

public record ChangeQualificationParticipantCommand(
        @JsonProperty("competition_id")
        @NotNull UUID competitionId,
        @JsonProperty("qualification_id")
        @NotNull UUID qualificationId,
        @JsonProperty("run_number")
        @NotNull @Min(1) @Max(2) Integer runNumber
) {}
