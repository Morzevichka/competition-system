package ru.morzevichka.competition_system.service.impl;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.morzevichka.competition_system.dto.competition.create.*;
import ru.morzevichka.competition_system.dto.competition.draft.CompetitionDraft;
import ru.morzevichka.competition_system.exception.competition.CompetitionAlreadyExistsException;
import ru.morzevichka.competition_system.exception.competition.CompetitionNotFoundException;
import ru.morzevichka.competition_system.listener.event.CompetitionCreatedEvent;
import ru.morzevichka.competition_system.listener.event.CompetitionUpdatedEvent;
import ru.morzevichka.competition_system.mapper.CompetitionMapper;
import ru.morzevichka.competition_system.mapper.CompetitionMerger;
import ru.morzevichka.competition_system.model.*;
import ru.morzevichka.competition_system.repository.CompetitionRepository;
import ru.morzevichka.competition_system.repository.specification.CompetitionSpecification;
import ru.morzevichka.competition_system.service.CompetitionService;

import java.time.LocalDateTime;
import java.util.*;

@Slf4j
@Service
@RequiredArgsConstructor
public class CompetitionServiceImpl implements CompetitionService {

    private final CompetitionMapper mapper;
    private final CompetitionMerger merger;

    private final CompetitionRepository repository;

    private final ApplicationEventPublisher publisher;

    @Override
    public Competition getById(UUID id) {
        return repository.findById(id)
                .orElseThrow(() -> new CompetitionNotFoundException("Соревнование не найдено"));
    }

    @Override
    public Page<Competition> getCompetitions(Pageable pageable, String query, CompetitionStatus status) {
        return repository.findAll(
                Specification
                        .where(CompetitionSpecification.containsQuery(query))
                        .and(CompetitionSpecification.hasStatus(status)),
                pageable
        );
    }

    @Override
    public List<CompetitionParticipant> getCompetitionParticipants(UUID id) {
        return repository.findWithParticipantById(id)
                .orElseThrow(() -> new CompetitionNotFoundException("Соревнование не найдено"))
                .getParticipants();
    }

    @Override
    public List<CompetitionCriteria> getCompetitionCriteria(UUID id) {
        return repository.findCriteriaWithCriteria(id)
                .orElseThrow(() -> new CompetitionNotFoundException("Соревнование не найдено"))
                .getCriteria();
    }

    @Override
    public Competition getCompetitionWithParticipantsAndCriteria(UUID id) {
        Competition competition = getById(id);

        repository.findParticipantsWithPilot(id);
        repository.findCriteriaWithCriteria(id);

        return competition;
    }

    @Override
    public Competition getCompetitionDraft(UUID id) {
        Competition competition = getById(id);

        repository.findParticipantsWithPilot(id);
        repository.findJudgesWithUser(id);
        repository.findCriteriaWithCriteria(id);
        repository.findSchedule(id);

        return competition;
    }

    @Override
    @Transactional
    public Competition create(CreateCompetitionRequest body) {
        if (repository.existsByName(body.info().name())) {
            throw new CompetitionAlreadyExistsException("Соревнование уже существует");
        }

        Competition competition = Competition.builder()
                .status(CompetitionStatus.CREATED)
                .build();

        mapper.updateCompetitionInfo(competition, body.info());

        competition.setParticipants(mapper.toParticipants(competition, body.participants()));

        competition.setJudges(mapper.toJudges(competition, body.judges()));

        competition.setCriteria(mapper.toCriteria(competition, body.criteria(), merger.toJudgeMap(competition.getJudges())));

        competition.setSchedule(mapper.toSchedule(competition, body.schedule()));

        competition = repository.save(competition);

        publisher.publishEvent(
                new CompetitionCreatedEvent(competition.getId())
        );

        return competition;
    }

    @Override
    @Transactional
    public Competition update(UUID id, CompetitionDraft body) {
        Competition competition = getCompetitionDraft(id);

        merger.setInfo(competition, body.info());

        merger.mergeParticipants(competition, body.participants());

        merger.mergeJudges(competition, body.judges());

        merger.mergeCriteria(competition, body.criteria(), merger.toJudgeMap(competition.getJudges()));

        merger.mergeSchedule(competition, body.schedule());

        publisher.publishEvent(
                new CompetitionUpdatedEvent(competition.getId())
        );

        return competition;
    }

    @Override
    @Transactional
    public void startCompetition(UUID id) {
        Competition competition = getById(id);

        competition.setStatus(CompetitionStatus.ACTIVE);
    }

    @Override
    @Transactional
    public void endCompetition(UUID id) {
        Competition competition = getById(id);

        competition.setStatus(CompetitionStatus.FINISHED);
    }

    @Override
    public List<Competition> getShouldActiveCompetitions() {
        return repository
                .findAllByDateBeforeAndStatus(
                        LocalDateTime.now(),
                        CompetitionStatus.CREATED
                );
    }

    @Override
    public List<Competition> getShouldFinishedCompetitions() {
        return repository
                .findAllByDateBeforeAndStatus(
                        LocalDateTime.now(),
                        CompetitionStatus.ACTIVE
                );
    }
}