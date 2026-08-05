package ru.morzevichka.competition_system.dto.qualification;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Builder;
import ru.morzevichka.competition_system.model.QualificationRun;

import java.util.List;

@Builder
public record QualificationRunResponse(
        @JsonProperty("run_number")
        Integer runNumber,
        List<QualificationScoreResponse> scores
) {
    public static QualificationRunResponse fromEntity(QualificationRun e) {
        return QualificationRunResponse.builder()
                .runNumber(e.getRunNumber())
                .scores(e.getScores().stream().map(QualificationScoreResponse::fromEntity).toList())
                .build();
    }
}
