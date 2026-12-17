# Changelog — Mobweave Core

## [0.0.0-beta.1] - 2026-12-08 — Fabric 1.20.1

### Added

- **Port a Fabric 1.20.1** (Loader 0.19.5, Fabric API 0.92.6, Java 17) desde Fabric 1.21.1 `0.0.0-beta.2`, con los 13 idiomas. Primera versión de esta línea.

### Changed (respecto a Fabric 1.21.1)

- Red sin `CustomPacketPayload`/`StreamCodec` (paquetes propios con `FriendlyByteBuf`); `getAttachedOrCreate` para que el inicializador de los data attachments se ejecute; colocación de spawn con `SpawnPlacements.Type` y nuevo mixin invoker para registrar; `BlockPathTypes`, loot tables vía `getLootData()` y demás APIs de 1.20.1.
- `build` verificado. Sin probar en juego ni arrancar servidor aún.
