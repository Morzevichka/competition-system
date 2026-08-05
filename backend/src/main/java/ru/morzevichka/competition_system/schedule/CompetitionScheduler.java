package ru.morzevichka.competition_system.schedule;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.TaskScheduler;
import org.springframework.stereotype.Component;
import ru.morzevichka.competition_system.model.Competition;
import ru.morzevichka.competition_system.service.CompetitionService;

import java.time.Instant;
import java.time.ZoneOffset;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ScheduledFuture;

@Slf4j
@Component
@RequiredArgsConstructor
public class CompetitionScheduler {

    private final TaskScheduler taskScheduler;

    private final CompetitionService competitionService;

    private final Map<UUID, ScheduledFuture<?>> tasks = new ConcurrentHashMap<>();

    public void scheduleStartCompetition(Competition competition) {
        cancel(competition.getId());

        ScheduledFuture<?> future = taskScheduler.schedule(
                start(competition),
                competition.getDate().toInstant(ZoneOffset.ofHours(3))
        );

        tasks.put(competition.getId(), future);
    }

    public void scheduleEndCompetition(Competition competition) {
        cancel(competition.getId());

        Instant endTime = competition.getDate()
                .plusDays(1)
                .toLocalDate()
                .atStartOfDay()
                .toInstant(ZoneOffset.ofHours(3));

        ScheduledFuture<?> future = taskScheduler.schedule(
                finish(competition),
                endTime
        );

        tasks.put(competition.getId(), future);
    }

    private void cancel(UUID competitionId) {
        ScheduledFuture<?> future = tasks.get(competitionId);

        if (future != null) {
            future.cancel(false);
        }
    }

    private Runnable start(Competition competition) {
        return () -> {
            competitionService.startCompetition(competition.getId());
            log.info("Competition ({}) is started", competition.getId());
        };
    }

    private Runnable finish(Competition competition) {
        return () -> {
            competitionService.endCompetition(competition.getId());
            log.info("Competition ({}) is finished", competition.getId());
        };
    }
}
