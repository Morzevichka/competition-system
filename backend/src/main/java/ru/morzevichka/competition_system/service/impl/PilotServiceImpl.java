package ru.morzevichka.competition_system.service.impl;

import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.morzevichka.competition_system.dto.pilot.CreatePilotRequest;
import ru.morzevichka.competition_system.dto.pilot.UpdatePilotRequest;
import ru.morzevichka.competition_system.exception.pilot.NicknameAlreadyTakenException;
import ru.morzevichka.competition_system.exception.pilot.PilotNotFoundException;
import ru.morzevichka.competition_system.exception.pilot.TgUsernameAlreadyTakenException;
import ru.morzevichka.competition_system.model.Pilot;
import ru.morzevichka.competition_system.repository.PilotRepository;
import ru.morzevichka.competition_system.repository.specification.PilotSpecification;
import ru.morzevichka.competition_system.service.PilotService;

import java.util.UUID;

@Service
@RequiredArgsConstructor
public class PilotServiceImpl implements PilotService {

    private final PilotRepository pilotRepository;

    @Override
    public Pilot getById(UUID id) {
        return pilotRepository.findById(id)
                .orElseThrow(() -> new PilotNotFoundException("Пилота не существует"));
    }

    @Override
    public Page<Pilot> getPilots(Pageable pageable, String query) {
        return pilotRepository.findAll(
                Specification.where(PilotSpecification.containsFields(query)),
                pageable
        );
    }

    @Override
    public Pilot create(CreatePilotRequest body) {
        if (pilotRepository.existsByNickname(body.nickname())) {
            throw new NicknameAlreadyTakenException("Nickname пилота занят");
        }

        if (pilotRepository.existsByTgUsername(body.tgUsername())) {
            throw new TgUsernameAlreadyTakenException("Telegram пилота занят");
        }

        Pilot pilot = Pilot.builder()
                .nickname(body.nickname())
                .firstName(body.firstName())
                .lastName(body.lastName())
                .tgUsername(body.tgUsername())
                .build();

        return pilotRepository.save(pilot);
    }

    @Override
    @Transactional
    public Pilot update(UUID id, UpdatePilotRequest body) {
        Pilot pilot = getById(id);

        if (!pilot.getNickname().equals(body.nickname()) && pilotRepository.existsByNickname(body.nickname())) {
            throw new NicknameAlreadyTakenException("Nickname пилота занят");
        }

        if (!pilot.getTgUsername().equals(body.tgUsername()) && pilotRepository.existsByTgUsername(body.tgUsername())) {
            throw new TgUsernameAlreadyTakenException("Telegram пилота занят");
        }

        pilot.setNickname(body.nickname());
        pilot.setFirstName(body.firstName());
        pilot.setLastName(body.lastName());
        pilot.setTgUsername(body.tgUsername());

        return pilot;
    }

    @Override
    public void delete(UUID id) {
        if (!pilotRepository.existsById(id)) {
            throw new PilotNotFoundException("Пилот с таким id не найден");
        }

        pilotRepository.deleteById(id);
    }
}
