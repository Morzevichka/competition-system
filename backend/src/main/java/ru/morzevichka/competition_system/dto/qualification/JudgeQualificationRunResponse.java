package ru.morzevichka.competition_system.dto.qualification;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Builder;
import ru.morzevichka.competition_system.model.QualificationRun;

import java.util.List;

@Builder
public record JudgeQualificationRunResponse(
        @JsonProperty("run_number")
        Integer runNumber,
        List<JudgeQualificationScoreResponse> scores
) {
    public static JudgeQualificationRunResponse fromEntity(QualificationRun e) {
        return JudgeQualificationRunResponse.builder()
                .runNumber(e.getRunNumber())
                .scores(e.getScores().stream().map(JudgeQualificationScoreResponse::fromEntity).toList())
                .build();
    }
}
