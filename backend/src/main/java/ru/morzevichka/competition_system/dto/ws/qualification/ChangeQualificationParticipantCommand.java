package ru.morzevichka.competition_system.dto.ws.qualification;

import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.UUID;

public record ChangeQualificationParticipantCommand(
        @JsonProperty("competition_id")
        UUID competitionId,
        @JsonProperty("qualification_id")
        UUID qualificationId,
        @JsonProperty("run_number")
        Integer runNumber
) {}
