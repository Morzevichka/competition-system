package ru.morzevichka.competition_system.dto.competition.criteria;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Builder;
import ru.morzevichka.competition_system.model.CompetitionCriteria;

import java.util.UUID;

@Builder
public record CompetitionCriteriaResponse(
        UUID id,
        String name,
        @JsonProperty("max_score")
        Integer maxScore,
        Integer position
) {

    public static CompetitionCriteriaResponse fromEntity(CompetitionCriteria e) {
        return CompetitionCriteriaResponse.builder()
                .id(e.getId())
                .name(e.getCriteria().getName())
                .maxScore(e.getMaxScore())
                .position(e.getPosition())
                .build();
    }
}
