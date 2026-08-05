package ru.morzevichka.competition_system.model;


import jakarta.persistence.*;
import lombok.*;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Getter
@Setter
@Entity
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Table(name = "qualification_runs")
public class QualificationRun {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "run_number", nullable = false)
    private Integer runNumber;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "qualification_id", nullable = false)
    private Qualification qualification;

    @OneToMany(mappedBy = "qualificationRun", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    private List<QualificationScore> scores = new ArrayList<>();

    public void addQualificationScore(QualificationScore score) {
        scores.add(score);
        score.setQualificationRun(this);
    }

    public void removeQualificationScore(QualificationScore score) {
        scores.remove(score);
        score.setQualificationRun(null);
    }
}
