package ru.morzevichka.competition_system.schedule;

import lombok.RequiredArgsConstructor;
import org.springframework.scheduling.TaskScheduler;
import org.springframework.stereotype.Component;
import ru.morzevichka.competition_system.model.Competition;
import ru.morzevichka.competition_system.model.CompetitionStatus;
import ru.morzevichka.competition_system.service.CompetitionService;
import java.time.Clock;
import java.time.Instant;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ScheduledFuture;

@Component
@RequiredArgsConstructor
public class CompetitionScheduler {
    private final TaskScheduler taskScheduler;
    private final CompetitionService competitionService;
    private final Map<UUID, ScheduledFuture<?>> tasks = new HashMap<>();
    private final Clock competitionClock;

    public synchronized void reschedule(UUID id) {
        ScheduledFuture<?> previous = tasks.remove(id);
        if (previous != null) previous.cancel(false);
        Competition competition = competitionService.getById(id);
        if (competition.getStatus() == CompetitionStatus.FINISHED) return;

        Instant now = competitionClock.instant();
        Instant start = competition.getDate().atZone(competitionClock.getZone()).toInstant();
        Instant end = competition.getDate().toLocalDate().plusDays(1)
                .atStartOfDay(competitionClock.getZone()).toInstant();

        if (!now.isBefore(end)) {
            competitionService.endCompetition(id);
            return;
        }
        if (competition.getStatus() == CompetitionStatus.CREATED && now.isBefore(start)) {
            tasks.put(id, taskScheduler.schedule(() -> reschedule(id), start));
            return;
        }
        if (competition.getStatus() == CompetitionStatus.CREATED) {
            competitionService.startCompetition(id);
        }
        tasks.put(id, taskScheduler.schedule(() -> reschedule(id), end));
    }
}
