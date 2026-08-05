package ru.morzevichka.competition_system.service.impl;

import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.morzevichka.competition_system.cache.Cached;
import ru.morzevichka.competition_system.dto.user.UpdateMeRequest;
import ru.morzevichka.competition_system.dto.user.UpdateUserRequest;
import ru.morzevichka.competition_system.exception.user.DeleteDeniedException;
import ru.morzevichka.competition_system.exception.user.LoginAlreadyTakenException;
import ru.morzevichka.competition_system.exception.user.UserAlreadyExistsException;
import ru.morzevichka.competition_system.exception.user.UserNotFoundException;
import ru.morzevichka.competition_system.model.User;
import ru.morzevichka.competition_system.model.UserRole;
import ru.morzevichka.competition_system.repository.UserRepository;
import ru.morzevichka.competition_system.repository.specification.UserSpecification;
import ru.morzevichka.competition_system.service.UserService;

import java.util.UUID;

@Service
@RequiredArgsConstructor
public class UserServiceImpl implements UserService {

    private final PasswordEncoder passwordEncoder;
    private final UserRepository userRepository;

    @Override
    public Page<User> getUsers(Pageable pageable, String query) {
        return userRepository.findAll(
                Specification.where(UserSpecification.containsFields(query)),
                pageable
        );
    }

    @Override
    public Page<User> getJudges(Pageable pageable) {
        return userRepository.findAllByRoleIs(UserRole.JUDGE, pageable);
    }

    @Override
    public User getById(UUID id) {
        return userRepository.findById(id)
                .orElseThrow(() -> new UserNotFoundException("Пользователь не найден"));
    }

    @Override
    public User getByEmail(String email) {
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new UserNotFoundException("Пользователь не найден"));
    }

    @Override
    public User create(String email, String login, String firstName, String lastName, String password, UserRole role) {
        validateUniqueFields(email, login, null);

        User user = User.builder()
                .email(email)
                .login(login)
                .firstName(firstName)
                .lastName(lastName)
                .role(role)
                .passwordHash(passwordEncoder.encode(password))
                .build();

        return userRepository.save(user);
    }

    @Override
    @Transactional
    public User update(UUID id, UpdateUserRequest body) {
        validateUniqueFields(body.email(), body.login(), id);

        User user = getById(id);

        user.setEmail(body.email());
        user.setLogin(body.login());
        user.setFirstName(body.firstName());
        user.setLastName(body.lastName());
        user.setRole(body.role());

        return user;
    }

    @Override
    public void delete(UUID userId, UUID id) {
        if (userId.compareTo(id) == 0) {
            throw new DeleteDeniedException("Нельзя удалить данный аккаунт");
        }
        userRepository.deleteById(id);
    }

    @Override
    @Transactional
    public User updateProfile(UUID id, UpdateMeRequest body) {
        validateUniqueFields(null, body.login(), id);

        User user = getById(id);

        user.setLogin(body.login());
        user.setFirstName(body.firstName());
        user.setLastName(body.lastName());

        return user;
    }

    private void validateUniqueFields(String email, String login, UUID id) {
        userRepository.findByEmail(email)
                .filter(user -> !user.getId().equals(id))
                .ifPresent(user -> {
                    throw new UserAlreadyExistsException("Пользователь уже существует");
                });

        userRepository.findByLogin(login)
                .filter(user -> !user.getId().equals(id))
                .ifPresent(user -> {
                    throw new LoginAlreadyTakenException("Login занят");
                });
    }
}