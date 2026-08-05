package ru.morzevichka.competition_system.dto.competition.create;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.NotNull;

import java.util.UUID;

public record CreateCompetitionParticipantRequest(
        @JsonProperty("group_number")
        Integer groupNumber,

        @NotNull
        Integer position,

        @NotNull(message = "game_number не может быть пустым")
        @JsonProperty("game_number")
        Integer gameNumber,

        @JsonProperty("pilot_id")
        @NotNull(message = "pilot_id не может быть пустым")
        UUID pilotId,

        @JsonProperty("car_id")
        @NotNull(message = "car_id не может быть пустым")
        UUID carId
) {}
