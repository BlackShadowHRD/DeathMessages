# DeathMessages Fabric Mod

DeathMessages is a small server-side Fabric mod that sends a private message to a player when they die, showing the block coordinates of their death.

Current message format:

```text
You died at <x>, <y>, <z>.
```

## Requirements

- Minecraft `26.2`
- Fabric Loader `0.19.3` or newer
- Fabric API for Minecraft `26.2`
- Java 25

## Building

From the repository root:

```bash
./gradlew :fabric:build
```

The mod jar is created at:

```text
fabric/build/libs/DeathMessages-1.0+26.2.jar
```

## Installation

1. Build the mod jar.
2. Copy `fabric/build/libs/DeathMessages-1.0+26.2.jar` into your Fabric server's `mods` directory.
3. Make sure Fabric API is also installed in the server's `mods` directory.
4. Restart the server.

## Behavior

- Listens for Fabric API's server living-entity death event.
- Handles player deaths only.
- Sends the message only to the player who died.
- Uses block coordinates from the player's death position.
- Does not broadcast the coordinates to other players.
