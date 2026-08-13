package ru.morzevichka.competition_system.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import ru.morzevichka.competition_system.model.QualificationRun;

import java.util.List;
import java.util.UUID;

public interface QualificationRunQueryRepository extends JpaRepository<QualificationRun, UUID> {

    @Query("select r from QualificationRun r " +
            "join fetch r.scores s " +
            "join fetch s.competitionCriteria cc " +
            "where r.qualification.competition.id = :id " +
            "order by r.qualification.competitionParticipant.position asc, r.runNumber asc, cc.position asc")
    List<QualificationRun> findAllByCompetitionId(@Param("id") UUID id);

    @Query("select r from QualificationRun r " +
            "join fetch r.scores s " +
            "join fetch s.competitionCriteria cc " +
            "join fetch cc.criteria c " +
            "where r.qualification.competition.id = :id " +
            "order by r.qualification.competitionParticipant.position asc, r.runNumber asc, cc.position asc")
    List<QualificationRun> findAllForPublicByCompetitionId(@Param("id") UUID id);

    @Query("select r from QualificationRun r " +
            "join fetch r.scores s " +
            "join fetch s.competitionCriteria cc " +
            "join fetch cc.judge j " +
            "join fetch j.user u " +
            "join fetch cc.criteria c " +
            "where r.qualification.competition.id = :id " +
            "order by r.qualification.competitionParticipant.position asc, r.runNumber asc, cc.position asc")
    List<QualificationRun> findAllForJudgeByCompetitionId(@Param("id") UUID id);
}
