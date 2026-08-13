package ru.morzevichka.competition_system.listener;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;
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

    @Async
    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void handleCompetitionCreated(CompetitionCreatedEvent event) {
        log.info("handleCompetitionCreated was called with id: {}", event.getCompetitionId());
        List<Qualification> qualifications = qualificationService.createForCompetition(event.getCompetitionId());

        Qualification qualification = qualifications.stream()
                .filter(q -> q.getCompetitionParticipant().getPosition().equals(1)).findFirst()
                .orElse(qualifications.getFirst());

        qualificationStateService.create(event.getCompetitionId(), qualification);
    }

    @Async
    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void handleCompetitionUpdated(CompetitionUpdatedEvent event) {
        log.info("handleCompetitionUpdated was called with id: {}", event.getCompetitionId());
        qualificationService.updateForCompetition(event.getCompetitionId());
    }
}