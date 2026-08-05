package ru.morzevichka.competition_system.dto.competition.draft;

import lombok.Builder;
import ru.morzevichka.competition_system.model.Competition;

import java.util.List;

@Builder
public record CompetitionDraft(
        CompetitionInfoDraft info,
        List<CompetitionParticipantDraft> participants,
        List<CompetitionJudgeDraft> judges,
        List<CompetitionCriteriaDraft> criteria,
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
