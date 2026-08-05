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
            "join fetch cc.criteria " +
            "where c.id = :id")
    Optional<Competition> findCriteriaWithCriteria(@Param("id") UUID id);

    @Query("select c from Competition c " +
            "join fetch c.schedule " +
            "where c.id = :id")
    Optional<Competition> findSchedule(@Param("id") UUID id);

    @EntityGraph(attributePaths = {
            "participants.pilot",
            "participants.car"
    })
    @OrderBy("position ASC")
    Optional<Competition> findWithParticipantById(UUID id);

    @EntityGraph(attributePaths = {"criteria.criteria"})
    Optional<Competition> findWithCriteriaById(UUID id);

    boolean existsByName(String name);

    List<Competition> findAllByDateBeforeAndStatus(LocalDateTime dateBefore, CompetitionStatus status);
}