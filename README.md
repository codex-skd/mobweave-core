# Mobweave Core

A port of **Multi Mob Core** for **NeoForge, Forge and Fabric** on Minecraft **1.20.1, 1.21.1, 26.1.2, 26.2 and 26.3**: a base
library for mob mods, with creature base classes (flying, swimming, jumping, bird), reusable AI goals, taming and
variant systems, a configurable spawn system and utilities. It does nothing on its own; other mods build on it.

> **Status: beta.** Every loader and version builds and starts a dedicated server cleanly; behaviour with real creatures
> is not tested yet. See `CHANGELOG.md` (Spanish) for the per-branch details.

## Configuration and languages

One common config file (additional spawner settings and extra spawn entries):

- **NeoForge:** `config/mobweave_core-common.toml`, also editable in game from **Mods → Mobweave Core → Config**.
- **Forge:** `config/mobweave_core-common.toml` (no in-game config screen).
- **Fabric:** `config/mobweave_core.json` (no in-game config screen).

The config texts and the tamed-creature chat messages (sitting, wandering, following) are available in English, Spanish (Spain and Mexico), Portuguese (Brazil), French, German, Italian,
Russian, Polish, Japanese, Korean, Simplified Chinese and Traditional Chinese.

## Attribution

Mobweave Core is a port of **Multi Mob Core** by **Daveyx0**, originally for Minecraft 1.12.2. **The original work has
been modified**: it was ported to NeoForge, Forge and Fabric for current Minecraft versions and adapted to current APIs.
This port is unofficial and is not affiliated with or endorsed by the original author. See `NOTICE`.

## License

[Creative Commons Attribution-NonCommercial 3.0 Unported](https://creativecommons.org/licenses/by-nc/3.0/), like the
original. See `LICENSE`. **Non-commercial use only.**

## Requirements

| Minecraft | NeoForge | Forge | Fabric | Java |
|---|---|---|---|---|
| 1.20.1 | — | 47.4.23+ | Loader 0.19.5+ and Fabric API | 17 |
| 1.21.1 | 21.1.259+ | 52.1.16+ | Loader 0.19.5+ and Fabric API | 21 |
| 26.1.2 | 26.1.2.76+ | 64.1.4+ | Loader 0.19.5+ and Fabric API | 25 |
| 26.2 | 26.2.0.57+ | 65.1.4+ | Loader 0.19.5+ and Fabric API | 25 |
| 26.3 | 26.3.0.115+ | 66.0.11+ | Loader 0.19.5+ and Fabric API | 25 |

Each loader and Minecraft version lives in its own `minecraft/<mc>/<loader>-<version>/production` branch.
