package ru.morzevichka.competition_system.service.impl;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.morzevichka.competition_system.dto.ws.qualification.ChangeQualificationParticipantCommand;
import ru.morzevichka.competition_system.dto.ws.qualification.ChangeQualificationScoreCommand;
import ru.morzevichka.competition_system.exception.qualification.QualificationNotFoundException;
import ru.morzevichka.competition_system.exception.qualification.QualificationScoreNotValidException;
import ru.morzevichka.competition_system.listener.event.QualificationScoreChangedEvent;
import ru.morzevichka.competition_system.exception.qualification.QualificationScoreNotFoundException;
import ru.morzevichka.competition_system.model.*;
import ru.morzevichka.competition_system.repository.QualificationRepository;
import ru.morzevichka.competition_system.repository.QualificationRunQueryRepository;
import ru.morzevichka.competition_system.repository.QualificationScoreQueryRepository;
import ru.morzevichka.competition_system.security.Authentications;
import ru.morzevichka.competition_system.service.CompetitionService;
import ru.morzevichka.competition_system.service.QualificationService;

import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class QualificationServiceImpl implements QualificationService {

    private final QualificationRepository qualificationRepository;
    private final ru.morzevichka.competition_system.repository.QualificationStateRepository qualificationStateRepository;
    private final QualificationScoreQueryRepository qualificationScoreQueryRepository;
    private final QualificationRunQueryRepository qualificationRunQueryRepository;

    private final CompetitionService competitionService;
    private final ApplicationEventPublisher publisher;

    @Override
    public Qualification getById(UUID qualificationId) {
        return qualificationRepository.findById(qualificationId)
                .orElseThrow(() -> new QualificationNotFoundException("Квалификация не найдена"));
    }

    @Override
    public List<Qualification> getCompetitionQualifications(UUID id) {
        List<Qualification> qualifications = qualificationRepository.findAllByCompetitionId(id);
        qualificationRunQueryRepository.findAllByCompetitionId(id);
        return qualifications;
    }

    @Override
    @Transactional(readOnly = true)
    public List<Qualification> getCompetitionQualificationsPublic(UUID id) {
        Competition competition = competitionService.getById(id);

        List<Qualification> qualifications = qualificationRepository.findAllDetailedByCompetitionId(competition.getId());
        qualificationRunQueryRepository.findAllForPublicByCompetitionId(competition.getId());

        return qualifications;
    }

    @Override
    @Transactional(readOnly = true)
    public List<Qualification> getCompetitionQualificationsJudge(UUID id) {
        Competition competition = competitionService.getById(id);

        List<Qualification> qualifications = qualificationRepository.findAllDetailedByCompetitionId(competition.getId());
        qualificationRunQueryRepository.findAllForJudgeByCompetitionId(competition.getId());

        return qualifications;
    }

    @Override
    @Transactional
    public List<Qualification> createForCompetition(UUID competitionId) {
        Competition competition = competitionService.getCompetitionWithParticipantsAndCriteria(competitionId);

        return saveQualifications(competition);
    }

    @Override
    @Transactional
    public void updateForCompetition(UUID competitionId) {
        Competition competition = competitionService.getCompetitionWithParticipantsAndCriteria(competitionId);

        List<Qualification> qualifications = getCompetitionQualifications(competitionId);

        syncQualifications(competition, qualifications);
    }

    @Override
    @Transactional
    public void adminChangeQualificationScore(ChangeQualificationScoreCommand command) {
        QualificationScore score = getQualificationScoreById(command.scoreId());

        validateCompetition(score, command.competitionId());
        changeScore(score, command.score());

        publisher.publishEvent(new QualificationScoreChangedEvent(
                score.getQualificationRun().getQualification().getCompetition().getId(),
                score.getId(),
                score.getScore()
        ));
    }

    @Override
    @Transactional
    public void judgeChangeQualificationScore(ChangeQualificationScoreCommand command, Authentication authentication) {
        QualificationScore score = getQualificationScoreForJudgeById(command.scoreId());

        if (Authentications.hasAuthority(authentication, UserRole.JUDGE.name())) {
            if (score.getQualificationRun().getQualification().getCompetition().getStatus() != CompetitionStatus.ACTIVE) {
                throw new AccessDeniedException("Судейство доступно только для активного соревнования");
            }
            UUID judgeId = (UUID) authentication.getPrincipal();

            if (!score.getCompetitionCriteria().getJudge().getUser().getId().equals(judgeId)) {
                throw new AccessDeniedException("Judge can't edit this score");
            }
        }

        validateCompetition(score, command.competitionId());
        changeScore(score, command.score());

        publisher.publishEvent(new QualificationScoreChangedEvent(
                score.getQualificationRun().getQualification().getCompetition().getId(),
                score.getId(),
                score.getScore()
        ));
    }

    private void validateCompetition(QualificationScore score, UUID competitionId) {
        if (!score.getQualificationRun().getQualification().getCompetition().getId().equals(competitionId)) {
            throw new QualificationScoreNotValidException("Оценка принадлежит другому соревнованию");
        }
    }

    private void changeScore(QualificationScore score, Integer value) {
        if (value == null || value < 0) {
            throw new QualificationScoreNotValidException("Оценка должна быть целым неотрицательным числом");
        }
        if (score.getCompetitionCriteria().getMaxScore().compareTo(value) < 0) {
            throw new QualificationScoreNotValidException("Score more than max score");
        }

        score.setScore(value);
    }

    private QualificationScore getQualificationScoreById(UUID id) {
        return qualificationScoreQueryRepository.findWithCriteriaById(id)
                .orElseThrow(() -> new QualificationScoreNotFoundException("Score not found"));
    }

    private QualificationScore getQualificationScoreForJudgeById(UUID id) {
        return qualificationScoreQueryRepository.findWithCriteriaAndUserById(id)
                .orElseThrow(() -> new QualificationScoreNotFoundException("Score not found"));
    }

    private List<Qualification> saveQualifications(Competition competition) {
        List<Qualification> qualifications = new ArrayList<>();

        competition.getParticipants().forEach(participant -> {
            qualifications.add(createQualification(competition, participant));
        });

        List<Qualification> saved = qualificationRepository.saveAll(qualifications);

        log.info("Create {} qualifications with {} criteria in each", saved.size(), competition.getCriteria().size());

        return saved;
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

    private QualificationState createState(Qualification qualification) {
        return QualificationState.builder()
                .qualification(qualification)
                .runNumber(1)
                .build();
    }

    private void syncQualifications(Competition competition, List<Qualification> existingQualifications) {
        Map<UUID, Qualification> existingMap = existingQualifications.stream()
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

        qualificationRepository.saveAll(toSave);

        qualificationRepository.deleteAll(existingMap.values());
        qualificationRepository.flush();
        // ON DELETE CASCADE removes the state if its current participant was removed.
        if (qualificationStateRepository.findByCompetition_Id(competition.getId()).isEmpty()) {
            Qualification first = toSave.stream().min(Comparator.comparing(
                    q -> q.getCompetitionParticipant().getPosition())).orElseThrow();
            qualificationStateRepository.save(QualificationState.builder()
                    .competition(competition).qualification(first).runNumber(1).build());
        }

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