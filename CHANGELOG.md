# Changelog — Mobweave Core

## [0.0.0-beta.1] - 2026-12-08 — Forge 1.20.1

### Added

- **Port a MinecraftForge 1.20.1** (Forge 47.4.23, Java 17, ModDevGradle legacy) desde Forge 1.21.1 `0.0.0-beta.2`, con los 13 idiomas. Primera versión de esta línea.

### Changed (respecto a Forge 1.21.1)

- Red con `SimpleChannel` y capabilities de Forge 1.20.1; adaptadas las APIs de spawn, colocación, rutas (`BlockPathTypes`), render y loot tables a 1.20.1.
- `build` y `runServer` verificados (arranque limpio, «Done» sin errores). Sin probar en juego.
