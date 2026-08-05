package ru.morzevichka.competition_system.controller.api;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import ru.morzevichka.competition_system.dto.criteria.CreateCriteriaRequest;
import ru.morzevichka.competition_system.dto.criteria.CriteriaResponse;
import ru.morzevichka.competition_system.dto.criteria.UpdateCriteriaRequest;
import ru.morzevichka.competition_system.dto.external.PageResponse;
import ru.morzevichka.competition_system.model.Criteria;
import ru.morzevichka.competition_system.service.CriteriaService;

import java.net.URI;
import java.util.UUID;

@RestController
@RequestMapping("/api/criteria")
@RequiredArgsConstructor
public class CriteriaController {

    private final CriteriaService criteriaService;

    @GetMapping
    @PreAuthorize("hasAuthority('ADMIN')")
    public ResponseEntity<PageResponse<CriteriaResponse>> getCriteria(
            @PageableDefault(size = 20) Pageable pageable,
            @RequestParam(name = "q", required = false) String query
    ) {
        PageResponse<CriteriaResponse> response = PageResponse.fromPage(
                criteriaService.getCriteria(pageable, query),
                CriteriaResponse::fromEntity
        );
        return ResponseEntity.ok(response);
    }

    @PostMapping
    @PreAuthorize("hasAuthority('ADMIN')")
    public ResponseEntity<CriteriaResponse> createCriteria(
            @Valid @RequestBody CreateCriteriaRequest body
    ) {
        Criteria criteria = criteriaService.create(body);
        return ResponseEntity
                .created(URI.create(String.format("/api/criteria/%s", criteria.getId())))
                .body(CriteriaResponse.fromEntity(criteria));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAuthority('ADMIN')")
    public ResponseEntity<CriteriaResponse> updateCriteria(
            @PathVariable UUID id,
            @Valid @RequestBody UpdateCriteriaRequest body
    ) {
        Criteria criteria = criteriaService.update(id, body);
        return ResponseEntity.ok(CriteriaResponse.fromEntity(criteria));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAuthority('ADMIN')")
    public ResponseEntity<Void> deleteCriteria(@PathVariable UUID id) {
        criteriaService.delete(id);
        return ResponseEntity.noContent().build();
    }
}
