package ru.morzevichka.competition_system.security;

import org.springframework.security.core.Authentication;

import java.util.Set;

public class Authentications {

    public static boolean hasAuthority(Authentication authentication, String... authorities) {
        if (authentication == null) {
            return false;
        }

        Set<String> authoritySet = Set.of(authorities);

        return authentication.getAuthorities().stream()
                .anyMatch(a -> authoritySet.contains(a.getAuthority()));
    }
}
