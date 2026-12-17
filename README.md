# Arc Weapons

[![Discord](https://img.shields.io/badge/Discord-Join-5865F2?logo=discord&logoColor=white)](https://discord.gg/ymJjSYXKCT)

An addon for [Arc Driller](https://github.com/ItMeCasey/ArcDriller): handheld energy weapons that use Arc Driller's Assembly Table,
Charging Station, Arc Generator, battery packs and chips, and add chips of their own.

All five weapons are on NeoForge, Forge and Fabric 26.3, 26.2, 26.1.2 and 1.21.1, and Forge and Fabric 1.20.1:

- **Arc Rifle**: an instant plasma beam that pierces and chains. Runs on FE.
- **Arc Pistol**: fast bolts, with the Ricochet chip. Runs on Energy Cells.
- **Arc SMG**: full auto while use is held, with the Overdrive chip. Runs on Energy Cells.
- **Arc Bow**: plasma arrows that fly in an arc and burst into lightning, with the Multishot chip. Runs on FE, no arrow items.
- **Arc Sword**: melee that chains lightning and throws a crescent wave from a full swing, with the Parry chip. Runs on FE.

Requires Arc Driller, [Arc Effects](https://github.com/ItMeCasey/ArcEffects), which draws every effect, and
[Barely Core](https://www.curseforge.com/minecraft/mc-mods/barely-core).

- Numbers, chips and which weapon takes which chip: [UPGRADES.md](UPGRADES.md). Each weapon has a settings page on sneak + use.
- Recipes are datapack JSON of type `arcdriller:assembly`, so they appear in the Assembly Table and in every recipe viewer Arc
  Driller supports, and KubeJS and datapacks can change them.
- Scripting: an optional `ArcWeapons` global for ModJS and a helper script for KubeJS, see [docs/scripting.md](docs/scripting.md).

## Layout

- Each `<loader>-26.x/` module builds from `version-<mc>-weapons/` plus `common/`, with only loader code in the module.
- The 1.21.1 and 1.20.1 modules build from `version-<mc>/`, and take assets (and on 1.20.1 some plain Java) from
  `version-26.3-weapons/` and `common/` at build time.
- Before building a module, put the Arc Driller and Arc Effects jars in its `libs/`; `.github/mod.json` names the releases.
- The design is in [docs/ARC_WEAPONS.md](docs/ARC_WEAPONS.md); progress is in [PROJECT_STATUS.md](PROJECT_STATUS.md).

Art: `scripts/slice_sheet.py` cuts the rifle's chip and part textures from `art/item_sheet.png` and `scripts/slice_weapons_sheet.py`
cuts the Energy Cell and the new parts from `art/weapons_sheet.jpg`. `scripts/make_assets.py` bakes all five weapon models (the rifle
from `scripts/rifle_models.py`, the others from `scripts/weapon_models.py`), and `scripts/weapon_assets.py` writes the new icons,
recipes, lang and sounds. `scripts/preview_model.py` draws a quick preview.
