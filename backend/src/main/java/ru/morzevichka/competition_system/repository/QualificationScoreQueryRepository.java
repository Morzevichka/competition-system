package ru.morzevichka.competition_system.repository;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import ru.morzevichka.competition_system.model.QualificationScore;

import java.util.Optional;
import java.util.UUID;

public interface QualificationScoreQueryRepository extends JpaRepository<QualificationScore, UUID> {

    @EntityGraph(attributePaths = {
            "competitionCriteria"
    })
    Optional<QualificationScore> findWithCriteriaById(UUID id);

    @EntityGraph(attributePaths = {
            "competitionCriteria.judge.user"
    })
    Optional<QualificationScore> findWithCriteriaAndUserById(UUID id);
}
