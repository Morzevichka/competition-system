package ru.morzevichka.competition_system.dto.competition.draft;

import lombok.Builder;
import ru.morzevichka.competition_system.model.Competition;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.UUID;

@Builder
public record CompetitionInfoDraft(
        UUID id,
        String name,
        LocalDate date,
        LocalTime time
) {

    public static CompetitionInfoDraft fromEntity(Competition e) {
        return CompetitionInfoDraft.builder()
                .id(e.getId())
                .name(e.getName())
                .date(e.getDate().toLocalDate())
                .time(e.getDate().toLocalTime())
                .build();
    }
}
