package ru.morzevichka.competition_system.service;

import ru.morzevichka.competition_system.dto.ws.qualification.ChangeQualificationParticipantCommand;
import ru.morzevichka.competition_system.model.Qualification;
import ru.morzevichka.competition_system.model.QualificationState;

import java.util.UUID;

public interface QualificationStateService {

    QualificationState getByCompetitionId(UUID id);

    void changeQualificationParticipant(ChangeQualificationParticipantCommand command);

    void create(UUID competitionId, Qualification qualification);
}
