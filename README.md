# Simple Silky Touch

A server-side Fabric mod for Minecraft Java Edition 26.3 that consolidates drop-focused Silk Touch, tool-gated harvest, spawner egg, vault, cake, foliage and block-harvesting behavior.

## Target

- Minecraft: 26.3
- Fabric Loader: 0.19.5+
- Fabric API: 0.170.0+26.3
- Java: 25
- Fabric Loom: 1.17 / Gradle 9.6

The mod requires Fabric Loader and Fabric API. Mod Menu is an optional client-side integration used to expose the feature settings screen.

## Features

- Silk Touch harvesting for budding amethyst, farmland, dirt paths, infested blocks, spawners, vaults, chorus blocks and more.
- All infested blocks have no preferred tool and a hardness of 1.25.
- Tool-aware drops for leaf litter, flowers, roots, vines, tall grass and snow layers.
- Spawner mob data stored on the additional spawn egg rather than the spawner item. Applying an egg to an existing spawner returns the previous egg.
- Trial spawners enter their two-minute cooldown after an egg is applied.
- Vault state, including ominous state and block-entity data, is preserved in the mined block item.
- Cakes preserve their bite count; candle cakes drop the candle separately.
- Reinforced deepslate, vaults and trial spawners use the requested hardness values.

## Feature settings

Install Mod Menu 21.0.3 for Minecraft 26.3 to open the Simple Silky Touch settings from the Mods screen. Every custom harvesting feature has an independent ON/OFF switch, and changes are saved immediately to `config/simple_silky_touch.properties`. The file is created with all features enabled on first launch.

The toggles control this mod's custom harvesting hooks and its mutable block hardness/tool-property overrides. The resource tag and loot-table data shipped by the mod remains installed while the mod is loaded.

## Modular feature API

The harvesting callbacks are dispatched through `FeatureModuleRegistry`. A module implements `FeatureModule`, supplies a stable lower-case id, and may handle block-break or block-use events. Register additional modules from another mod's initializer with `FeatureModuleRegistry.register(new YourModule())`. Returning `null` from `beforeBlockBreak` means that module did not handle the block; returning `true` allows vanilla processing, while `false` cancels it.

Each registered module gets an independent enable switch. The registry persists new module defaults automatically in `config/simple_silky_touch.properties`. The file is created on first launch with the built-in defaults, and newly registered module keys are added without overwriting existing settings. The Mod Menu screen also exposes the built-in module switches and the individual harvest feature switches.

The built-in implementation is split into a harvest-rules module and a spawner-egg interaction module. Shared drop, entity-data, and block-state operations live in `HarvestSupport`.

For multiplayer, harvesting is evaluated by the logical server. Singleplayer settings apply to the integrated server; on a dedicated server, edit the server's own config file because changing a client-side Mod Menu setting does not change a remote server's configuration.

## Build

Install JDK 25 and Gradle 9.6, then run:

```sh
gradle build
```

The GitHub Actions workflow also compiles the project on pushes and pull requests.

## Reference projects

This project reimplements the requested behavior independently. It does not include source code from the reference mods or require their libraries at runtime.

- [Unsilkable](https://modrinth.com/project/unsilkable) — behavioral reference.
- [Shear Leaf Litter](https://modrinth.com/project/shear-leaf-litter) — MIT, behavioral reference.
- [Mineable Trial Spawner](https://modrinth.com/datapack/mineable-trial-spawner) — MIT, behavioral reference.
- [Silkier Touch](https://modrinth.com/project/silkier-touch) — feature reference; All Rights Reserved, no source code reused.

## License

This project is licensed under the MIT License. See [LICENSE](LICENSE).
