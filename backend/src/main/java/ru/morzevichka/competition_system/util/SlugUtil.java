package ru.morzevichka.competition_system.util;

import java.util.Locale;

public class SlugUtil {

    public static String generateCompetitionSlug(String name) {
        return name
                .toLowerCase(Locale.ROOT)
                .replace(" ", "-")
                .replace("/", "");
    }
}
