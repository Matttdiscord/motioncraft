# MotionCraft

<div align="center">

<a href="https://modrinth.com/mod/motioncraft-a">
  <img src="https://cdn.modrinth.com/data/fDZ3JHQU/afd275734cb0bab3e56f6080a9f3c2037c1c7a8b_96.webp" alt="MotionCraft Logo" width="160">
</a>

**Client-side mod for Minecraft Java (Fabric)** that adds contextual animations to the player: movement, combat, tools, emotes, and environmental reactions.

[![Modrinth Downloads](https://img.shields.io/modrinth/dt/motioncraft-a?logo=modrinth&label=Downloads)](https://modrinth.com/mod/motioncraft-a)
[![Modrinth Version](https://img.shields.io/modrinth/v/motioncraft-a?logo=modrinth&label=Version)](https://modrinth.com/mod/motioncraft-a)

[**Download MotionCraft on Modrinth**](https://modrinth.com/mod/motioncraft-a)

</div>

## Requirements
- Fabric Loader 0.20.1 or higher
- Fabric API
- Java 25

## Download

You can download and install MotionCraft directly through **Modrinth**.

Visit our [Modrinth page](https://modrinth.com/mod/motioncraft-a) to access the available downloads and versions.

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

## Custom animations

Any clip can be overridden or added with JSON files in `config/motioncraft/animations/`. Each file holds one clip, a list of clips, or an object with a `clips` list:

```json
{
  "id": "custom_wave",
  "category": "interaction",
  "duration": 1.0,
  "loop": false,
  "keyframes": [
    { "time": 0.0, "bones": { "right_arm": { "pitch": 0 } } },
    { "time": 0.5, "easing": "sine_in_out", "bones": { "right_arm": { "pitch": -90 } } },
    { "time": 1.0, "bones": { "right_arm": { "pitch": 0 } } }
  ]
}
```

Bones: `head`, `body`, `right_arm`, `left_arm`, `right_leg`, `left_leg`. Easing: `linear`, `sine_in_out`, `quad_in_out`, `cubic_in_out`. Each keyframe accepts an optional `offset` (`x`, `y`, `z`) and clips accept an optional `configId` to share a toggle.

Reload with `/motioncraft reload` and play any clip with `/motioncraft play <id>`. Other mods can register clips at runtime with `MotionClipRegistry.shared().register(clip)`.

## Build

The main source targets Minecraft 26.3. Builds for the other supported versions live in `versions/`:

```bash
./gradlew build
./gradlew -p versions/26.1 build
./gradlew -p versions/26.2 build
./gradlew -p versions/26.4 build
```

Each jar is generated in the matching `build/libs/` directory.

## License

MIT. See `LICENSE`.
