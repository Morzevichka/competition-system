package ru.morzevichka.competition_system.listener;

import lombok.RequiredArgsConstructor;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;
import ru.morzevichka.competition_system.dto.ws.WebSocketEvent;
import ru.morzevichka.competition_system.dto.ws.WebSocketEventType;
import ru.morzevichka.competition_system.listener.event.QualificationParticipantChangedEvent;
import ru.morzevichka.competition_system.listener.event.QualificationScoreChangedEvent;

@Component
@RequiredArgsConstructor
public class QualificationWsListener {

    private final SimpMessagingTemplate messagingTemplate;

    @Async
    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void handleQualificationScoreChanged(QualificationScoreChangedEvent event) {
        messagingTemplate.convertAndSend(
                String.format("/topic/competition/%s/public", event.competitionId()),
                new WebSocketEvent<>(WebSocketEventType.QUALIFICATION_SCORE_CHANGED.name(), event)
        );
    }

    @Async
    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void handleQualificationParticipantChanged(QualificationParticipantChangedEvent event) {
        messagingTemplate.convertAndSend(
                String.format("/topic/competition/%s/public", event.competitionId()),
                new WebSocketEvent<>(WebSocketEventType.QUALIFICATION_STATE_CHANGED.name(), event)
        );
    }
}
