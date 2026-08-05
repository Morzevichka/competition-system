package ru.morzevichka.competition_system.service;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import ru.morzevichka.competition_system.dto.competition.create.CreateCompetitionRequest;
import ru.morzevichka.competition_system.dto.competition.draft.CompetitionDraft;
import ru.morzevichka.competition_system.model.Competition;
import ru.morzevichka.competition_system.model.CompetitionCriteria;
import ru.morzevichka.competition_system.model.CompetitionParticipant;
import ru.morzevichka.competition_system.model.CompetitionStatus;

import java.time.LocalDateTime;
import java.util.*;

public interface CompetitionService {

    Competition getById(UUID id);

    Page<Competition> getCompetitions(Pageable pageable, String query, CompetitionStatus status);

    List<CompetitionParticipant> getCompetitionParticipants(UUID id);

    List<CompetitionCriteria> getCompetitionCriteria(UUID id);

    Competition getCompetitionWithParticipantsAndCriteria(UUID competitionId);

    Competition getCompetitionDraft(UUID id);

    Competition create(CreateCompetitionRequest body);

    Competition update(UUID id, CompetitionDraft body);

    void startCompetition(UUID id);

    void endCompetition(UUID id);

    List<Competition> getShouldActiveCompetitions();

    List<Competition> getShouldFinishedCompetitions();
}
