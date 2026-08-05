package ru.morzevichka.competition_system.dto.competition;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Builder;
import ru.morzevichka.competition_system.model.Competition;
import ru.morzevichka.competition_system.model.CompetitionStatus;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Set;
import java.util.UUID;

@Builder
@JsonInclude(JsonInclude.Include.NON_NULL)
public record CompetitionResponse(
        UUID id,
        String name,
        String slug,
        LocalDateTime date,
        CompetitionStatus status
) {

    public static CompetitionResponse fromEntity(Competition e) {
        return CompetitionResponse.builder()
                .id(e.getId())
                .name(e.getName())
                .slug(e.getSlug())
                .date(e.getDate())
                .status(e.getStatus())
                .build();
    }
}

