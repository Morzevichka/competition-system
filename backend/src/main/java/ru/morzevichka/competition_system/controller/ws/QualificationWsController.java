package ru.morzevichka.competition_system.controller.ws;

import lombok.RequiredArgsConstructor;
import jakarta.validation.Valid;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import ru.morzevichka.competition_system.dto.ws.qualification.ChangeQualificationParticipantCommand;
import ru.morzevichka.competition_system.dto.ws.qualification.ChangeQualificationScoreCommand;
import ru.morzevichka.competition_system.service.QualificationService;
import ru.morzevichka.competition_system.service.QualificationStateService;

import java.security.Principal;

@Controller
@RequiredArgsConstructor
public class QualificationWsController {

    private final QualificationService qualificationService;
    private final QualificationStateService qualificationStateService;

    @MessageMapping("/admin/changeScore")
    public void adminChangeScore(@Valid ChangeQualificationScoreCommand command) {
        qualificationService.adminChangeQualificationScore(command);
    }

    @MessageMapping("/judge/changeScore")
    public void judgeChangeScore(@Valid ChangeQualificationScoreCommand command, Principal principal) {
        qualificationService.judgeChangeQualificationScore(command, (Authentication) principal);
    }

    @MessageMapping("/admin/changeParticipant")
    public void adminChangeParticipant(@Valid ChangeQualificationParticipantCommand command) {
        qualificationStateService.changeQualificationParticipant(command);
    }
}
