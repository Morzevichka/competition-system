package ru.morzevichka.competition_system.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import ru.morzevichka.competition_system.model.Qualification;
import ru.morzevichka.competition_system.model.QualificationRun;
import ru.morzevichka.competition_system.model.QualificationScore;
import ru.morzevichka.competition_system.model.QualificationState;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface QualificationRepository extends JpaRepository<Qualification, UUID> {

    @Query("select q from Qualification q " +
            "join fetch q.competitionParticipant cp " +
            "join fetch q.runs r " +
            "where q.competition.id = :id " +
            "order by cp.position asc, r.runNumber asc")
    List<Qualification> findAllByCompetitionId(@Param("id") UUID id);

    @Query("select q from Qualification q " +
            "join fetch q.competitionParticipant cp " +
            "join fetch cp.pilot p " +
            "join fetch cp.car c " +
            "join fetch q.runs r " +
            "where q.competition.id = :id " +
            "order by cp.position asc, r.runNumber asc")
    List<Qualification> findAllDetailedByCompetitionId(@Param("id") UUID id);
}
