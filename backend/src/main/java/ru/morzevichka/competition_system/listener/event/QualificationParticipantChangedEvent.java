package ru.morzevichka.competition_system.listener.event;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Builder;

import java.util.UUID;

@Builder
public record QualificationParticipantChangedEvent(
        @JsonProperty("competition_id")
        UUID competitionId,
        @JsonProperty("qualification_id")
        UUID qualificationId,
        @JsonProperty("run_number")
        Integer runNumber
) {}
