package ru.morzevichka.competition_system.security;

import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class CookieManager {

    private final JwtProperties jwtProperties;

    public void addAuthCookie(HttpServletResponse response, String accessToken, String refreshToken) {
        response.addCookie(createCookie(
                "accessToken",
                accessToken,
                Math.toIntExact(jwtProperties.getAccessExpiration() / 1000)
        ));
        response.addCookie(createCookie(
                "refreshToken",
                refreshToken,
                Math.toIntExact(jwtProperties.getRefreshExpiration() / 1000)
        ));
    }

    public void clearAuthCookie(HttpServletResponse response) {
        response.addCookie(createClearCookie("accessToken"));
        response.addCookie(createClearCookie("refreshToken"));
    }

    private Cookie createCookie(String name, String value, Integer maxAge) {
        Cookie cookie = new Cookie(name, value);
        cookie.setHttpOnly(true);
        cookie.setSecure(false);
        cookie.setPath("/");
        cookie.setMaxAge(maxAge);
        return cookie;
    }

    private Cookie createClearCookie(String name) {
        Cookie cookie = new Cookie(name, "");
        cookie.setHttpOnly(true);
        cookie.setPath("/");
        cookie.setMaxAge(0);
        return cookie;
    }
}
