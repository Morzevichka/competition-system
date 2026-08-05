package ru.morzevichka.competition_system.dto.competition.draft;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Builder;
import ru.morzevichka.competition_system.model.CompetitionSchedule;

import java.time.LocalDateTime;
import java.util.UUID;

@Builder
public record CompetitionScheduleDraft(
        UUID id,
        String name,
        @JsonProperty("start_date")
        LocalDateTime startDate,
        @JsonProperty("end_date")
        LocalDateTime endDate
) {

    public static CompetitionScheduleDraft fromEntity(CompetitionSchedule e) {
        return CompetitionScheduleDraft.builder()
                .id(e.getId())
                .name(e.getName())
                .startDate(e.getStartDate())
                .endDate(e.getEndDate())
                .build();
    }
}
