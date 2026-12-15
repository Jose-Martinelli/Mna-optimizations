# M&A Optimizations

A small Forge addon for **Minecraft 1.20.1** that speeds up hot paths in
[Mana and Artifice](https://www.curseforge.com/minecraft/mc-mods/mana-and-artifice) using Mixins.
It adds no content and does not change gameplay.

## What it optimizes

- **Spell part list** (client): caches the spell-part search used by the Inscription Table UI (`SpellPartList`).
- **Biome locating**: faster `WorldUtils.locateBiome` and Thaumaturgic Compass biome search.
- **Runic Anvil**: indexes recipe outputs so enchant-recipe lookup no longer scans every recipe (`RunicAnvilTile`).
- **Item tier resolution**: caches `ITieredItem.resolveTier`.
- **Spell adjusters**: makes `SpellCaster.registerAdjuster` thread-safe (prevents concurrent-modification issues during parallel mod loading).

Caches are invalidated on server start and on datapack reload / sync.

## Requirements

| Dependency        | Version            |
|-------------------|--------------------|
| Minecraft         | 1.20.1             |
| Forge             | 47+                |
| Mana and Artifice | 3.1.11 – < 4.0.0   |

Install on both client and server.

## Building

Mana and Artifice is *All rights reserved*, so its jar is **not** included in this repository.
Before building, either:

- put the M&A 3.1.11 jar (for 1.20.1) in `libs/`, **or**
- extract it into `mod-source-code/`.

Both folders are git-ignored. Then run:

```bash
./gradlew build
```

The mod jar is written to `build/libs/`.

## License

[MIT](LICENSE.txt) — covers this project's code only. Mana and Artifice belongs to its authors;
this addon is not affiliated with or endorsed by the M&A team.
