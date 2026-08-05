package ru.morzevichka.competition_system.repository.specification;

import org.springframework.data.jpa.domain.PredicateSpecification;
import ru.morzevichka.competition_system.model.Criteria;

public final class CriteriaSpecification {

    private CriteriaSpecification() {}

    public static PredicateSpecification<Criteria> containsQuery(String query) {
        return Specifications.containsIgnoreCase("name", query);
    }
}
