package ru.morzevichka.competition_system.dto.qualification;

import lombok.Builder;
import ru.morzevichka.competition_system.model.Qualification;

import java.util.List;
import java.util.UUID;

@Builder
public record QualificationResponse(
        UUID id,
        QualificationParticipantResponse participant,
        List<QualificationRunResponse> runs

) {
    public static QualificationResponse fromEntity(Qualification e) {
        return QualificationResponse.builder()
                .id(e.getId())
                .participant(QualificationParticipantResponse.fromEntity(e.getCompetitionParticipant()))
                .runs(e.getRuns().stream().map(QualificationRunResponse::fromEntity).toList())
                .build();
    }
}