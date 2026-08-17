package io.github.blackshadowhrd.deathcoords.core;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.UUID;
import org.junit.jupiter.api.Test;

class LastDeathStoreTest {
    private static final UUID PLAYER_A = UUID.fromString("11111111-1111-1111-1111-111111111111");
    private static final UUID PLAYER_B = UUID.fromString("22222222-2222-2222-2222-222222222222");

    private final LastDeathStore store = new LastDeathStore();

    @Test
    void isInitiallyEmptyForUnseenPlayer() {
        assertTrue(store.get(PLAYER_A).isEmpty());
    }

    @Test
    void recordsLocation() {
        DeathLocation location = new DeathLocation(143, 67, -928, "Overworld");
        store.record(PLAYER_A, location);
        assertEquals(location, store.get(PLAYER_A).orElseThrow());
    }

    @Test
    void replacesPreviousLocation() {
        DeathLocation current = new DeathLocation(-13, -5, -1, "End");
        store.record(PLAYER_A, new DeathLocation(143, 67, -928, "Overworld"));
        store.record(PLAYER_A, current);
        assertEquals(current, store.get(PLAYER_A).orElseThrow());
    }

    @Test
    void isolatesPlayers() {
        DeathLocation locationA = new DeathLocation(1, 2, 3, "Overworld");
        DeathLocation locationB = new DeathLocation(4, 5, 6, "Nether");
        store.record(PLAYER_A, locationA);
        store.record(PLAYER_B, locationB);
        assertEquals(locationA, store.get(PLAYER_A).orElseThrow());
        assertEquals(locationB, store.get(PLAYER_B).orElseThrow());
    }
}
