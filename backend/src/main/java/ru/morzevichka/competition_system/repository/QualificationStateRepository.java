package ru.morzevichka.competition_system.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import ru.morzevichka.competition_system.model.QualificationState;

import java.util.Optional;
import java.util.UUID;

public interface QualificationStateRepository extends JpaRepository<QualificationState, UUID> {

    Optional<QualificationState> findByCompetition_Id(UUID competitionId);
}
