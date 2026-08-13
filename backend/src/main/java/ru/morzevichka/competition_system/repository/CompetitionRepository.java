package ru.morzevichka.competition_system.repository;

import jakarta.persistence.OrderBy;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import ru.morzevichka.competition_system.model.*;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface CompetitionRepository extends JpaRepository<Competition, UUID>, JpaSpecificationExecutor<Competition> {

    @Query("select c from Competition c " +
            "join fetch c.participants p " +
            "join fetch p.pilot " +
            "where c.id = :id " +
            "order by p.position asc")
    Optional<Competition> findParticipantsWithPilot(@Param("id") UUID id);

    @Query("select c from Competition c " +
            "join fetch c.judges j " +
            "join fetch j.user " +
            "where c.id = :id")
    Optional<Competition> findJudgesWithUser(@Param("id") UUID id);

    @Query("select c from Competition c " +
            "join fetch c.criteria cc " +
            "join fetch cc.criteria cc1 " +
            "where c.id = :id " +
            "order by cc.position asc")
    Optional<Competition> findCriteriaWithCriteria(@Param("id") UUID id);

    @Query("select c from Competition c " +
            "join fetch c.schedule " +
            "where c.id = :id")
    Optional<Competition> findSchedule(@Param("id") UUID id);

    @Query("select c from Competition c " +
            "join fetch c.participants cp " +
            "join fetch cp.pilot cpp " +
            "join fetch cp.car cpc " +
            "where c.id = :id " +
            "order by cp.position asc")
    Optional<Competition> findWithParticipantById(@Param("id") UUID id);

    boolean existsByName(String name);

    List<Competition> findAllByDateBeforeAndStatus(LocalDateTime dateBefore, CompetitionStatus status);
}