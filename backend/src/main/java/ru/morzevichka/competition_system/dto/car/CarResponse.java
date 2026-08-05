package ru.morzevichka.competition_system.dto.car;

import ru.morzevichka.competition_system.model.Car;

import java.util.UUID;

public record CarResponse(
        UUID id,
        String name
) {
    public static CarResponse fromEntity(Car car) {
        return new CarResponse(car.getId(), car.getName());
    }
}
