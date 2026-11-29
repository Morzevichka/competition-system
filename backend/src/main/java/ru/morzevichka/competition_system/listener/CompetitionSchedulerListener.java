package ru.morzevichka.competition_system.listener;

import lombok.RequiredArgsConstructor;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;
import ru.morzevichka.competition_system.listener.event.CompetitionEvent;
import ru.morzevichka.competition_system.schedule.CompetitionScheduler;
import ru.morzevichka.competition_system.service.CompetitionService;

@Component
@RequiredArgsConstructor
public class CompetitionSchedulerListener {
    private final CompetitionService competitionService;
    private final CompetitionScheduler competitionScheduler;

    @Async
    @EventListener(ApplicationReadyEvent.class)
    public void restoreScheduledCompetitions() {
        competitionService.getUnfinishedCompetitions()
                .forEach(c -> competitionScheduler.reschedule(c.getId()));
    }

    @Async
    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void handleCompetitionEvent(CompetitionEvent event) {
        competitionScheduler.reschedule(event.getCompetitionId());
    }
}
