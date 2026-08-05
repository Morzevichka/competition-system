package ru.morzevichka.competition_system.service.impl;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.morzevichka.competition_system.model.*;
import ru.morzevichka.competition_system.repository.QualificationRepository;
import ru.morzevichka.competition_system.service.CompetitionService;
import ru.morzevichka.competition_system.service.QualificationService;

import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class QualificationServiceImpl implements QualificationService {

    private final QualificationRepository repository;
    private final CompetitionService competitionService;

    @Override
    public List<Qualification> getCompetitionQualifications(UUID id) {
        List<Qualification> qualifications = repository.findAllWithRunsByCompetitionId(id);
        repository.findAllWithScoresByCompetitionId(id);
        return qualifications;
    }

    @Override
    @Transactional(readOnly = true)
    public List<Qualification> getCompetitionQualificationsDetailed(UUID id) {
        Competition competition = competitionService.getById(id);

        List<Qualification> qualifications = repository.findAllWithDetailedRunsByCompetitionId(competition.getId());
        repository.findAllWithDetailedScoresByCompetitionId(competition.getId());

        return qualifications;
    }

    @Override
    @Transactional
    public void createForCompetition(UUID competitionId) {
        Competition competition = competitionService.getCompetitionWithParticipantsAndCriteria(competitionId);

        saveQualifications(competition);
    }

    @Override
    @Transactional
    public void updateForCompetition(UUID competitionId) {
        Competition competition = competitionService.getCompetitionWithParticipantsAndCriteria(competitionId);

        List<Qualification> qualifications = getCompetitionQualifications(competitionId);

        syncQualifications(competition, qualifications);
    }

    private void saveQualifications(Competition competition) {
        List<Qualification> qualifications = new ArrayList<>();

        competition.getParticipants().forEach(participant -> {
            qualifications.add(createQualification(competition, participant));
        });

        repository.saveAll(qualifications);

        log.info("Create {} qualifications with {} criteria in each", qualifications.size(), competition.getCriteria().size());
    }

    private Qualification createQualification(Competition competition, CompetitionParticipant participant) {
        Qualification qualification = Qualification.builder()
                .competition(competition)
                .competitionParticipant(participant)
                .runs(new ArrayList<>())
                .build();

        initRuns(qualification);
        initScores(qualification, competition);

        return qualification;
    }

    private void initRuns(Qualification qualification) {
        qualification.addQualificationRun(createRun(qualification, 1));
        qualification.addQualificationRun(createRun(qualification, 2));
    }

    private void initScores(Qualification qualification, Competition competition) {
        qualification.getRuns().forEach(run -> {
            competition.getCriteria().forEach(criteria -> {
                run.addQualificationScore(createScore(run, criteria));
            });
        });
    }

    private QualificationRun createRun(Qualification qualification, Integer runNumber) {
        return QualificationRun.builder()
                .runNumber(runNumber)
                .qualification(qualification)
                .scores(new ArrayList<>())
                .build();
    }

    private QualificationScore createScore(QualificationRun run, CompetitionCriteria criteria) {
        return QualificationScore.builder()
                .qualificationRun(run)
                .competitionCriteria(criteria)
                .score(0)
                .build();
    }

    private void syncQualifications(Competition competition, List<Qualification> existingQualificaitons) {
        Map<UUID, Qualification> existingMap = existingQualificaitons.stream()
                .collect(Collectors.toMap(
                        qualification -> qualification.getCompetitionParticipant().getId(),
                        Function.identity()
                ));

        List<Qualification> toSave = new ArrayList<>();

        competition.getParticipants().forEach(participant -> {
            Qualification qualification = existingMap.remove(participant.getId());

            if (qualification == null) {
                toSave.add(createQualification(competition, participant));
            } else {
                syncScore(qualification, competition);
                toSave.add(qualification);
            }
        });

        repository.saveAll(toSave);

        repository.deleteAll(existingMap.values());

        log.info("Update {} Qualifications with {} criteria in each, delete {} Qualifications",
                toSave.size(),
                competition.getCriteria().size(),
                existingMap.size()
        );
    }

    private void syncScore(Qualification qualification, Competition competition) {
        Map<UUID, CompetitionCriteria> criteriaMap = competition.getCriteria().stream()
                .collect(Collectors.toMap(CompetitionCriteria::getId, Function.identity()));

        for (QualificationRun run : qualification.getRuns()) {
            Map<UUID, QualificationScore> scoresMap = run.getScores().stream()
                    .collect(Collectors.toMap(
                            score -> score.getCompetitionCriteria().getId(),
                            Function.identity()
                    ));

            criteriaMap.forEach((criteriaId, criteria) -> {
                if (!scoresMap.containsKey(criteriaId)) {
                    run.addQualificationScore(createScore(run, criteria));
                }
            });

            scoresMap.forEach((id, score) -> {
                if (!criteriaMap.containsKey(id)) run.removeQualificationScore(score);
            });
        }
    }
}