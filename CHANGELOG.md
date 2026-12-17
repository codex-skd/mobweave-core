# Changelog — Mobweave Core

## [0.0.0-beta.3] - 2026-12-15

### Fixed

- **Fallo al arrancar con mods que usan el spawn personalizado** (por ejemplo, Primitive Menagerie en Fabric): el servidor se caía con «Illegal classload request for SpawnPlacementsAccessorMixin». La clase mixin se llamaba directamente desde `MWSpawnerEventHandler`; ahora es una interfaz con invoker estático, que Mixin permite llamar.
- Sin otros cambios. `build` verificado; probado arrancando un servidor con Primitive Menagerie (Fabric 26.3).

## [0.0.0-beta.2] - 2026-12-08

### Changed

- **Mensajes traducibles**: los avisos de las criaturas domesticadas («está sentado», «está deambulando», «te sigue») ya no están fijos en inglés; usan las claves `mobweave_core.message.sitting`, `.wandering` y `.following` en los 13 idiomas.
- Sin otros cambios de código. `build` verificado; sin probar en juego.

## [0.0.0-beta.1] - 2026-11-20 — Fabric 26.3

### Added

- **Port a Fabric 26.3** (Fabric Loader 0.19.5, Fabric API 0.161.0+26.3, Java 25, Loom sin remapeo) desde la rama Fabric 26.1.2 (que parte de Fabric 1.21.1), con los cambios de Minecraft 26.1.2 ya aplicados en NeoForge y Forge y los 13 idiomas. Primera versión de esta línea. Requiere Fabric API.
- 26.3: Minecraft elimina la interfaz `FlyingAnimal` (las 4 clases voladoras mantienen `isFlying()` como método normal) y el constructor de `MobCategory` añade una abreviatura de depuración; `MobCategoryMixin` usa `MWM`, `MWP`, `MWW` y `MWL`.
- 26.1.2: la capa de variantes recibe un render state; `LivingEntityRendererMixin` guarda la entidad en él (`FabricRenderState`). `SpawnPlacements.register` pasa a ser privado (accesor `SpawnPlacementsAccessorMixin`). `Minecraft.itemColors` desaparece: `MinecraftAccessorMixin` queda vacío y `ColorUtil` usa el sprite de la partícula del ítem. Ítems con id antes de construirse; huevos de spawn sin colores; `MMFlyingBug` hereda de `Mob`.

### Changed (respecto a NeoForge 1.21.1)

- **Categorías de criatura**: Fabric no puede extender enums, así que `MobCategoryMixin` añade los 4 valores a `MobCategory` (mismos ids y límites). `MobCategory.CODEC` no conoce estos valores.
- Domesticación y variantes con la **API de data attachments de Fabric** (mismo codec, persistentes); red con `PayloadTypeRegistry` + `ServerPlayNetworking`/`ClientPlayNetworking`; `PlayerEvent.StartTracking` → `EntityTrackingEvents.START_TRACKING`.
- Configuración en `config/mobweave_core.json` (mismas claves y valores por defecto). **Sin pantalla de configuración**: Fabric no genera una y no se añade Mod Menu.
- Eventos de spawn de NeoForge (comprobación de posición, tamaño de grupo) integrados en el spawner propio (`MWWorldSpawner`); el spawn natural vanilla ya no recibe esos ajustes. Bloqueo de despawn con `MobDespawnMixin`.
- Mixins accesores en lugar de los access transformers de NeoForge (`Mob.goalSelector/targetSelector`, `Minecraft.itemColors`, `SpriteContents`, `Particle.gravity`).
- Partículas: la llama grande usa un sprite set con la textura vanilla de la llama (`particles/large_flame.json`).
- Quitados `neoforge.mods.toml` y `enumextensions.json` (con permiso del usuario); nuevos `fabric.mod.json` y `mobweave_core.mixins.json`.
- `build` y `runServer` verificados (arranque limpio, las 4 categorías presentes). Sin probar en juego.
