package ru.morzevichka.competition_system.mapper;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import ru.morzevichka.competition_system.dto.competition.draft.*;
import ru.morzevichka.competition_system.model.*;

import java.time.LocalDateTime;
import java.util.*;
import java.util.function.BiConsumer;
import java.util.function.Function;
import java.util.function.Supplier;
import java.util.stream.Collectors;

@Component
@RequiredArgsConstructor
public class CompetitionMerger {

    @PersistenceContext
    private EntityManager entityManager;

    public void setInfo(Competition competition, CompetitionInfoDraft info) {
        competition.setName(info.name());
        competition.setDate(LocalDateTime.of(info.date(), info.time()));
    }

    public void mergeParticipants(
            Competition competition,
            List<CompetitionParticipantDraft> drafts
    ) {

        Supplier<CompetitionParticipant> creator = () -> {
            CompetitionParticipant participant = new CompetitionParticipant();
            participant.setCompetition(competition);
            return participant;
        };

        BiConsumer<CompetitionParticipant, CompetitionParticipantDraft> updater = (participant, dto) -> {
            participant.setGroupNumber(dto.groupNumber());
            participant.setGameNumber(dto.gameNumber());
            participant.setPosition(dto.position());
            participant.setPilot(entityManager.getReference(Pilot.class, dto.pilotId()));
            participant.setCar(entityManager.getReference(Car.class, dto.carId()));
        };

        merge(
                competition.getParticipants(),
                drafts,
                CompetitionParticipant::getId,
                CompetitionParticipantDraft::id,
                creator,
                updater
        );
    }

    public void mergeJudges(
            Competition competition,
            List<CompetitionJudgeDraft> drafts
    ) {
        Supplier<CompetitionJudge> creator = () -> {
            CompetitionJudge judge = new CompetitionJudge();
            judge.setCompetition(competition);
            return judge;
        };

        BiConsumer<CompetitionJudge, CompetitionJudgeDraft> updater = (judge, dto) -> {
            judge.setUser(entityManager.getReference(User.class, dto.judgeId()));
        };

        merge(
                competition.getJudges(),
                drafts,
                CompetitionJudge::getId,
                CompetitionJudgeDraft::id,
                creator,
                updater
        );
    }

    public void mergeCriteria(
            Competition competition,
            List<CompetitionCriteriaDraft> drafts,
            Map<UUID, CompetitionJudge> judgeMap
    ) {
        Supplier<CompetitionCriteria> creator = () -> {
            CompetitionCriteria criteria = new CompetitionCriteria();
            criteria.setCompetition(competition);
            return criteria;
        };

        BiConsumer<CompetitionCriteria, CompetitionCriteriaDraft> updater = (criteria, dto) -> {
            criteria.setJudge(judgeMap.get(dto.judgeId()));
            criteria.setPosition(dto.position());
            criteria.setMaxScore(dto.maxScore());
            criteria.setCriteria(entityManager.getReference(Criteria.class, dto.criteriaId()));
        };

        merge(
                competition.getCriteria(),
                drafts,
                CompetitionCriteria::getId,
                CompetitionCriteriaDraft::id,
                creator,
                updater
        );
    }

    public void mergeSchedule(
            Competition competition,
            List<CompetitionScheduleDraft> drafts
    ) {
        Supplier<CompetitionSchedule> creator = () -> {
            CompetitionSchedule schedule = new CompetitionSchedule();
            schedule.setCompetition(competition);
            return schedule;
        };

        BiConsumer<CompetitionSchedule, CompetitionScheduleDraft> updater = (schedule, dto) -> {
            schedule.setName(dto.name());
            schedule.setStartDate(dto.startDate());
            schedule.setEndDate(dto.endDate());
        };

        merge(
                competition.getSchedule(),
                drafts == null ? List.of() : drafts,
                CompetitionSchedule::getId,
                CompetitionScheduleDraft::id,
                creator,
                updater
        );
    }

    public Map<UUID, CompetitionJudge> toJudgeMap(List<CompetitionJudge> set) {
        return toMap(set, judge -> judge.getUser().getId());
    }

    private <T, ID> Map<ID, T> toMap(Collection<T> set, Function<T, ID> getId) {
        return set.stream().collect(Collectors.toMap(
                getId,
                Function.identity()
        ));
    }

    private <ID, DTO, ENTITY> void merge(
            Collection<ENTITY> existing,
            Collection<DTO> incoming,
            Function<ENTITY, ID> entityId,
            Function<DTO, ID> dtoId,
            Supplier<ENTITY> creator,
            BiConsumer<ENTITY, DTO> updater
    ) {
        Map<ID, ENTITY> existingMap = existing.stream()
                .collect(Collectors.toMap(entityId, Function.identity()));

        Set<ID> incomingIds = new HashSet<>();

        for (DTO dto : incoming) {

            ID id = dtoId.apply(dto);

            ENTITY entity;

            if (id == null) {
                entity = creator.get();
                existing.add(entity);
            } else {
                incomingIds.add(id);
                entity = existingMap.get(id);

                if (entity == null) {
                    throw new IllegalArgumentException("ENTITY not found: " + id);
                }
            }
            updater.accept(entity, dto);
        }

        existing.removeIf(entity -> {
            ID id = entityId.apply(entity);
            return id != null && !incomingIds.contains(id);
        });
    }
}