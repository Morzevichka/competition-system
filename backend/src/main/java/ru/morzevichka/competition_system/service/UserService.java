package ru.morzevichka.competition_system.service;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import ru.morzevichka.competition_system.dto.user.UpdateMeRequest;
import ru.morzevichka.competition_system.dto.user.UpdateUserRequest;
import ru.morzevichka.competition_system.model.User;
import ru.morzevichka.competition_system.model.UserRole;

import java.util.UUID;

public interface UserService {

    Page<User> getUsers(Pageable pageable, String query);

    Page<User> getJudges(Pageable pageable);

    User getById(UUID id);

    User getByEmail(String email);

    User create(String email, String login, String firstName, String lastName, String password, UserRole role);

    User update(UUID id, UpdateUserRequest body);

    void delete(UUID userId, UUID id);

    User updateProfile(UUID id, UpdateMeRequest body);
}
