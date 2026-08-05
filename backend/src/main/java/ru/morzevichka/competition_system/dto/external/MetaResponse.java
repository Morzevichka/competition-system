package ru.morzevichka.competition_system.dto.external;

import java.util.List;

public record MetaResponse<T extends Enum<T>>(
        List<T> items
) {

    public static <T extends Enum<T>> MetaResponse<T> of(T[] values) {
        return new MetaResponse<T>(List.of(values));
    }
}
