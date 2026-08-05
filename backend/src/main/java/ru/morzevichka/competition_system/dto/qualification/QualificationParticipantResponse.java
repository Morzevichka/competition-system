package ru.morzevichka.competition_system.dto.qualification;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Builder;
import ru.morzevichka.competition_system.model.CompetitionParticipant;

import java.util.UUID;

@Builder
public record QualificationParticipantResponse(
        Integer position,
        @JsonProperty("group_number")
        Integer groupNumber,
        @JsonProperty("first_name")
        String firstName,
        @JsonProperty("last_name")
        String lastName
) {
    public static QualificationParticipantResponse fromEntity(CompetitionParticipant e) {
        return QualificationParticipantResponse.builder()
                .position(e.getPosition())
                .groupNumber(e.getGroupNumber())
                .firstName(e.getPilot().getFirstName())
                .lastName(e.getPilot().getLastName())
                .build();
    }
}
