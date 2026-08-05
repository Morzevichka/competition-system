package ru.morzevichka.competition_system.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import ru.morzevichka.competition_system.model.User;
import ru.morzevichka.competition_system.model.UserRole;

import java.util.Optional;
import java.util.UUID;

public interface UserRepository extends JpaRepository<User, UUID>, JpaSpecificationExecutor<User> {

    Optional<User> findByEmail(String username);

    Optional<User> findByLogin(String login);

    Page<User> findAllByRoleIs(UserRole role, Pageable pageable);
}