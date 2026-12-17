# Arc Weapons: design

Decided with Casey on 2026-12-15. Arc Rifle becomes Arc Weapons: one addon for Arc Driller with five weapons.

## Scope

- Rename everything: name Arc Weapons, mod id `arcweapons`, repo `ItMeCasey/ArcWeapons`. Nothing is released, so there is no migration.
- Arc Driller stays required (Assembly Table, Charging Station, batteries, chips). Barely Core stays required. Arc Effects becomes required and draws every effect.
- Built on NeoForge 26.3 first, against a pinned build of Arc Effects. The other 13 builds follow after Casey has played it and Arc Effects is ported.

## Weapons

| Weapon | Role | Attack | Runs on | Color | Signature chip |
|---|---|---|---|---|---|
| Rifle | range and chains | instant plasma beam, as it is now | FE | amber | Chain Arc (existing) |
| Pistol | cheap early game | fast projectile bolt | Energy Cells | cyan | Ricochet: bolts bounce off walls toward another mob |
| SMG | crowds | fast projectiles, full auto while held | Energy Cells | green | Overdrive: fire rate climbs the longer the trigger is held |
| Bow | area | drawn like a vanilla bow; plasma arrow in an arc that bursts into lightning where it lands, no block damage | FE, no arrow items | violet | Multishot: 3 to 5 arrows in a fan |
| Sword | melee, highest damage | hits chain lightning; a fully charged swing throws a crescent wave about 8 blocks; the blade is always on | FE | red | Parry: a swing deflects incoming projectiles back |

## Ammo

- One item, the Energy Cell, built on the Assembly Table, used by the pistol and the SMG. Loading a magazine uses one cell.
- Pistol magazine 12, SMG 40 (tunable).
- An empty magazine reloads automatically if a cell is in the inventory. A reload animation plays and the gun cannot fire until it ends.

## Colors and settings

- Each weapon has its own default effect color and a color picker on its settings page (sneak + use).
- Targeting, volume and the sliders for turning chips down stay on the settings page, per weapon where they apply.

## Chips

One pool. Each weapon accepts the chips that make sense for it (Life Draw on all five, Range not on the sword). New at launch: Ricochet, Overdrive, Multishot, Parry.

## Art and sound

- Models: Casey makes a concept image per weapon from a prompt; each model is built to match it, with painted faces and per-chip parts like the rifle.
- Sounds: the four rifle sounds stay. New sounds are chosen by Casey on a chooser page (Arc Effects' sounds plus new takes).
- Branding: banners redone in the style of Casey's other mods, after the weapons exist.

## Arc Effects pin

The NeoForge 26.3 build is compiled and tested against Arc Effects 2026.12.1 built from commit `8f1654c` (full history in
`ItMeCasey/ArcEffects`, on its `main`). Build `neoforge-26.3` at that commit and put the jar in this repo's git-ignored
`neoforge-26.3/libs/`. The build and release workflows do the same. Move to the released jar once Arc Effects has one.
