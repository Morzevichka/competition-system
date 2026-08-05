package ru.morzevichka.competition_system.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

import java.util.UUID;

@Getter
@Setter
@Entity
@Table(name = "paired_runs")
public class PairedRun {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "first_participant_id", nullable = false)
    private CompetitionParticipant firstParticipant;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "second_participant_id")
    private CompetitionParticipant secondParticipant;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "win_participant_id")
    private CompetitionParticipant winParticipant;
}