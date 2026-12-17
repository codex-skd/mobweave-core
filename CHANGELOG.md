# Changelog — Mobweave Core

## [0.0.0-beta.2] - 2026-12-08

### Changed

- **Mensajes traducibles**: los avisos de las criaturas domesticadas («está sentado», «está deambulando», «te sigue») ya no están fijos en inglés; usan las claves `mobweave_core.message.sitting`, `.wandering` y `.following` en los 13 idiomas.
- Sin otros cambios de código. `build` verificado; sin probar en juego.

## [0.0.0-beta.1] - 2026-11-20 — Fabric 1.21.1

### Added

- **Port a Fabric 1.21.1** (Fabric Loader 0.19.5, Fabric API 0.116.17+1.21.1, Java 21) desde NeoForge 1.21.1 `0.0.0-beta.5`, con los 13 idiomas. Primera versión de esta línea. Requiere Fabric API.

### Changed (respecto a NeoForge 1.21.1)

- **Categorías de criatura**: Fabric no puede extender enums, así que `MobCategoryMixin` añade los 4 valores a `MobCategory` (mismos ids y límites). `MobCategory.CODEC` no conoce estos valores.
- Domesticación y variantes con la **API de data attachments de Fabric** (mismo codec, persistentes); red con `PayloadTypeRegistry` + `ServerPlayNetworking`/`ClientPlayNetworking`; `PlayerEvent.StartTracking` → `EntityTrackingEvents.START_TRACKING`.
- Configuración en `config/mobweave_core.json` (mismas claves y valores por defecto). **Sin pantalla de configuración**: Fabric no genera una y no se añade Mod Menu.
- Eventos de spawn de NeoForge (comprobación de posición, tamaño de grupo) integrados en el spawner propio (`MWWorldSpawner`); el spawn natural vanilla ya no recibe esos ajustes. Bloqueo de despawn con `MobDespawnMixin`.
- Mixins accesores en lugar de los access transformers de NeoForge (`Mob.goalSelector/targetSelector`, `Minecraft.itemColors`, `SpriteContents`, `Particle.gravity`).
- Partículas: la llama grande usa un sprite set con la textura vanilla de la llama (`particles/large_flame.json`).
- Quitados `neoforge.mods.toml` y `enumextensions.json` (con permiso del usuario); nuevos `fabric.mod.json` y `mobweave_core.mixins.json`.
- `build` y `runServer` verificados (arranque limpio, las 4 categorías presentes). Sin probar en juego.
