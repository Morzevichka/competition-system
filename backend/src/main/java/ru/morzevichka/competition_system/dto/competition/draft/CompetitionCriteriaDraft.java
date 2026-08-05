package ru.morzevichka.competition_system.dto.competition.draft;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Builder;
import ru.morzevichka.competition_system.model.CompetitionCriteria;
import ru.morzevichka.competition_system.model.CompetitionJudge;
import ru.morzevichka.competition_system.model.Criteria;

import java.util.UUID;

@Builder
public record CompetitionCriteriaDraft(
        UUID id,
        String name,
        @JsonProperty("max_score")
        Integer maxScore,
        @JsonProperty("criteria_id")
        UUID criteriaId,
        @JsonProperty("judge_id")
        UUID judgeId
) {

    public static CompetitionCriteriaDraft fromEntity(CompetitionCriteria e) {
        return CompetitionCriteriaDraft.builder()
                .id(e.getId())
                .name(e.getCriteria().getName())
                .maxScore(e.getMaxScore())
                .criteriaId(e.getCriteria().getId())
                .judgeId(e.getJudge().getUser().getId())
                .build();
    }
}
