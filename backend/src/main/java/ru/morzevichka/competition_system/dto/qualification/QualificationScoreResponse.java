package ru.morzevichka.competition_system.dto.qualification;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Builder;
import ru.morzevichka.competition_system.model.QualificationScore;

import java.util.UUID;

@Builder
public record QualificationScoreResponse(
        String name,
        @JsonProperty("max_score")
        Integer maxScore,
        Integer score
) {

    public static QualificationScoreResponse fromEntity(QualificationScore e) {
        return QualificationScoreResponse.builder()
                .name(e.getCompetitionCriteria().getCriteria().getName())
                .maxScore(e.getCompetitionCriteria().getMaxScore())
                .score(e.getScore())
                .build();
    }
}
