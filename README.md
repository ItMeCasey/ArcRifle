# Arc Rifle

An addon for [Arc Driller](https://github.com/ItMeCasey/ArcDriller). A handheld rifle that kills mobs with a helix beam of two
intertwined strands, amber and magenta. It uses Arc Driller's Assembly Table, Charging Station, Arc Generator, battery packs and
chips, and adds chips of its own.

Requires Arc Driller and [Barely Core](https://www.curseforge.com/minecraft/mc-mods/barely-core).

- Chips: Capacity, Efficiency and Range (shared with the drill), and Friend Filter, Hostile Lock, Chain Arc, Pierce,
  Static Stun, Looting and Collector. Numbers are in [UPGRADES.md](UPGRADES.md). Each fitted chip shows on the rifle model.
- Recipes are datapack JSON of type `arcdriller:assembly`, so they appear in the Assembly Table and in every recipe viewer Arc
  Driller supports, and KubeJS and datapacks can change them.
- Scripting: an optional `ArcRifle` global for ModJS (events `shot` and `kill`, and reads of the held rifle's stats) and a helper
  script for KubeJS.

Layout: `common/` (plain Java and shared assets), `version-26.3/` (Minecraft code), `neoforge-26.3/` (the loader entry and build).
Design notes are in [PLAN.md](PLAN.md); progress is in [PROJECT_STATUS.md](PROJECT_STATUS.md).

Art: `scripts/slice_sheet.py` cuts the chip and part textures from `art/item_sheet.png`; `scripts/make_assets.py` writes the rifle
model and the models of its fitted chips; `scripts/preview_model.py` draws a quick preview.
