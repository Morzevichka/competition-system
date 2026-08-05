package ru.morzevichka.competition_system.dto.competition.draft;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Builder;
import ru.morzevichka.competition_system.model.CompetitionJudge;

import java.util.UUID;

@Builder
public record CompetitionJudgeDraft(
        UUID id,
        String email,
        @JsonProperty("first_name")
        String firstName,
        @JsonProperty("last_name")
        String lastName,
        @JsonProperty("judge_id")
        UUID judgeId
) {

    public static CompetitionJudgeDraft fromEntity(CompetitionJudge e) {
        return CompetitionJudgeDraft.builder()
                .id(e.getId())
                .email(e.getUser().getEmail())
                .firstName(e.getUser().getFirstName())
                .lastName(e.getUser().getLastName())
                .judgeId(e.getUser().getId())
                .build();
    }
}
