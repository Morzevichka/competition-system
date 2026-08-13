package ru.morzevichka.competition_system.service.impl;

import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;
import ru.morzevichka.competition_system.dto.auth.LoginRequest;
import ru.morzevichka.competition_system.dto.auth.RegisterRequest;
import ru.morzevichka.competition_system.dto.internal.AuthResult;
import ru.morzevichka.competition_system.dto.user.UserMeResponse;
import ru.morzevichka.competition_system.model.User;
import ru.morzevichka.competition_system.model.UserRole;
import ru.morzevichka.competition_system.security.CustomUserDetails;
import ru.morzevichka.competition_system.security.JwtProperties;
import ru.morzevichka.competition_system.security.JwtProvider;
import ru.morzevichka.competition_system.service.AuthenticationService;
import ru.morzevichka.competition_system.service.UserService;

import java.util.Objects;

@Service
@RequiredArgsConstructor
public class AuthenticationServiceImpl implements AuthenticationService {

    private final UserService userService;
    private final JwtProvider jwtProvider;
    private final AuthenticationManager authenticationManager;

    @Override
    public AuthResult login(LoginRequest body) {
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                        body.email(),
                        body.password()
                )
        );

        CustomUserDetails customUserDetails =
                (CustomUserDetails) authentication.getPrincipal();

        User user = customUserDetails.getUser();

        return createAuthResult(user);
    }

    @Override
    public AuthResult register(RegisterRequest body) {
        User user = userService.create(
                body.email(),
                body.login(),
                body.firstName(),
                body.lastName(),
                body.password(),
                UserRole.USER
        );
        return createAuthResult(user);
    }

    @Override
    public AuthResult refresh(String token) {
        jwtProvider.isRefreshTokenValid(token);

        String username = jwtProvider.extractUsername(token);
        User user = userService.getByEmail(username);

        String accessToken = jwtProvider.generateToken(user);
        String refreshToken = jwtProvider.generateRefreshToken(username);

        return new AuthResult(accessToken, refreshToken, null);
    }

    private AuthResult createAuthResult(User user) {
        String accessToken = jwtProvider.generateToken(user);
        String refreshToken = jwtProvider.generateRefreshToken(user.getEmail());

        return new AuthResult(
                accessToken,
                refreshToken,
                UserMeResponse.fromEntity(user)
        );
    }

}
