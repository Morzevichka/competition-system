package ru.morzevichka.competition_system.dto.competition.participant;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Builder;
import ru.morzevichka.competition_system.model.CompetitionParticipant;

import java.util.List;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

@Builder
public record CompetitionParticipantResponse(
        UUID id,

        @JsonProperty("group_number")
        Integer groupNumber,

        Integer position,

        @JsonProperty("game_number")
        Integer gameNumber,

        @JsonProperty("first_name")
        String firstName,

        @JsonProperty("last_name")
        String lastName,

        @JsonProperty("tg_username")
        String tgUsername,

        String car
) {

    public static CompetitionParticipantResponse fromEntity(CompetitionParticipant e) {
        return CompetitionParticipantResponse.builder()
                .id(e.getId())
                .groupNumber(e.getGroupNumber())
                .gameNumber(e.getGameNumber())
                .position(e.getPosition())
                .firstName(e.getPilot().getFirstName())
                .lastName(e.getPilot().getLastName())
                .tgUsername(e.getPilot().getTgUsername())
                .car(e.getCar().getName())
                .build();
    }
}
