package ru.morzevichka.competition_system.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import ru.morzevichka.competition_system.model.Criteria;

import java.util.UUID;

public interface CriteriaRepository extends JpaRepository<Criteria, UUID>, JpaSpecificationExecutor<Criteria> {
    boolean existsByName(String name);
}
