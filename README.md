# Wurst Client — Unofficial NeoForge Port (Minecraft 26.1.2)

This is an **unofficial NeoForge port** of [Wurst Client 7](https://github.com/Wurst-Imperium/Wurst7) (`v7.58-MC26.1.2`, upstream branch `26.1.2`, commit `4bb5441`) for **Minecraft 26.1.2 / NeoForge 26.1.2.130**.

It is not affiliated with, reviewed by, or endorsed by Wurst-Imperium or Alexander01998.

- Upstream: https://github.com/Wurst-Imperium/Wurst7
- License: **GPL-3.0-or-later** (see `LICENSE.txt`) — this port is released under the same license.

## Requirements

- Minecraft **26.1.2**
- NeoForge **26.1.2.97+** (tested with 26.1.2.130)
- Java **25**

## Build

```bash
./gradlew jar
# output: build/libs/wurst-neoforge-7.58-neoforge.jar
```

Uses [ModDevGradle](https://github.com/neoforged/ModDevGradle) 2.0.152 (no Fabric Loom, no Fabric API). 
The mod is installed like any NeoForge mod: drop the jar into the instance's `mods/` folder.

## What was changed to port Wurst to NeoForge

Wurst's Fabric API surface is tiny (16 files). Most of the port is wiring:

**Build / metadata**
- Fabric Loom → **ModDevGradle 2.0.152**, Java 25, NeoForge `26.1.2.130`.
- `fabric.mod.json` → `META-INF/neoforge.mods.toml` (`modId=wurst`, `[[mixins]] config="wurst.mixins.json"`).
- `wurst.accesswidener` (48 entries) → `META-INF/accesstransformer.cfg`.
- Removed the 2 Fabric **Indigo** XRay mixins (`xray.indigo.*`) and their entries in `wurst.mixins.json` (NeoForge has no Indigo renderer).
- Removed the upstream Fabric-only test/gametest sources and CI.

**Initialization**
- `WurstInitializer` is now a NeoForge `@Mod("wurst")`. NeoForge constructs mods *before* `Minecraft.getInstance()` exists, so Wurst's own `initialize()` is deferred to the beginning of `Minecraft.runTick` via `MinecraftMixin` (equivalent to Fabric's entrypoint timing). Calling it earlier in `net.neoforged.fml.common.Mod`'s constructor throws an NPE (gameDirectory is null).

**Fabric API → NeoForge / vanilla replacements**
| Fabric API | Replacement |
|---|---|
| `Screens.getWidgets(screen)` | `ScreenWidgets.getWidgets(screen)` (`screen.children()`, returns a **mutable** ArrayList — Wurst adds buttons to it) |
| `ClientLevelEvents.AFTER_CLIENT_LEVEL_CHANGE` | `NewChunksHack`: level-change check in `onUpdate`; `PlausibleAnalytics`: `NeoForge.EVENT_BUS` `ClientPlayerNetworkEvent.LoggingIn` |
| `ClientLoginConnectionEvents.INIT` | `NeoForge.EVENT_BUS` `ClientPlayerNetworkEvent.LoggingIn` |
| `FabricLoader` / `ModContainer` / `ModMetadata` / `VersionPredicate` | `ModList` / `IModInfo` / simple version check (`BBEModCompat`) |
| `ModInitializer` | `@Mod` + deferred init (see above) |

**Mixin fixes for NeoForge-patched Minecraft**
- `antiwaterpush.EntityMixin`: NeoForge rewrote `Entity.updateFluidInteraction()` (it calls `IEntityExtension.isPushedByFluid(FluidType)`, which delegates to `Entity.isPushedByFluid()`), so the old `@WrapOperation` target no longer exists. Changed to `@Inject(method = "isPushedByFluid()Z", at = @At("HEAD"), cancellable = true)`.
- `AutoStealHack.slotClicked`: the access transformer for `AbstractContainerScreen.slotClicked` breaks NeoForge's recompile of vanilla (`slotClicked` overrides with weaker access), so it is accessed via a `@Shadow` + `ISlotClick` mixin interface instead of an AT entry.
- `AltManagerScreen.ListGui.clearEntries()`: `protected` → `public` (NeoForge/vanilla parent method is public).

## Known issues / notes

- **ModernFix 5.29.2+mc26.1.2**: two of its mixins target methods/descriptors that do not exist in 26.1.2 and crash when the target class is loaded (`BatMixin` → `Bat.isHalloween`, `RecipeManagerMixin` → `apply(Map, ...)`). If you use ModernFix, disable them in `config/modernfix-mixins.properties`:
  ```
  mixin.perf.ticking_chunk_alloc=false
  mixin.perf.datapack_reload_exceptions=false
  ```
  (or remove ModernFix).
- Tested with Sodium 0.9.2 + Sodium Extra 0.9.5 and Iris 1.11.4 without issues. Wurst's XRay mixins for Sodium were written against Sodium 0.9.4; the target classes exist in 0.9.2, X-Ray reported working by a tester.
- Wurst's update checker calls the GitHub API and may log a 403 (rate limit) in chat — harmless.
- Plausible telemetry is untouched (upstream default, can be disabled in Wurst settings).
- Mod optional/all mod-file listing: only client-side.

## Credits

All original code © Wurst-Imperium and contributors, licensed GPL-3.0-or-later.
This NeoForge port is a community modification of the upstream `26.1.2` branch.
