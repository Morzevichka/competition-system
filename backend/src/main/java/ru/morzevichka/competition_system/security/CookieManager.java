package ru.morzevichka.competition_system.security;

import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class CookieManager {

    private final JwtProperties jwtProperties;

    @Value("${application.security.cookie.secure:false}")
    private boolean secure;

    @Value("${application.security.cookie.same-site:Lax}")
    private String sameSite;

    public void clearAccessCookie(HttpServletResponse response) {
        response.addCookie(createClearCookie("accessToken"));
    }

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
        cookie.setSecure(secure);
        cookie.setAttribute("SameSite", sameSite);
        cookie.setPath("/");
        cookie.setMaxAge(maxAge);
        return cookie;
    }

    private Cookie createClearCookie(String name) {
        return createCookie(name, "", 0);
    }
}
