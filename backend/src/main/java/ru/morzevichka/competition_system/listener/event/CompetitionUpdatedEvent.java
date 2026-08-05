package ru.morzevichka.competition_system.listener.event;

import java.util.UUID;

public class CompetitionUpdatedEvent extends CompetitionEvent {

    public CompetitionUpdatedEvent(UUID competitionId) {
        super(competitionId);
    }
}
