# Changelog — Mobweave Core

## [0.0.0-beta.2] - 2026-12-08

### Changed

- **Mensajes traducibles**: los avisos de las criaturas domesticadas («está sentado», «está deambulando», «te sigue») ya no están fijos en inglés; usan las claves `mobweave_core.message.sitting`, `.wandering` y `.following` en los 13 idiomas.
- Sin otros cambios de código. `build` verificado; sin probar en juego.

## [0.0.0-beta.1] - 2026-11-20 — Forge 26.3

### Added

- **Port a MinecraftForge 26.3** (Forge 66.0.11, Java 25, ForgeGradle 7) desde la rama Forge 26.1.2 (que parte de Forge 1.21.1), con los cambios de Minecraft ya aplicados en NeoForge y los 13 idiomas. Primera versión de esta línea.
- 26.3: Minecraft elimina la interfaz `FlyingAnimal` (las 4 clases voladoras mantienen `isFlying()` como método normal) y `MobCategory.create` añade una abreviatura de depuración (`MWM`, `MWP`, `MWW`, `MWL`).
- Forge 26.x: EventBus 7 (`XEvent.BUS`, cancelación devolviendo `boolean`), `BusGroup`, capabilities con `@AutoRegisterCapability` y `AttachCapabilitiesEvent.Entities`, `GameRules` nuevos, codecs de los handlers como `MapCodec`.
- Capa de variantes: Forge 26.1.2 no permite guardar la entidad en el render state; se recupera por tipo y posición entre las entidades con variante, con una lista que se calcula una vez por frame.
- Ítems con id antes de construirse (`Item.Properties.setId`); huevos de spawn sin colores (ya no existen); `MMFlyingBug` hereda de `Mob` porque `FlyingMob` desapareció.

### Changed (respecto a NeoForge 1.21.1)

- Categorías de criatura propias con `MobCategory.create(...)` (enum extensible de Forge) en lugar de `enumextensions.json`; mismos ids y límites.
- Domesticación y variantes como **capabilities** de Forge (`AttachCapabilitiesEvent`, serializadas con el mismo codec) en lugar de data attachments; mismas clases y métodos públicos.
- Red con `SimpleChannel`; configuración con `ForgeConfigSpec` (mismas claves). Los listeners de carga de la configuración se registran en el bus del mod, así que en Forge las entradas extra de spawn (`extraEntries.mobSpawns`) sí se cargan.
- **Sin pantalla de configuración**: Forge no genera una; las claves de idioma se mantienen.
- `SpawnClusterSizeEvent` no existe en Forge: el tamaño de grupo lo limita solo `MWWorldSpawner`.
- Partículas de llama y rotura reescritas sobre las clases base accesibles de Forge (mismo aspecto).
- Quitados `neoforge.mods.toml` y `enumextensions.json` (con permiso del usuario); nuevo `META-INF/mods.toml`.
- `build` y `runServer` verificados (arranque limpio). Sin probar en juego.
