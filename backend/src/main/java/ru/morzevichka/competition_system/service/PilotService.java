package ru.morzevichka.competition_system.service;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import ru.morzevichka.competition_system.dto.pilot.CreatePilotRequest;
import ru.morzevichka.competition_system.dto.pilot.UpdatePilotRequest;
import ru.morzevichka.competition_system.model.Pilot;

import java.util.UUID;

public interface PilotService {

    Pilot getById(UUID id);

    Page<Pilot> getPilots(Pageable pageable, String query);

    Pilot create(CreatePilotRequest body);

    Pilot update(UUID id, UpdatePilotRequest body);

    void delete(UUID id);
}
