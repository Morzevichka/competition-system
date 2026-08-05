package ru.morzevichka.competition_system.repository.specification;

import org.springframework.data.jpa.domain.PredicateSpecification;
import ru.morzevichka.competition_system.model.Competition;
import ru.morzevichka.competition_system.model.CompetitionStatus;

public final class CompetitionSpecification {

    private CompetitionSpecification() {}

    public static PredicateSpecification<Competition> hasStatus(CompetitionStatus status) {
        return Specifications.equals("status", status);
    }

    public static PredicateSpecification<Competition> containsQuery(String query) {
        return Specifications.containsIgnoreCase("name", query);
    }
}
