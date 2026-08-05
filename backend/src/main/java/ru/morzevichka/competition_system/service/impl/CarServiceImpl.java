package ru.morzevichka.competition_system.service.impl;

import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.morzevichka.competition_system.dto.car.CreateCarRequest;
import ru.morzevichka.competition_system.dto.car.UpdateCarRequest;
import ru.morzevichka.competition_system.exception.car.CarNotFoundException;
import ru.morzevichka.competition_system.exception.car.CarTitleAlreadyTakenException;
import ru.morzevichka.competition_system.model.Car;
import ru.morzevichka.competition_system.repository.CarRepository;
import ru.morzevichka.competition_system.repository.specification.CarSpecification;
import ru.morzevichka.competition_system.service.CarService;

import java.util.UUID;

@Service
@RequiredArgsConstructor
public class CarServiceImpl implements CarService {

    private final CarRepository carRepository;

    @Override
    public Car getById(UUID id) {
        return carRepository.findById(id)
                .orElseThrow(() -> new CarNotFoundException("Машины не существует"));
    }

    @Override
    public Page<Car> getCars(Pageable pageable, String query) {
        return carRepository.findAll(
                Specification.where(CarSpecification.containsQuery(query)),
                pageable
        );
    }

    @Override
    public Car create(CreateCarRequest body) {
        if (carRepository.existsByName(body.name())) {
            throw new CarTitleAlreadyTakenException("Машина с таким именем уже существует");
        }

        Car car = Car.builder().name(body.name()).build();

        return carRepository.save(car);
    }

    @Override
    @Transactional
    public Car update(UUID id, UpdateCarRequest body) {
        if (carRepository.existsByName(body.name())) {
            throw new CarTitleAlreadyTakenException("Машина с таким именем уже существует");
        }

        Car car = getById(id);
        car.setName(body.name());
        return car;
    }

    @Override
    public void delete(UUID id) {
        carRepository.deleteById(id);
    }
}
