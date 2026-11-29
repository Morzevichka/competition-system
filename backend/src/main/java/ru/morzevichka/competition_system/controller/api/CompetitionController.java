package ru.morzevichka.competition_system.controller.api;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import ru.morzevichka.competition_system.dto.competition.CompetitionResponse;
import ru.morzevichka.competition_system.dto.competition.create.CreateCompetitionRequest;
import ru.morzevichka.competition_system.dto.competition.criteria.CompetitionCriteriaResponse;
import ru.morzevichka.competition_system.dto.competition.draft.CompetitionDraft;
import ru.morzevichka.competition_system.dto.competition.participant.CompetitionParticipantResponse;
import ru.morzevichka.competition_system.dto.external.ListResponse;
import ru.morzevichka.competition_system.dto.external.PageResponse;
import ru.morzevichka.competition_system.dto.qualification.JudgeQualificationResponse;
import ru.morzevichka.competition_system.dto.qualification.QualificationResponse;
import ru.morzevichka.competition_system.dto.qualification_state.QualificationStateResponse;
import ru.morzevichka.competition_system.model.Competition;
import ru.morzevichka.competition_system.model.CompetitionStatus;
import ru.morzevichka.competition_system.service.CompetitionService;
import ru.morzevichka.competition_system.service.QualificationService;
import ru.morzevichka.competition_system.service.QualificationStateService;

import java.net.URI;
import java.util.UUID;

@RestController
@RequestMapping("/api/competitions")
@RequiredArgsConstructor
public class CompetitionController {

    private final CompetitionService competitionService;
    private final QualificationService qualificationService;
    private final QualificationStateService qualificationStateService;

    @GetMapping
    public ResponseEntity<PageResponse<CompetitionResponse>> getCompetitions(
            @PageableDefault(size = 20) Pageable pageable,
            @RequestParam(value = "q", required = false) String query,
            @RequestParam(value = "status", required = false) CompetitionStatus status
    ) {
        return ResponseEntity.ok(PageResponse.fromPage(
                competitionService.getCompetitions(pageable, query, status),
                CompetitionResponse::fromEntity)
        );
    }

    @GetMapping("/{id}")
    public ResponseEntity<CompetitionResponse> getCompetition(@PathVariable UUID id) {
        Competition competition = competitionService.getById(id);
        return ResponseEntity.ok(CompetitionResponse.fromEntity(competition));
    }

    @GetMapping("/{id}/participants")
    public ResponseEntity<ListResponse<CompetitionParticipantResponse>> getCompetitionParticipants(@PathVariable UUID id) {
        return ResponseEntity.ok(ListResponse.fromEntityCollection(
                competitionService.getCompetitionParticipants(id),
                CompetitionParticipantResponse::fromEntity)
        );
    }

    @GetMapping("/{id}/criteria")
    public ResponseEntity<ListResponse<CompetitionCriteriaResponse>> getCompetitionCriteria(@PathVariable UUID id) {
        return ResponseEntity.ok(ListResponse.fromEntityCollection(
                competitionService.getCompetitionCriteria(id),
                CompetitionCriteriaResponse::fromEntity)
        );
    }

    @GetMapping("/{id}/qualifications")
    public ResponseEntity<ListResponse<QualificationResponse>> getCompetitionQualifications(@PathVariable UUID id) {
        return ResponseEntity.ok(ListResponse.fromEntityCollection(
                qualificationService.getCompetitionQualificationsPublic(id),
                QualificationResponse::fromEntity)
        );
    }

    @PreAuthorize("hasAnyAuthority('ADMIN', 'JUDGE')")
    @GetMapping("/{id}/qualifications/judge")
    public ResponseEntity<ListResponse<JudgeQualificationResponse>> getCompetitionQualificationsJudge(@PathVariable UUID id) {
        return ResponseEntity.ok(ListResponse.fromEntityCollection(
                qualificationService.getCompetitionQualificationsJudge(id),
                JudgeQualificationResponse::fromEntity)
        );
    }

    @GetMapping("/{id}/qualifications/state")
    public ResponseEntity<QualificationStateResponse> getQualificationState(@PathVariable UUID id) {
        return ResponseEntity.ok(
                QualificationStateResponse.fromEntity(
                        qualificationStateService.getByCompetitionId(id)
                )
        );
    }

    @GetMapping("/{id}/draft")
    @PreAuthorize("hasAuthority('ADMIN')")
    public ResponseEntity<CompetitionDraft> getCompetitionDraft(@PathVariable UUID id) {
        return ResponseEntity.ok(
                CompetitionDraft.fromEntity(competitionService.getCompetitionDraft(id))
        );
    }


    @PostMapping
    @PreAuthorize("hasAuthority('ADMIN')")
    public ResponseEntity<Void> createCompetition(
            @RequestBody @Valid CreateCompetitionRequest body
    ) {
        Competition competition = competitionService.create(body);
        return ResponseEntity
                .created(URI.create(String.format("/api/competition/%s", competition.getId())))
                .build();
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAuthority('ADMIN')")
    public ResponseEntity<Void> updateCompetitionDraft(
            @PathVariable UUID id,
            @RequestBody @Valid CompetitionDraft body
    ) {
        competitionService.update(id, body);
        return ResponseEntity.ok().build();
    }
}
