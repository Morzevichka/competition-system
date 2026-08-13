package ru.morzevichka.competition_system.dto.qualification_state;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Builder;
import ru.morzevichka.competition_system.model.QualificationState;

import java.util.UUID;

@Builder
public record QualificationStateResponse(
        @JsonProperty("competition_id")
        UUID competitionId,
        @JsonProperty("qualification_id")
        UUID qualificationId,
        @JsonProperty("run_number")
        Integer runNumber
) {

    public static QualificationStateResponse fromEntity(QualificationState e) {
        return QualificationStateResponse.builder()
                .competitionId(e.getCompetition().getId())
                .qualificationId(e.getQualification().getId())
                .runNumber(e.getRunNumber())
                .build();
    }
}
