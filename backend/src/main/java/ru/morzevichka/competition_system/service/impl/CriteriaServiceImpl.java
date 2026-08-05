package ru.morzevichka.competition_system.service.impl;

import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.morzevichka.competition_system.dto.criteria.CreateCriteriaRequest;
import ru.morzevichka.competition_system.dto.criteria.UpdateCriteriaRequest;
import ru.morzevichka.competition_system.exception.criteria.CriteriaAlreadyExistsException;
import ru.morzevichka.competition_system.exception.criteria.CriteriaNotFoundException;
import ru.morzevichka.competition_system.model.Criteria;
import ru.morzevichka.competition_system.repository.CriteriaRepository;
import ru.morzevichka.competition_system.repository.specification.CriteriaSpecification;
import ru.morzevichka.competition_system.service.CriteriaService;

import java.util.UUID;

@Service
@RequiredArgsConstructor
public class CriteriaServiceImpl implements CriteriaService {

    private final CriteriaRepository criteriaRepository;

    @Override
    public Criteria getById(UUID id) {
        return criteriaRepository.findById(id)
                .orElseThrow(() -> new CriteriaNotFoundException("Критерия не существует"));
    }

    @Override
    public Page<Criteria> getCriteria(Pageable pageable, String query) {
        return criteriaRepository.findAll(
                Specification.where(CriteriaSpecification.containsQuery(query)),
                pageable
        );
    }

    @Override
    public Criteria create(CreateCriteriaRequest body) {
        if (criteriaRepository.existsByName(body.name())) {
            throw new CriteriaAlreadyExistsException("Критерий уже существует");
        }

        Criteria criteria = Criteria.builder().name(body.name()).build();

        return criteriaRepository.save(criteria);
    }

    @Override
    @Transactional
    public Criteria update(UUID id, UpdateCriteriaRequest body) {
        if (criteriaRepository.existsByName(body.name())) {
            throw new CriteriaAlreadyExistsException("Критерий уже существует");
        }

        Criteria criteria = getById(id);

        criteria.setName(body.name());

        return criteria;
    }

    @Override
    public void delete(UUID id) {
        if (!criteriaRepository.existsById(id)) {
            throw new CriteriaNotFoundException("Критерий не найден");
        }

        criteriaRepository.deleteById(id);
    }
}
