# MotionCraft

Client-side mod for Minecraft Java (Fabric) that adds contextual animations to the player: movement, combat, tools, emotes, and environmental reactions.

## Requirements
- Fabric Loader 0.20.1 or higher
- Fabric API
- Java 25

## Installation

1. Install Fabric Loader for Minecraft 26.3.
2. Place `motioncraft-1.3.0+26.3.jar` and Fabric API in the `mods` folder of your installation.
3. Launch the game using the Fabric profile.

The mod works on the client. If the server also has it installed, emotes are shared with nearby players; on a vanilla server, they are played locally only.

## Controls

| Key | Action |
| --- | --- |
| `M` | Open settings |
| `G` | Open the emote wheel |
| `F9` | Show or hide the debug HUD |

Keys can be changed in Options → Controls.

## Configuration

Settings are saved in `config/motioncraft.json` and can be edited in-game using `M`. The server configuration, if used, is located in `config/motioncraft-server.json`.

## Build

```bash
./gradlew build
```

The jar is generated in `build/libs/`.

## License
MIT. See `LICENSE`.
