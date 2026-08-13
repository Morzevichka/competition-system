package ru.morzevichka.competition_system.dto.qualification;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Builder;
import ru.morzevichka.competition_system.dto.competition.judge.CompetitionJudgeResponse;
import ru.morzevichka.competition_system.model.QualificationScore;

import java.util.UUID;

@Builder
public record JudgeQualificationScoreResponse(
        UUID id,
        String name,
        @JsonProperty("max_score")
        Integer maxScore,
        Integer position,
        Integer score,
        CompetitionJudgeResponse judge
) {

    public static JudgeQualificationScoreResponse fromEntity(QualificationScore e) {
        return JudgeQualificationScoreResponse.builder()
                .id(e.getId())
                .name(e.getCompetitionCriteria().getCriteria().getName())
                .maxScore(e.getCompetitionCriteria().getMaxScore())
                .position(e.getCompetitionCriteria().getPosition())
                .score(e.getScore())
                .judge(CompetitionJudgeResponse.fromEntity(e.getCompetitionCriteria().getJudge()))
                .build();
    }
}
