package ru.morzevichka.competition_system.service;

import org.springframework.security.core.Authentication;
import ru.morzevichka.competition_system.dto.ws.qualification.ChangeQualificationParticipantCommand;
import ru.morzevichka.competition_system.dto.ws.qualification.ChangeQualificationScoreCommand;
import ru.morzevichka.competition_system.model.CompetitionParticipant;
import ru.morzevichka.competition_system.model.Qualification;
import ru.morzevichka.competition_system.model.QualificationState;

import java.util.Collection;
import java.util.List;
import java.util.Set;
import java.util.UUID;

public interface QualificationService {

    Qualification getById(UUID qualificationId);

    List<Qualification> getCompetitionQualifications(UUID id);

    List<Qualification> getCompetitionQualificationsPublic(UUID id);

    List<Qualification> getCompetitionQualificationsJudge(UUID id);

    List<Qualification> createForCompetition(UUID competitionId);

    void updateForCompetition(UUID competitionId);

    void adminChangeQualificationScore(ChangeQualificationScoreCommand command);

    void judgeChangeQualificationScore(ChangeQualificationScoreCommand command, Authentication authentication);
}
