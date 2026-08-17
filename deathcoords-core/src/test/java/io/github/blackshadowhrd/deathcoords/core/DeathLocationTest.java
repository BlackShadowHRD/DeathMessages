package io.github.blackshadowhrd.deathcoords.core;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class DeathLocationTest {
    @ParameterizedTest
    @CsvSource({
        "0, 64, 0, Overworld, 'You died at 0, 64, 0 in the Overworld.'",
        "143, 67, -928, Nether, 'You died at 143, 67, -928 in the Nether.'",
        "-13, -5, -1, End, 'You died at -13, -5, -1 in the End.'"
    })
    void formatsExactPlainTextMessage(int x, int y, int z, String dimension, String expected) {
        assertEquals(expected, new DeathLocation(x, y, z, dimension).plainTextMessage());
    }

    @Test
    void formatsClipboardCoordinates() {
        assertEquals("143 67 -928", new DeathLocation(143, 67, -928, "Nether").clipboardText());
    }

    @ParameterizedTest
    @CsvSource({
        "dark_forest, Dark Forest",
        "moon, Moon",
        "crystal-caverns, Crystal Caverns"
    })
    void humanizesCustomDimensionPaths(String path, String expected) {
        assertEquals(expected, DimensionNames.fromPath(path));
    }
}
