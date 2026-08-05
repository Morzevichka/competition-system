package ru.morzevichka.competition_system.repository;

import jakarta.persistence.OrderBy;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import ru.morzevichka.competition_system.model.Competition;
import ru.morzevichka.competition_system.model.Qualification;
import ru.morzevichka.competition_system.model.QualificationRun;

import java.util.List;
import java.util.UUID;

public interface QualificationRepository extends JpaRepository<Qualification, UUID> {

    @Query("select q from Qualification q " +
            "join fetch q.competitionParticipant cp " +
            "join fetch q.runs r " +
            "where q.competition.id = :id " +
            "order by cp.position asc, r.runNumber asc")
    List<Qualification> findAllWithRunsByCompetitionId(@Param("id") UUID id);

    @Query("select r from QualificationRun r " +
            "join fetch r.scores s " +
            "join fetch s.competitionCriteria cc " +
            "where r.qualification.competition.id = :id " +
            "order by r.qualification.competitionParticipant.position asc, r.runNumber asc")
    List<QualificationRun> findAllWithScoresByCompetitionId(@Param("id") UUID id);

    @Query("select q from Qualification q " +
            "join fetch q.competitionParticipant cp " +
            "join fetch cp.pilot p " +
            "join fetch q.runs r " +
            "where q.competition.id = :id " +
            "order by cp.position asc, r.runNumber asc")
    List<Qualification> findAllWithDetailedRunsByCompetitionId(@Param("id") UUID id);

    @Query("select r from QualificationRun r " +
            "join fetch r.scores s " +
            "join fetch s.competitionCriteria cc " +
            "join fetch cc.criteria c " +
            "where r.qualification.competition.id = :id " +
            "order by r.qualification.competitionParticipant.position asc, r.runNumber asc")
    List<QualificationRun> findAllWithDetailedScoresByCompetitionId(@Param("id") UUID id);
}
