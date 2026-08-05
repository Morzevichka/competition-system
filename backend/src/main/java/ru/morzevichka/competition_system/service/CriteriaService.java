package ru.morzevichka.competition_system.service;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import ru.morzevichka.competition_system.dto.criteria.CreateCriteriaRequest;
import ru.morzevichka.competition_system.dto.criteria.UpdateCriteriaRequest;
import ru.morzevichka.competition_system.model.Criteria;

import java.util.UUID;

public interface CriteriaService {

    Criteria getById(UUID id);

    Page<Criteria> getCriteria(Pageable pageable, String query);

    Criteria create(CreateCriteriaRequest body);

    Criteria update(UUID id, UpdateCriteriaRequest body);

    void delete(UUID id);
}
