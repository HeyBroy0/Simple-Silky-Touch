# Simple Silky Touch

A server-side Fabric mod for Minecraft Java Edition 26.3 that consolidates drop-focused Silk Touch, tool-gated harvest, spawner egg, vault, cake, foliage and block-harvesting behavior.

## Target

- Minecraft: 26.3
- Fabric Loader: 0.19.5+
- Fabric API: 0.170.0+26.3
- Java: 25
- Fabric Loom: 1.17 / Gradle 9.6

The mod has no runtime dependency beyond Fabric Loader and Fabric API.

## Features

- Silk Touch harvesting for budding amethyst, farmland, dirt paths, infested blocks, spawners, vaults, chorus blocks and more.
- Infested blocks have no preferred tool; Infested Stone has a hardness of 2.0.
- Tool-aware drops for leaf litter, flowers, roots, vines, tall grass and snow layers.
- Spawner mob data stored on the additional spawn egg rather than the spawner item. Applying an egg to an existing spawner returns the previous egg.
- Trial spawners enter their two-minute cooldown after an egg is applied.
- Vault state, including ominous state and block-entity data, is preserved in the mined block item.
- Cakes preserve their bite count; candle cakes drop the candle separately.
- Reinforced deepslate, vaults and trial spawners use the requested hardness values.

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
