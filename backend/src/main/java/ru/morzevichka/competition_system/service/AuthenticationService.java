package ru.morzevichka.competition_system.service;

import jakarta.servlet.http.HttpServletResponse;
import ru.morzevichka.competition_system.dto.auth.LoginRequest;
import ru.morzevichka.competition_system.dto.auth.RegisterRequest;
import ru.morzevichka.competition_system.dto.internal.AuthResult;

public interface AuthenticationService {

    AuthResult login(LoginRequest body);

    AuthResult register(RegisterRequest body);

    AuthResult refresh(String token);

    void clearAuthCookie(HttpServletResponse response);

    void addAuthCookie(HttpServletResponse response, String accessToken, String refreshToken);
}
