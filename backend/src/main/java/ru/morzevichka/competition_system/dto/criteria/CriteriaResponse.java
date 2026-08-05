package ru.morzevichka.competition_system.dto.criteria;

import lombok.Builder;
import ru.morzevichka.competition_system.model.Criteria;

import java.util.UUID;

@Builder
public record CriteriaResponse(
        UUID id,
        String name
) {

    public static CriteriaResponse fromEntity(Criteria e) {
        return CriteriaResponse.builder()
                .id(e.getId())
                .name(e.getName())
                .build();
    }
}
