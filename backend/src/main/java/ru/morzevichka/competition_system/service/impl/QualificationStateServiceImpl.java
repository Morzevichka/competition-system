package ru.morzevichka.competition_system.service.impl;

import lombok.RequiredArgsConstructor;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.morzevichka.competition_system.dto.ws.qualification.ChangeQualificationParticipantCommand;
import ru.morzevichka.competition_system.exception.qualification_state.QualificationStateNotFoundException;
import ru.morzevichka.competition_system.listener.event.QualificationParticipantChangedEvent;
import ru.morzevichka.competition_system.model.Competition;
import ru.morzevichka.competition_system.model.Qualification;
import ru.morzevichka.competition_system.model.QualificationState;
import ru.morzevichka.competition_system.repository.CompetitionRepository;
import ru.morzevichka.competition_system.repository.QualificationStateRepository;
import ru.morzevichka.competition_system.service.QualificationService;
import ru.morzevichka.competition_system.service.QualificationStateService;

import java.util.UUID;

@Service
@RequiredArgsConstructor
public class QualificationStateServiceImpl implements QualificationStateService {

    private final ApplicationEventPublisher publisher;
    private final QualificationService qualificationService;

    private final CompetitionRepository competitionRepository;
    private final QualificationStateRepository qualificationStateRepository;

    @Override
    public QualificationState getByCompetitionId(UUID id) {
        return qualificationStateRepository.findByCompetition_Id(id)
                .orElseThrow(() -> new QualificationStateNotFoundException("State not found"));
    }

    @Override
    @Transactional
    public void changeQualificationParticipant(ChangeQualificationParticipantCommand command) {
        QualificationState state = getByCompetitionId(command.competitionId());

        Qualification qualification = qualificationService.getById(command.qualificationId());

        if (!qualification.getCompetition().getId().equals(command.competitionId())) {
            throw new ru.morzevichka.competition_system.exception.qualification.QualificationScoreNotValidException("Квалификация принадлежит другому соревнованию");
        }
        if (command.runNumber() == null || command.runNumber() < 1 || command.runNumber() > 2) {
            throw new ru.morzevichka.competition_system.exception.qualification.QualificationScoreNotValidException("Номер попытки должен быть 1 или 2");
        }
        state.setQualification(qualification);
        state.setRunNumber(command.runNumber());

        state = qualificationStateRepository.save(state);

        publisher.publishEvent(new QualificationParticipantChangedEvent(
                state.getCompetition().getId(),
                state.getQualification().getId(),
                state.getRunNumber()
        ));
    }

    @Override
    public void create(UUID competitionId, Qualification qualification) {
        Competition competition = competitionRepository.getReferenceById(competitionId);

        QualificationState state = QualificationState.builder()
                .competition(competition)
                .qualification(qualification)
                .runNumber(1)
                .build();

        qualificationStateRepository.save(state);
    }
}
