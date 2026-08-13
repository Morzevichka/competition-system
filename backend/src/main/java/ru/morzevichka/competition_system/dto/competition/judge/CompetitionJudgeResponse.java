package ru.morzevichka.competition_system.dto.competition.judge;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Builder;
import ru.morzevichka.competition_system.model.CompetitionJudge;

import java.util.UUID;

@Builder
public record CompetitionJudgeResponse(
        UUID id,
        @JsonProperty("judge_id")
        UUID judgeId,
        @JsonProperty("first_name")
        String firstName,
        @JsonProperty("last_name")
        String lastName
) {
    public static CompetitionJudgeResponse fromEntity(CompetitionJudge e) {
        return CompetitionJudgeResponse.builder()
                .id(e.getId())
                .judgeId(e.getUser().getId())
                .firstName(e.getUser().getFirstName())
                .lastName(e.getUser().getLastName())
                .build();
    }
}
