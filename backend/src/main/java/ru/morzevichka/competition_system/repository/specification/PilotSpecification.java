package ru.morzevichka.competition_system.repository.specification;


import org.springframework.data.jpa.domain.PredicateSpecification;
import ru.morzevichka.competition_system.model.Pilot;

public final class PilotSpecification {

    private PilotSpecification() {}

    public static PredicateSpecification<Pilot> containsFields(String query) {
        return Specifications.<Pilot>containsIgnoreCase("firstName", query)
                .or(Specifications.containsIgnoreCase("lastName", query))
                .or(Specifications.containsIgnoreCase("nickname", query))
                .or(Specifications.containsIgnoreCase("tgUsername", query));
    }
}
