package ru.morzevichka.competition_system.model;

import jakarta.persistence.*;
import lombok.*;

import java.util.UUID;

@Getter
@Setter
@Entity
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Table(name = "qualification_states")
public class QualificationState {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "competition_id", nullable = false, unique = true)
    private Competition competition;

    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "current_qualification_id", nullable = false, unique = true)
    private Qualification qualification;

    @Column(name = "current_run_number", nullable = false)
    private Integer runNumber;
}
