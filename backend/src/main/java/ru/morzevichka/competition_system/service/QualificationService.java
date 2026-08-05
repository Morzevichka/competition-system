package ru.morzevichka.competition_system.service;

import ru.morzevichka.competition_system.model.CompetitionParticipant;
import ru.morzevichka.competition_system.model.Qualification;

import java.util.Collection;
import java.util.List;
import java.util.Set;
import java.util.UUID;

public interface QualificationService {

    List<Qualification> getCompetitionQualifications(UUID id);

    List<Qualification> getCompetitionQualificationsDetailed(UUID id);

    void createForCompetition(UUID competitionId);

    void updateForCompetition(UUID competitionId);

}
