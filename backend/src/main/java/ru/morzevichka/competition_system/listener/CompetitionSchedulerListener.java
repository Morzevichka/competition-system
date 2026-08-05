package ru.morzevichka.competition_system.listener;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;
import ru.morzevichka.competition_system.listener.event.CompetitionEvent;
import ru.morzevichka.competition_system.model.Competition;
import ru.morzevichka.competition_system.schedule.CompetitionScheduler;
import ru.morzevichka.competition_system.service.CompetitionService;

@Slf4j
@Component
@RequiredArgsConstructor
public class CompetitionSchedulerListener {

    private final CompetitionService competitionService;
    private final CompetitionScheduler competitionScheduler;

    @Async
    @EventListener(ApplicationReadyEvent.class)
    public void restoreScheduledCompetitions() {
        log.info("restoreTasks was called");
        restoreCompetitionsToStart();
        restoreCompetitionToFinish();
    }

    @Async
    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void handleCompetitionEvent(CompetitionEvent event) {
        log.info("handleCompetitionEvent was called. Competition ID: {}", event.getCompetitionId());
        Competition competition = competitionService.getById(event.getCompetitionId());
        competitionScheduler.scheduleStartCompetition(competition);
    }

    private void restoreCompetitionsToStart() {
        competitionService.getShouldActiveCompetitions()
                .forEach(competitionScheduler::scheduleStartCompetition);
    }

    private void restoreCompetitionToFinish() {
        competitionService.getShouldFinishedCompetitions()
                .forEach(competitionScheduler::scheduleEndCompetition);
    }
}
