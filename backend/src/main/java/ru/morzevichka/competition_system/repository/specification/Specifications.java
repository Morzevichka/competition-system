package ru.morzevichka.competition_system.repository.specification;


import org.springframework.data.jpa.domain.PredicateSpecification;

public final class Specifications {

    private Specifications() {}

    public static <T> PredicateSpecification<T> equals(String field, Object target) {
        return (root, builder) -> {
            if (target == null) {
                return null;
            }

            return builder.equal(root.get(field), target);
        };
    }

    public static <T> PredicateSpecification<T> containsIgnoreCase(String field, String target) {
        return (root, builder) -> {
            if (target == null || target.isBlank()) {
                return null;
            }

            return builder.like(builder.lower(root.get(field)), "%" + target.toLowerCase() + "%");
        };
    }
}