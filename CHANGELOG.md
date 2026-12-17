# Changelog — Mobweave Core

## [0.0.0-beta.5] - 2026-12-13

### Fixed

- **Aviso de FML al cargar**: el mod ya no muestra «Mod mobweave_core uses the deprecated `logoFile` property», que obligaba a pulsar «Proceder al menú principal». En `neoforge.mods.toml`, `logoFile` pasa a `iconFile` (el icono es cuadrado, 64×64).
- Sin cambios de código. `build` y `runServer` verificados (sin el aviso); sin probar en juego.

## [0.0.0-beta.4] - 2026-12-08

### Changed

- **Mensajes traducibles**: los avisos de las criaturas domesticadas («está sentado», «está deambulando», «te sigue») ya no están fijos en inglés; usan las claves `mobweave_core.message.sitting`, `.wandering` y `.following` en los 13 idiomas.
- Sin otros cambios de código. `build` verificado; sin probar en juego.

## [0.0.0-beta.3] - 2026-12-01

### Fixed

- **No arrancaba en NeoForge 26.3.0.77 y posteriores** (`NoSuchFieldError: ModConfig$Type COMMON`): desde FML 12.0.12 los tipos de config son `LOCAL/CLIENT/SYNCED/STARTUP`. La config se registra ahora como `LOCAL`, el equivalente del antiguo `COMMON` (fichero en `config/`, se carga y recarga igual).

### Changed

- **NeoForge 26.3.0.115** (antes `26.3.0.26-beta`, subida autorizada por el usuario); plugin `moddev` 2.0.147 sin cambios. Rama nueva `minecraft/26.3/neoforge-26.3.0.115/production`; el JAR pasa a `mobweave_core-26.3-neoforge-26.3.0.115-<versión>.jar`. Ya no carga en NeoForge anteriores a 26.3.0.115.
- `build` verificado. Sin probar `runServer` ni en juego.

## [0.0.0-beta.2] - 2026-11-20

### Fixed

- **Entradas de spawn extra de la config** (`extraEntries.mobSpawns`): nunca se cargaban. La config se registraba directamente en `MobweaveCore` sin pasar por `MWConfig.register`, y este además escuchaba `ModConfigEvent` en el bus del juego en lugar del bus del mod. Ahora `MWConfig.register(modContainer, modEventBus)` registra la config y sus listeners de carga/recarga en el bus del mod, como en Forge, así que las entradas se leen al cargar la config y el registro de spawns se reconstruye al recargarla.
- `build` y `runServer` verificados con una entrada de prueba en la config (se lee al arrancar). Sin probar en juego.

## [0.0.0-beta.1] - 2026-11-20 — NeoForge 26.3

### Added

- **Port a NeoForge 26.3** (Minecraft 26.3, NeoForge 26.3.0.26-beta, Java 25, plugin `moddev` 2.0.147 como el resto de ramas 26.3) desde la rama NeoForge 26.2, que parte de 26.1.2 y esta de NeoForge 1.21.1 `0.0.0-beta.5`; con los 13 idiomas y la pantalla de configuración. Primera versión de esta línea.

### Changed (respecto a 1.21.1)

- 26.2 y 26.3: Minecraft elimina la interfaz `FlyingAnimal`; `MMBird`, `MMFlyingBug`, `MMFlyingCreature` y `MMFlyingMob` ya no la implementan y mantienen `isFlying()` como método normal (igual que el loro vanilla).
- 26.2 y 26.3: el constructor de `MobCategory` añade una abreviatura de depuración; `enumextensions.json` usa `MWM`, `MWP`, `MWW` y `MWL` para las 4 categorías propias.
- APIs de 26.1.2: `Identifier` en lugar de `ResourceLocation`, `ValueOutput`/`ValueInput` para guardar entidades (misma clave `Variant`), `hurtServer`, `EntitySpawnReason`, partículas con `RandomSource`, capa de variantes con render states (`submit` + modificador de render state que guarda la entidad).
- Ítems: desde 1.21.2 cada ítem necesita su id antes de construirse. Nuevo `registerItem(String, Function<Item.Properties, Item>)` en `MWRegistries` y `MMItemRegistry`, usado por `registerMMItem`, `registerFood` y los huevos de spawn; el `registerItem` con `Supplier` se mantiene, pero el proveedor debe llamar a `setId`.
- Huevos de spawn: el tipo de entidad va en un componente de datos; los colores de fondo/frente ya no existen y se ignoran.
- Tinte de bloques en `ColorUtil`: solo según el estado del bloque (la API de tinte por bioma/mundo ya no está expuesta).
- Distancia al spawn en `MWWorldSpawner`: usa los datos de reaparición del nivel (`getRespawnData`).
- Quitadas las anotaciones `@OnlyIn`: en 26.x ya no eliminan nada y NeoForge las marca como error en el log.
- `build` y `runServer` verificados (arranque limpio). Sin probar en juego.
