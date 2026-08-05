package ru.morzevichka.competition_system.service;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import ru.morzevichka.competition_system.dto.car.CreateCarRequest;
import ru.morzevichka.competition_system.dto.car.UpdateCarRequest;
import ru.morzevichka.competition_system.model.Car;

import java.util.UUID;

public interface CarService {

    Car getById(UUID id);

    Page<Car> getCars(Pageable pageable, String query);

    Car create(CreateCarRequest body);

    Car update(UUID id, UpdateCarRequest body);

    void delete(UUID id);
}
