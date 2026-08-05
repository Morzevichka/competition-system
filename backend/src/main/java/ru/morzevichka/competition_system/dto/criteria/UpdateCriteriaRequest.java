package ru.morzevichka.competition_system.dto.criteria;

import ru.morzevichka.competition_system.util.validation.LetterNumberField;

public record UpdateCriteriaRequest(
        @LetterNumberField
        String name
) {
}
