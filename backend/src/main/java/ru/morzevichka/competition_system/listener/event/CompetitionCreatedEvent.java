package ru.morzevichka.competition_system.listener.event;

import java.util.UUID;

public class CompetitionCreatedEvent extends CompetitionEvent {

    public CompetitionCreatedEvent(UUID competitionId) {
        super(competitionId);
    }
}
