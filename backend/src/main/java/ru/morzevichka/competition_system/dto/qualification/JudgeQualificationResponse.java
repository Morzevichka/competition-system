package ru.morzevichka.competition_system.dto.qualification;

import lombok.Builder;
import ru.morzevichka.competition_system.dto.competition.participant.CompetitionParticipantResponse;
import ru.morzevichka.competition_system.model.Qualification;

import java.util.List;
import java.util.UUID;

@Builder
public record JudgeQualificationResponse(
        UUID id,
        CompetitionParticipantResponse participant,
        List<JudgeQualificationRunResponse> runs

) {
    public static JudgeQualificationResponse fromEntity(Qualification e) {
        return JudgeQualificationResponse.builder()
                .id(e.getId())
                .participant(CompetitionParticipantResponse.fromEntity(e.getCompetitionParticipant()))
                .runs(e.getRuns().stream().map(JudgeQualificationRunResponse::fromEntity).toList())
                .build();
    }
}
