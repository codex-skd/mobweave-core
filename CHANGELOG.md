# Changelog — Mobweave Core

## 0.0.0-beta.1 (sin publicar)

- Port de Multi Mob Core 1.0.4 (1.12.2, Daveyx0, CC BY-NC 3.0) a NeoForge 1.21.1, ~7.400 líneas: tipos de criatura propios (extensiones de enum de `MobCategory` + colocación `IN_LAVA`), entidades base (pájaro, insecto volador, criatura voladora, mob volador, saltador, criatura nadadora), 14 goals de IA, domesticación y variantes como data attachments con sincronización por red, partículas y capa de variantes, sistema de spawn propio con API pública (`MWSpawnAPI`), ítems base, `ColorUtil` y utilidades, config y lang.
- `build` y `runServer` verificados (el servidor arranca limpio). **No probado con criaturas reales**: al ser una librería, el comportamiento (IA, domesticación, spawn) solo se puede probar con un mod consumidor, es decir, Primitive Mobs.
- No portado: integraciones con Dynamic Trees y Just Enough Resources (sin equivalente en 1.21), GUI de config de Forge, proxy común y proveedor de capabilities (obsoletos con data attachments), gestor de modelos de ítem.
- Cambios respecto al original: el spawn usa un spawner propio por tick (las listas de spawn de bioma son datos en 1.21); las secciones de config por entrada se sustituyen por la lista `nombre#entidad`; los ids de las extensiones de enum van prefijados con `mobweave_core`.

## [0.0.0-beta.7] - 2026-12-08

### Changed

- **Mensajes traducibles**: los avisos de las criaturas domesticadas («está sentado», «está deambulando», «te sigue») ya no están fijos en inglés; usan las claves `mobweave_core.message.sitting`, `.wandering` y `.following` en los 13 idiomas.
- Sin otros cambios de código. `build` verificado; sin probar en juego.

## [0.0.0-beta.6] - 2026-11-20

### Fixed

- **Entradas de spawn extra de la config** (`extraEntries.mobSpawns`): nunca se cargaban. La config se registraba directamente en `MobweaveCore` sin pasar por `MWConfig.register`, y este además escuchaba `ModConfigEvent` en el bus del juego en lugar del bus del mod. Ahora `MWConfig.register(modContainer, modEventBus)` registra la config y sus listeners de carga/recarga en el bus del mod, como en Forge, así que las entradas se leen al cargar la config y el registro de spawns se reconstruye al recargarla.
- `build` y `runServer` verificados con una entrada de prueba en la config (se lee al arrancar). Sin probar en juego.

## [0.0.0-beta.5] - 2026-11-20

### Added

- **Traducciones (pauta de 12 idiomas)**: `es_es`, `es_mx`, `pt_br`, `fr_fr`, `de_de`, `it_it`, `ru_ru`, `pl_pl`, `ja_jp`, `ko_kr`, `zh_cn` y `zh_tw` (traducidas con OpenCode y revisadas).
- **Pantalla de configuración**: se registra la pantalla generada por NeoForge (`IConfigScreenFactory` + `ConfigurationScreen`) en `MMClientSetup`; hasta ahora los textos de configuración no se veían en ningún sitio.
- `en_us` pasa de 14 a 32 claves: títulos de las 2 secciones (`mobweave_core.configuration.additionalSpawningOptions` / `.extraEntries`, que NeoForge pide para las subsecciones) y un `.tooltip` por opción y sección, con el texto de los comentarios del config.

## [0.0.0-beta.4] - 2026-10-30

### Changed

- **Variables de CurseForge**: `docs/curseforge/project_vars.md` pasa a `docs/curseforge/project.env` (formato env: `PROJECT_ID`, `GAME_VERSIONS`, `RELEASE_TYPE`, `RELATIONS`). La documentación genérica se centraliza en `codex-docs/reference/CURSEFORGE.md` y los scripts de subida y consulta leen el nuevo fichero.
- **Sin cambios en el mod**: solo documentación y tooling. Versión **exenta de subida a CurseForge** (no hay JAR nuevo que publicar); se versiona por ser un cambio de proceso importante.

## [0.0.0-beta.3] - 2026-10-29

### Changed

- **Tokens de CurseForge**: el token de subida y la clave Core ya no se guardan en `docs/curseforge/project_vars.md`; se leen de las variables de entorno de usuario `API_MOD_UPLOAD_CURSEFORGE` y `API_MOD_GET_CURSEFORGE`. Los scripts de subida y consulta se han adaptado y la documentación se ha actualizado.
- **Sin cambios en el mod**: solo documentación y tooling. Versión **exenta de subida a CurseForge** (no hay JAR nuevo que publicar); se versiona por ser un cambio de proceso importante.
