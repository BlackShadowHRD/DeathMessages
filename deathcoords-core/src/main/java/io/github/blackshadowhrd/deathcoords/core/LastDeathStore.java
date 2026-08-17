package io.github.blackshadowhrd.deathcoords.core;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

/** Stores each player's latest death for the lifetime of the server process. */
public final class LastDeathStore {
    private final Map<UUID, DeathLocation> deaths = new HashMap<>();

    public void record(UUID playerId, DeathLocation location) {
        deaths.put(playerId, location);
    }

    public void replaceAll(Map<UUID, DeathLocation> loaded) {
        deaths.clear();
        deaths.putAll(loaded);
    }

    public Map<UUID, DeathLocation> snapshot() {
        return Map.copyOf(deaths);
    }

    public Optional<DeathLocation> get(UUID playerId) {
        return Optional.ofNullable(deaths.get(playerId));
    }
}
