package ru.morzevichka.competition_system.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import ru.morzevichka.competition_system.model.Pilot;

import java.util.UUID;

public interface PilotRepository extends JpaRepository<Pilot, UUID>, JpaSpecificationExecutor<Pilot> {

    boolean existsByNickname(String nickname);

    boolean existsByTgUsername(String tgUsername);
}
