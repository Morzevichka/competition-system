package ru.morzevichka.competition_system.model;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.Fetch;
import org.hibernate.annotations.FetchMode;
import ru.morzevichka.competition_system.util.SlugUtil;

import java.time.LocalDateTime;
import java.util.*;

@Getter
@Setter
@Entity
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Table(name = "competitions")
public class Competition {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(nullable = false, unique = true)
    private String name;

    @Column(nullable = false, unique = true)
    private String slug;

    @Column(nullable = false)
    private LocalDateTime date;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private CompetitionStatus status = CompetitionStatus.CREATED;

    @OneToMany(mappedBy = "competition", fetch = FetchType.LAZY, orphanRemoval = true, cascade = CascadeType.ALL)
    private List<CompetitionSchedule> schedule = new ArrayList<>();

    @OneToMany(mappedBy = "competition", fetch = FetchType.LAZY, orphanRemoval = true, cascade = CascadeType.ALL)
    private List<CompetitionJudge> judges = new ArrayList<>();

    @OneToMany(mappedBy = "competition", fetch = FetchType.LAZY, orphanRemoval = true, cascade = CascadeType.ALL)
    private List<CompetitionCriteria> criteria = new ArrayList<>();

    @OneToMany(mappedBy = "competition", fetch = FetchType.LAZY, orphanRemoval = true, cascade = CascadeType.ALL)
    private List<CompetitionParticipant> participants = new ArrayList<>();

    @PrePersist
    @PreUpdate
    public void generateSlug() {
        this.slug = SlugUtil.generateCompetitionSlug(name);
    }
}