# Compatibility

| Minecraft | NeoForge | Forge | Fabric |
|---|---|---|---|
| 26.3 | yes | yes | yes |
| 26.2 | yes | yes | yes |
| 26.1.2 | yes | yes | yes |
| 1.21.1 | yes | yes | yes |
| 1.20.1 | | yes | yes |

Arc Driller and Barely Core are required. Fabric also needs Fabric API.

## Recipe viewers

The rifle, its parts and its chips are Assembly Table recipes, so they show in Arc Driller's Assembly Table category in BEI, JEI
and REI, wherever Arc Driller supports that viewer on your loader and version.

## Scripting and datapacks

ModJS scripts get an `ArcWeapons` global; see [Scripting](scripting.md). Every recipe is datapack JSON of type `arcdriller:assembly`.

## Energy

The rifle takes FE: from Arc Driller's Charging Station and Battery Packs, and from other mods' chargers through the loader's item
energy API.
