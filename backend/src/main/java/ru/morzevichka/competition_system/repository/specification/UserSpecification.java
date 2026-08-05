package ru.morzevichka.competition_system.repository.specification;

import org.springframework.data.jpa.domain.PredicateSpecification;
import ru.morzevichka.competition_system.model.User;

public final class UserSpecification {

    private UserSpecification() {}

    public static PredicateSpecification<User> containsFields(String query) {
        return Specifications.<User>containsIgnoreCase("email", query)
                .or(Specifications.containsIgnoreCase("login", query))
                .or(Specifications.containsIgnoreCase("firstName", query))
                .or(Specifications.containsIgnoreCase("lastName", query))
                .or(Specifications.containsIgnoreCase("role", query));
    }
}
