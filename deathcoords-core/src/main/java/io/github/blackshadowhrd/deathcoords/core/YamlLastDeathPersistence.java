package io.github.blackshadowhrd.deathcoords.core;

import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.charset.StandardCharsets;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.UUID;
import java.util.function.Consumer;
import org.yaml.snakeyaml.DumperOptions;
import org.yaml.snakeyaml.LoaderOptions;
import org.yaml.snakeyaml.Yaml;
import org.yaml.snakeyaml.constructor.SafeConstructor;
import org.yaml.snakeyaml.representer.Representer;
import org.yaml.snakeyaml.error.YAMLException;

/** Reads and atomically rewrites the last-death YAML document. */
public final class YamlLastDeathPersistence {
    private final Path file;

    public YamlLastDeathPersistence(Path file) {
        this.file = file;
    }

    public Map<UUID, DeathLocation> load(Consumer<String> warningLogger) throws IOException {
        Files.createDirectories(file.toAbsolutePath().getParent());
        if (Files.notExists(file)) {
            return Map.of();
        }

        Object document;
        try (Reader reader = Files.newBufferedReader(file, StandardCharsets.UTF_8)) {
            document = yaml().load(reader);
        } catch (YAMLException exception) {
            throw new IOException("Malformed YAML in " + file, exception);
        }

        if (document == null) {
            return Map.of();
        }
        if (!(document instanceof Map<?, ?> root)) {
            throw new IOException("Expected a YAML mapping at the document root in " + file);
        }

        Object playersValue = root.get("players");
        if (playersValue == null) {
            return Map.of();
        }
        if (!(playersValue instanceof Map<?, ?> players)) {
            throw new IOException("Expected 'players' to be a YAML mapping in " + file);
        }

        Map<UUID, DeathLocation> loaded = new LinkedHashMap<>();
        for (Map.Entry<?, ?> entry : players.entrySet()) {
            String key = String.valueOf(entry.getKey());
            try {
                UUID playerId = UUID.fromString(key);
                if (!(entry.getValue() instanceof Map<?, ?> fields)) {
                    throw new IllegalArgumentException("record is not a mapping");
                }
                int x = integerField(fields, "x");
                int y = integerField(fields, "y");
                int z = integerField(fields, "z");
                String dimension = stringField(fields, "dimension");
                loaded.put(playerId, new DeathLocation(x, y, z, dimension));
            } catch (IllegalArgumentException exception) {
                warningLogger.accept("Skipping invalid last-death entry '" + key + "': " + exception.getMessage());
            }
        }
        return Map.copyOf(loaded);
    }

    public void save(Map<UUID, DeathLocation> deaths) throws IOException {
        Path directory = file.toAbsolutePath().getParent();
        Files.createDirectories(directory);

        Map<String, Object> players = new LinkedHashMap<>();
        deaths.entrySet().stream()
            .sorted(Map.Entry.comparingByKey())
            .forEach(entry -> players.put(entry.getKey().toString(), fields(entry.getValue())));
        Map<String, Object> root = Map.of("players", players);

        Path temporary = Files.createTempFile(directory, "last-deaths-", ".tmp");
        try {
            try (Writer writer = Files.newBufferedWriter(temporary, StandardCharsets.UTF_8)) {
                yaml().dump(root, writer);
            }
            replace(temporary, file);
        } finally {
            Files.deleteIfExists(temporary);
        }
    }

    private static Map<String, Object> fields(DeathLocation location) {
        Map<String, Object> fields = new LinkedHashMap<>();
        fields.put("x", location.x());
        fields.put("y", location.y());
        fields.put("z", location.z());
        fields.put("dimension", location.dimension());
        return fields;
    }

    private static int integerField(Map<?, ?> fields, String name) {
        Object value = fields.get(name);
        if (!(value instanceof Number number)
            || number.longValue() < Integer.MIN_VALUE
            || number.longValue() > Integer.MAX_VALUE
            || number.doubleValue() != number.longValue()) {
            throw new IllegalArgumentException("missing or invalid integer field '" + name + "'");
        }
        return number.intValue();
    }

    private static String stringField(Map<?, ?> fields, String name) {
        Object value = fields.get(name);
        if (!(value instanceof String text) || text.isBlank()) {
            throw new IllegalArgumentException("missing or invalid string field '" + name + "'");
        }
        return text;
    }

    private static void replace(Path temporary, Path target) throws IOException {
        try {
            Files.move(temporary, target, StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
        } catch (AtomicMoveNotSupportedException exception) {
            Files.move(temporary, target, StandardCopyOption.REPLACE_EXISTING);
        }
    }

    private static Yaml yaml() {
        DumperOptions dumperOptions = new DumperOptions();
        dumperOptions.setDefaultFlowStyle(DumperOptions.FlowStyle.BLOCK);
        dumperOptions.setPrettyFlow(true);
        LoaderOptions loaderOptions = new LoaderOptions();
        return new Yaml(new SafeConstructor(loaderOptions), new Representer(dumperOptions), dumperOptions, loaderOptions);
    }
}
