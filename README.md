# Arc Weapons

An addon for [Arc Driller](https://github.com/ItMeCasey/ArcDriller): handheld energy weapons that use Arc Driller's Assembly Table,
Charging Station, Arc Generator, battery packs and chips, and add chips of their own.

NeoForge 26.3 has all five weapons:

- **Arc Rifle**: an instant plasma beam that pierces and chains. Runs on FE.
- **Arc Pistol**: fast bolts, with the Ricochet chip. Runs on Energy Cells.
- **Arc SMG**: full auto while use is held, with the Overdrive chip. Runs on Energy Cells.
- **Arc Bow**: plasma arrows that fly in an arc and burst into lightning, with the Multishot chip. Runs on FE, no arrow items.
- **Arc Sword**: melee that chains lightning and throws a crescent wave from a full swing, with the Parry chip. Runs on FE.

The other builds (NeoForge 26.2, 26.1.2 and 1.21.1, Forge and Fabric 26.3, 26.2, 26.1.2, 1.21.1 and 1.20.1) have the Arc Rifle only
for now.

Requires Arc Driller and [Barely Core](https://www.curseforge.com/minecraft/mc-mods/barely-core). NeoForge 26.3 also requires
[Arc Effects](https://github.com/ItMeCasey/ArcEffects), which draws every effect.

- Numbers, chips and which weapon takes which chip: [UPGRADES.md](UPGRADES.md). Each weapon has a settings page on sneak + use.
- Recipes are datapack JSON of type `arcdriller:assembly`, so they appear in the Assembly Table and in every recipe viewer Arc
  Driller supports, and KubeJS and datapacks can change them.
- Scripting: an optional `ArcWeapons` global for ModJS and a helper script for KubeJS, see [docs/scripting.md](docs/scripting.md).

## Layout

- `neoforge-26.3/` builds from `version-26.3-weapons/` (its own code, five weapons, on Arc Effects) plus the rifle's assets in
  `common/`. Before building, put the Arc Driller jar and the pinned Arc Effects jar in `neoforge-26.3/libs/`; the Arc Effects
  commit is recorded in [docs/ARC_WEAPONS.md](docs/ARC_WEAPONS.md).
- Every other `<loader>-<mc>/` module builds from `common/` and its `version-<mc>/`, as the rifle-only mod.
- The design is in [docs/ARC_WEAPONS.md](docs/ARC_WEAPONS.md); progress is in [PROJECT_STATUS.md](PROJECT_STATUS.md).

Art: `scripts/slice_sheet.py` cuts the rifle's chip and part textures from `art/item_sheet.png` and `scripts/slice_weapons_sheet.py`
cuts the Energy Cell and the new parts from `art/weapons_sheet.jpg`. `scripts/make_assets.py` bakes all five weapon models (the rifle
from `scripts/rifle_models.py`, the others from `scripts/weapon_models.py`), and `scripts/weapon_assets.py` writes the new icons,
recipes, lang and sounds. `scripts/preview_model.py` draws a quick preview.
