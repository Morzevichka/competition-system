package ru.morzevichka.competition_system.model;

import jakarta.persistence.*;
import lombok.*;

import java.util.*;

@Getter
@Setter
@Entity
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Table(name = "qualifications")
public class Qualification {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "competition_id", nullable = false)
    private Competition competition;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "competition_participant_id", nullable = false)
    private CompetitionParticipant competitionParticipant;

    @OneToMany(mappedBy = "qualification", fetch = FetchType.LAZY, orphanRemoval = true, cascade = CascadeType.ALL)
    private List<QualificationRun> runs = new ArrayList<>();

    public void addQualificationRun(QualificationRun run) {
        runs.add(run);
        run.setQualification(this);
    }

    public void removeQualificationRun(QualificationRun run) {
        runs.remove(run);
        run.setQualification(null);
    }
}