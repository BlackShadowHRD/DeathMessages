# DeathMessages Paper Plugin

DeathMessages is a small Paper plugin that sends a private message to a player when they die, showing the block coordinates of their death.

Current message format:

```text
You died at <x>, <y>, <z>.
```

## Requirements

- Paper API `26.2`
- Java 25

## Building

From the repository root:

```bash
./gradlew :paper:build
```

The plugin jar is created at:

```text
paper/build/libs/DeathMessages-1.0+26.2.jar
```

## Installation

1. Build the plugin jar.
2. Copy `paper/build/libs/DeathMessages-1.0+26.2.jar` into your Paper server's `plugins` directory.
3. Restart the server.

## Behavior

- Listens for `PlayerDeathEvent`.
- Sends the message only to the player who died.
- Uses block coordinates from the player's death location.
- Does not broadcast the coordinates to other players.
