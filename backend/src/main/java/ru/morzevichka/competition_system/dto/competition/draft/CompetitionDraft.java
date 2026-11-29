package ru.morzevichka.competition_system.dto.competition.draft;

import lombok.Builder;
import ru.morzevichka.competition_system.model.Competition;

import java.util.List;

@Builder
public record CompetitionDraft(
        @jakarta.validation.Valid @jakarta.validation.constraints.NotNull CompetitionInfoDraft info,
        @jakarta.validation.Valid @jakarta.validation.constraints.NotEmpty List<CompetitionParticipantDraft> participants,
        @jakarta.validation.Valid @jakarta.validation.constraints.NotEmpty List<CompetitionJudgeDraft> judges,
        @jakarta.validation.Valid @jakarta.validation.constraints.NotEmpty List<CompetitionCriteriaDraft> criteria,
        List<CompetitionScheduleDraft> schedule
) {
    public static CompetitionDraft fromEntity(Competition e) {
        return CompetitionDraft.builder()
                .info(CompetitionInfoDraft.fromEntity(e))
                .participants(e.getParticipants().stream()
                        .map(CompetitionParticipantDraft::fromEntity)
                        .toList())
                .judges(e.getJudges().stream()
                        .map(CompetitionJudgeDraft::fromEntity)
                        .toList())
                .criteria(e.getCriteria().stream()
                        .map(CompetitionCriteriaDraft::fromEntity)
                        .toList())
                .schedule(e.getSchedule().stream()
                        .map(CompetitionScheduleDraft::fromEntity)
                        .toList())
                .build();

    }
}
