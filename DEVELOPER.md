# Developer reference

## Requirements and build

- Minecraft: 26.2
- Java: 25
- Gradle: wrapper supplied with the repository

Build with `./gradlew clean build`. Installable JARs are written to
`deathcoords-paper/build/libs/` and `deathcoords-fabric/build/libs/`; core is
included in both and is not distributed separately.

## Commands

Both platforms register the same Brigadier tree:

```text
/deathcoords
├── version
└── last
```

Paper registers through `LifecycleEvents.COMMANDS` in
`DeathCoordsPaperPlugin#onEnable`; Fabric uses
`CommandRegistrationCallback.EVENT` in `DeathCoordsFabric#onInitializeServer`.
Paper reads its runtime version from plugin metadata, and Fabric reads it from
the `deathcoords` Fabric Loader mod container.

## Shared core and persistence

`DeathLocation` contains platform-neutral coordinates and a display-ready
dimension. `DimensionNames` humanizes custom dimension paths. `LastDeathStore`
holds one `DeathLocation` per UUID and exposes immutable snapshots.

`YamlLastDeathPersistence` loads and rewrites `last-deaths.yml` using SnakeYAML
2.6 with its safe constructor. It has no platform dependencies. It writes a
complete snapshot to a temporary file in the destination directory, closes it,
then replaces the live file with `ATOMIC_MOVE`; filesystems without atomic moves
fall back to `REPLACE_EXISTING`. Successful writes leave no temporary file.

The format is:

```yaml
players:
  123e4567-e89b-12d3-a456-426614174000:
    x: -35
    y: 72
    z: 810
    dimension: Nether
```

Bad UUIDs or incomplete individual records produce a platform warning and are
skipped without affecting valid entries. A malformed document produces an
error and disables persistence for that run, preventing the original file from
being overwritten. Save failures are logged and the in-memory record remains
available.

## Platform lifecycle

Paper stores the file at `plugins/DeathCoords/last-deaths.yml`, using the actual
plugin data folder. It loads during `onEnable`, saves synchronously after each
death, and saves again during `onDisable`.

Fabric stores the file at `config/deathcoords/last-deaths.yml`, rooted at
`FabricLoader#getConfigDir()`. It loads during server-mod initialization, saves
after each death, and saves again through `ServerLifecycleEvents.SERVER_STOPPING`.
The Fabric mod remains server-side only.

On both platforms, a death replaces the UUID's in-memory record before saving.
`/deathcoords last` reads that store and uses the same rich-component helper as
the automatic notification. SnakeYAML is relocated inside the Paper JAR and is
included as a Loom nested JAR for Fabric, so administrators install no extra
library.

## Scope

Only the latest death is retained. DeathMessages stores no names, timestamps, or
history and does not alter normal death messages, drops, XP, respawning, or
inventory handling. It adds no teleportation, configuration, client code, or
networking.
