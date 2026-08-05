package ru.morzevichka.competition_system.mapper;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import ru.morzevichka.competition_system.dto.competition.create.*;
import ru.morzevichka.competition_system.model.*;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

@Component
public class CompetitionMapper {

    @PersistenceContext
    private EntityManager entityManager;

    public void updateCompetitionInfo(
            Competition competition,
            CreateCompetitionInfoRequest info
    ) {
        competition.setName(info.name());
        competition.setDate(info.date());
    }

    public List<CompetitionParticipant> toParticipants(
            Competition competition,
            List<CreateCompetitionParticipantRequest> dto
    ) {
        return dto.stream()
                .map(participant ->
                        CompetitionParticipant.builder()
                                .groupNumber(participant.groupNumber())
                                .gameNumber(participant.gameNumber())
                                .position(participant.position())
                                .competition(competition)
                                .pilot(entityManager.getReference(Pilot.class, participant.pilotId()))
                                .car(entityManager.getReference(Car.class, participant.carId()))
                                .build())
                .toList();
    }

    public List<CompetitionJudge> toJudges(
            Competition competition,
            List<CreateCompetitionJudgeRequest> dto
    ) {
        return dto.stream()
                .map(judge ->
                        CompetitionJudge.builder()
                                .competition(competition)
                                .user(entityManager.getReference(User.class, judge.judgeId()))
                                .build())
                .toList();
    }

    public List<CompetitionCriteria> toCriteria(
            Competition competition,
            List<CreateCompetitionCriteriaRequest> dto,
            Map<UUID, CompetitionJudge> judgeMap
    ) {
        return dto.stream()
                .map(criteria ->
                        CompetitionCriteria.builder()
                                .maxScore(criteria.maxScore())
                                .competition(competition)
                                .criteria(entityManager.getReference(Criteria.class, criteria.criteriaId()))
                                .judge(judgeMap.get(criteria.judgeId()))
                                .build())
                .toList();
    }

    public List<CompetitionSchedule> toSchedule(
            Competition competition,
            List<CreateCompetitionScheduleRequest> dto
    ) {
        return dto.stream()
                .map(schedule ->
                        CompetitionSchedule.builder()
                                .name(schedule.name())
                                .competition(competition)
                                .startDate(schedule.startDate())
                                .endDate(schedule.endDate())
                                .build())
                .toList();
    }
}
