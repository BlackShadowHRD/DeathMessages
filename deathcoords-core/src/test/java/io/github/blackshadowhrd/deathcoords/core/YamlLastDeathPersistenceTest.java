package io.github.blackshadowhrd.deathcoords.core;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class YamlLastDeathPersistenceTest {
    private static final UUID PLAYER_A = UUID.fromString("123e4567-e89b-12d3-a456-426614174000");
    private static final UUID PLAYER_B = UUID.fromString("987e6543-e21b-45d3-b654-426614174999");

    @TempDir
    Path directory;

    @Test
    void loadsEmptyWhenFileDoesNotExist() throws Exception {
        assertTrue(persistence().load(message -> {}).isEmpty());
    }

    @Test
    void savesAndLoadsOnePlayer() throws Exception {
        DeathLocation location = new DeathLocation(143, 67, -928, "Overworld");
        persistence().save(Map.of(PLAYER_A, location));
        assertEquals(location, persistence().load(message -> {}).get(PLAYER_A));
    }

    @Test
    void overwrittenPlayerHasOnlyLatestLocation() throws Exception {
        LastDeathStore store = new LastDeathStore();
        store.record(PLAYER_A, new DeathLocation(100, 64, 200, "Overworld"));
        store.record(PLAYER_A, new DeathLocation(-35, 72, 810, "Nether"));
        persistence().save(store.snapshot());

        Map<UUID, DeathLocation> loaded = persistence().load(message -> {});
        assertEquals(1, loaded.size());
        assertEquals(new DeathLocation(-35, 72, 810, "Nether"), loaded.get(PLAYER_A));
    }

    @Test
    void roundTripsMultipleIsolatedPlayers() throws Exception {
        Map<UUID, DeathLocation> expected = Map.of(
            PLAYER_A, new DeathLocation(143, 67, -928, "Overworld"),
            PLAYER_B, new DeathLocation(-13, -5, -928, "Dark Forest")
        );
        persistence().save(expected);
        assertEquals(expected, persistence().load(message -> {}));
    }

    @Test
    void roundTripsNegativeCoordinatesAndAllDimensionNames() throws Exception {
        Map<UUID, DeathLocation> expected = new LinkedHashMap<>();
        expected.put(UUID.fromString("00000000-0000-0000-0000-000000000001"), new DeathLocation(-13, -5, -928, "Overworld"));
        expected.put(UUID.fromString("00000000-0000-0000-0000-000000000002"), new DeathLocation(-13, -5, -928, "Nether"));
        expected.put(UUID.fromString("00000000-0000-0000-0000-000000000003"), new DeathLocation(-13, -5, -928, "End"));
        expected.put(UUID.fromString("00000000-0000-0000-0000-000000000004"), new DeathLocation(-13, -5, -928, "Dark Forest"));
        persistence().save(expected);
        assertEquals(expected, persistence().load(message -> {}));
    }

    @Test
    void skipsMalformedUuidButLoadsValidEntry() throws Exception {
        Files.writeString(file(), """
            players:
              not-a-valid-uuid:
                x: 12
                y: 64
                z: 90
                dimension: Overworld
              123e4567-e89b-12d3-a456-426614174000:
                x: 143
                y: 67
                z: -928
                dimension: Nether
            """);
        List<String> warnings = new ArrayList<>();
        Map<UUID, DeathLocation> loaded = persistence().load(warnings::add);

        assertEquals(new DeathLocation(143, 67, -928, "Nether"), loaded.get(PLAYER_A));
        assertFalse(warnings.isEmpty());
    }

    @Test
    void skipsRecordWithMissingField() throws Exception {
        Files.writeString(file(), """
            players:
              123e4567-e89b-12d3-a456-426614174000:
                x: 143
                y: 67
                dimension: Overworld
            """);
        List<String> warnings = new ArrayList<>();
        Map<UUID, DeathLocation> loaded = persistence().load(warnings::add);

        assertTrue(loaded.isEmpty());
        assertFalse(warnings.isEmpty());
    }

    @Test
    void writesHumanReadableYamlWithUuidKeys() throws Exception {
        persistence().save(Map.of(PLAYER_A, new DeathLocation(-35, 72, 810, "Nether")));
        String yaml = Files.readString(file());
        assertTrue(yaml.contains("players:"));
        assertTrue(yaml.contains(PLAYER_A + ":"));
        assertTrue(yaml.contains("x: -35"));
        assertTrue(yaml.contains("dimension: Nether"));
    }

    private YamlLastDeathPersistence persistence() {
        return new YamlLastDeathPersistence(file());
    }

    private Path file() {
        return directory.resolve("last-deaths.yml");
    }
}
