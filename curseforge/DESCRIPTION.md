![Arc Weapons](https://raw.githubusercontent.com/ItMeCasey/ArcRifle/main/branding/banners/banner.png)

**A plasma rifle for Arc Driller. One shot hits the mob in front of you, and with the right chips it keeps going: through the line behind it, then arcing from mob to mob.**

Build it on the Assembly Table, charge it in the Charging Station and fit it with chips, the same way you do the drill.

Docs and the numbers: [itmecasey.com/wiki/arcweapons](https://itmecasey.com/wiki/arcweapons/)

## Features

- **The rifle:** right-click fires an amber plasma beam. It runs on FE: charge it in Arc Driller's Charging Station or carry a Battery Pack.
- **Chips on the Assembly Table:** ten slots around the rifle. Every fitted chip shows on the model, in your hand and in the dock.
- **Rifle settings** (sneak and use): targeting, volume, and sliders for range, jumps and pierce.

## Chips

| Chip | What it does | Highest level |
|---|---|---|
| Chain Arc | Lightning jumps to the next mob, losing damage each jump | 6 jumps, 5 blocks |
| Pierce | The beam passes through mobs on the line | 6 more mobs |
| Static Stun | Hit mobs are stopped in place | 3 seconds |
| Life Draw | Kills give you back part of the mob's health | 30% |
| Looting | Looting on everything the rifle kills | Looting III |
| Collector | Drops and experience go straight to you | one level |
| Targeting | Spare friends, hit only hostiles, or hit everything | one level |
| Range | Shoots farther | 64 blocks |
| Capacity | Holds more energy | 50,000,000 FE |
| Efficiency | Uses less energy | 50% less |

Capacity, Efficiency and Range are the same chips the Arc Drill takes.

## Compatibility

| Minecraft | NeoForge | Forge | Fabric |
|---|---|---|---|
| 26.3 | yes | yes | yes |
| 26.2 | yes | yes | yes |
| 26.1.2 | yes | yes | yes |
| 1.21.1 | yes | yes | yes |
| 1.20.1 | | yes | yes |

Requires [Arc Driller](https://www.curseforge.com/minecraft/mc-mods/arc-driller) and [Barely Core](https://www.curseforge.com/minecraft/mc-mods/barely-core). Fabric also needs Fabric API.

Optional: the rifle's recipes show in **BEI**, **JEI** and **REI** wherever Arc Driller's do, and there is an `ArcWeapons` global for **ModJS** scripts. All recipes are datapack JSON.

## FAQ

**Does it hit my pets or villagers?** Fit the Targeting chip. Its default spares pets, villagers, golems, players and anything with a name tag.

**Does it damage blocks?** No. Walls stop the shot.

**Can I turn a chip down without removing it?** Range, jumps and pierce have sliders on the settings page.

**Source and issues:** [github.com/ItMeCasey/ArcRifle](https://github.com/ItMeCasey/ArcRifle)
