package io.github.blackshadowhrd.deathcoords.core;

import java.util.Arrays;
import java.util.stream.Collectors;

/** Shared fallback formatting for custom dimension identifier paths. */
public final class DimensionNames {
    private DimensionNames() {
    }

    public static String fromPath(String path) {
        return Arrays.stream(path.split("[_-]+"))
            .filter(word -> !word.isEmpty())
            .map(DimensionNames::capitalize)
            .collect(Collectors.joining(" "));
    }

    private static String capitalize(String word) {
        return Character.toUpperCase(word.charAt(0)) + word.substring(1);
    }
}
