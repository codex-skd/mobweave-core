# Changelog — Mobweave Core

## [0.0.0-beta.3] - 2026-12-26

### Fixed

- **El JAR vuelve a llevar el código del mod**: el fichero de la 0.0.0-beta.2 se publicó sin ninguna clase Java y no funcionaba.
- `build.gradle`: `compileJava` depende ahora de `processResources`. Las dos tareas escriben en la misma carpeta y, en el orden contrario, se borraban las clases ya compiladas.
- Sin cambios de comportamiento. `build` verificado (88 clases en el JAR); sin probar en juego.

## [0.0.0-beta.2] - 2026-12-08

### Changed

- **Mensajes traducibles**: los avisos de las criaturas domesticadas («está sentado», «está deambulando», «te sigue») ya no están fijos en inglés; usan las claves `mobweave_core.message.sitting`, `.wandering` y `.following` en los 13 idiomas.
- Sin otros cambios de código. `build` verificado; sin probar en juego.

## [0.0.0-beta.1] - 2026-11-20 — Forge 1.21.1

### Added

- **Port a MinecraftForge 1.21.1** (Forge 52.1.16, Java 21, ForgeGradle 6) desde NeoForge 1.21.1 `0.0.0-beta.5`, con los 13 idiomas. Primera versión de esta línea.

### Changed (respecto a NeoForge 1.21.1)

- Categorías de criatura propias con `MobCategory.create(...)` (enum extensible de Forge) en lugar de `enumextensions.json`; mismos ids y límites.
- Domesticación y variantes como **capabilities** de Forge (`AttachCapabilitiesEvent`, serializadas con el mismo codec) en lugar de data attachments; mismas clases y métodos públicos.
- Red con `SimpleChannel`; configuración con `ForgeConfigSpec` (mismas claves). Los listeners de carga de la configuración se registran en el bus del mod, así que en Forge las entradas extra de spawn (`extraEntries.mobSpawns`) sí se cargan.
- **Sin pantalla de configuración**: Forge no genera una; las claves de idioma se mantienen.
- `SpawnClusterSizeEvent` no existe en Forge: el tamaño de grupo lo limita solo `MWWorldSpawner`.
- Partículas de llama y rotura reescritas sobre las clases base accesibles de Forge (mismo aspecto).
- Quitados `neoforge.mods.toml` y `enumextensions.json` (con permiso del usuario); nuevo `META-INF/mods.toml`.
- `build` y `runServer` verificados (arranque limpio). Sin probar en juego.
