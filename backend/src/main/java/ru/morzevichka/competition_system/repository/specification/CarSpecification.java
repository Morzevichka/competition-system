package ru.morzevichka.competition_system.repository.specification;

import org.springframework.data.jpa.domain.PredicateSpecification;
import ru.morzevichka.competition_system.model.Car;

public final class CarSpecification {

    private CarSpecification() {}

    public static PredicateSpecification<Car> containsQuery(String query) {
        return Specifications.containsIgnoreCase("name", query);
    }
}
