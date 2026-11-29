package ru.morzevichka.competition_system.listener;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;
import ru.morzevichka.competition_system.listener.event.CompetitionCreatedEvent;
import ru.morzevichka.competition_system.listener.event.CompetitionUpdatedEvent;
import ru.morzevichka.competition_system.model.Qualification;
import ru.morzevichka.competition_system.service.QualificationService;
import ru.morzevichka.competition_system.service.QualificationStateService;

import java.util.List;

@Slf4j
@Component
@RequiredArgsConstructor
public class CompetitionEventListener {

    private final QualificationService qualificationService;
    private final QualificationStateService qualificationStateService;

    @EventListener
    public void handleCompetitionCreated(CompetitionCreatedEvent event) {
        log.info("handleCompetitionCreated was called with id: {}", event.getCompetitionId());
        List<Qualification> qualifications = qualificationService.createForCompetition(event.getCompetitionId());

        Qualification qualification = qualifications.stream()
                .min(java.util.Comparator.comparing(q -> q.getCompetitionParticipant().getPosition()))
                .orElseThrow(() -> new IllegalArgumentException("Для соревнования нужен хотя бы один участник"));

        qualificationStateService.create(event.getCompetitionId(), qualification);
    }

    @EventListener
    public void handleCompetitionUpdated(CompetitionUpdatedEvent event) {
        log.info("handleCompetitionUpdated was called with id: {}", event.getCompetitionId());
        qualificationService.updateForCompetition(event.getCompetitionId());
    }
}