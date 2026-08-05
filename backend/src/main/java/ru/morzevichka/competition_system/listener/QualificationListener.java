package ru.morzevichka.competition_system.listener;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;
import ru.morzevichka.competition_system.listener.event.CompetitionCreatedEvent;
import ru.morzevichka.competition_system.listener.event.CompetitionUpdatedEvent;
import ru.morzevichka.competition_system.service.QualificationService;

import java.util.Set;

@Slf4j
@Component
@RequiredArgsConstructor
public class QualificationListener {

    private final QualificationService qualificationService;

    @Async
    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void handleCompetitionCreated(CompetitionCreatedEvent event) {
        log.info("handleCompetitionCreated was called with id: {}", event.getCompetitionId());
        qualificationService.createForCompetition(event.getCompetitionId());

    }

    @Async
    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void handleCompetitionUpdated(CompetitionUpdatedEvent event) {
        log.info("handleCompetitionUpdated was called with id: {}", event.getCompetitionId());
        qualificationService.updateForCompetition(event.getCompetitionId());
    }
}