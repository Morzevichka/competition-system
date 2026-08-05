package ru.morzevichka.competition_system.dto.competition.draft;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Builder;
import ru.morzevichka.competition_system.model.CompetitionParticipant;

import java.util.UUID;

@Builder
public record CompetitionParticipantDraft(
        UUID id,
        @JsonProperty("group_number")
        Integer groupNumber,
        Integer position,
        @JsonProperty("game_number")
        Integer gameNumber,
        String nickname,
        @JsonProperty("first_name")
        String firstName,
        @JsonProperty("last_name")
        String lastName,
        @JsonProperty("tg_username")
        String tgUsername,
        @JsonProperty("pilot_id")
        UUID pilotId,
        @JsonProperty("car_id")
        UUID carId
) {

    public static CompetitionParticipantDraft fromEntity(CompetitionParticipant e) {
        return CompetitionParticipantDraft.builder()
                .id(e.getId())
                .groupNumber(e.getGroupNumber())
                .position(e.getPosition())
                .gameNumber(e.getGameNumber())
                .nickname(e.getPilot().getNickname())
                .firstName(e.getPilot().getFirstName())
                .lastName(e.getPilot().getLastName())
                .tgUsername(e.getPilot().getTgUsername())
                .pilotId(e.getPilot().getId())
                .carId(e.getCar().getId())
                .build();
    }
}
