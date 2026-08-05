package ru.morzevichka.competition_system.listener.event;

import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.UUID;

@Getter
@AllArgsConstructor
public abstract class CompetitionEvent {

    private final UUID competitionId;
}
