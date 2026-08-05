package ru.morzevichka.competition_system.dto.criteria;

import jakarta.validation.constraints.NotBlank;
import lombok.Builder;
import ru.morzevichka.competition_system.util.validation.LetterNumberField;

@Builder
public record CreateCriteriaRequest(
        @LetterNumberField
        String name
) {
}
