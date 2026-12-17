# Weapons and upgrade tiers

These are the numbers of the NeoForge 26.3 build, which has all five weapons. The other builds have the Arc Rifle only, with the
same rifle numbers. In code they are in `WeaponRules` and `Chips` under `version-26.3-weapons/`.

Chips are fitted on Arc Driller's Assembly Table: put a weapon in the bay and the Upgrade tab shows the chip slots of that weapon.
One chip per augment; a stack of chips is the level. Capacity, Efficiency and Range are Arc Driller's own chips and work on the
drill too.

## The bare weapons

Damage is before armor.

| | Rifle | Pistol | SMG | Bow | Sword |
|---|---|---|---|---|---|
| Attack | beam, instant | bolt, 2.4 blocks a tick | bolts, 2.4 blocks a tick, up to 1.5 degrees of spread | arrow in an arc, 2.4 blocks a tick at full draw | melee, and a crescent wave from a full swing |
| Damage | 6 | 5 | 2.5 | 10 on the mob it lands on, 6 to mobs within 3.5 blocks, both times the draw | 14 at a full swing (6 with no energy); wave 8 |
| Rate | every 8 ticks | every 6 ticks | every 3 ticks while use is held | a full draw takes 20 ticks, on the vanilla bow's curve | attack speed 1.6 |
| Reach, blocks | 16 | 32 | 28 | where the arc lands | melee; wave 8 |
| Runs on | 1,000,000 FE, 5,000 a shot | magazine of 12, reload 30 ticks | magazine of 40, reload 44 ticks | 1,000,000 FE, 12,000 a release | 1,000,000 FE, 3,000 a powered hit, 8,000 a wave |
| Color | amber | cyan | green | violet | red |

## Which weapon takes which chip

| Chip | Levels | Rifle | Pistol | SMG | Bow | Sword |
|---|---|---|---|---|---|---|
| Capacity | 5 | yes | yes | yes | yes | yes |
| Efficiency | 5 | yes | yes | yes | yes | yes |
| Range | 5 | yes | yes | yes | yes | |
| Targeting | 1 | yes | yes | yes | yes | yes |
| Chain Arc | 5 | yes | | | | yes |
| Pierce | 5 | yes | yes | yes | | |
| Static Stun | 5 | yes | yes | yes | yes | yes |
| Looting | 3 | yes | yes | yes | yes | yes |
| Collector | 1 | yes | yes | yes | yes | yes |
| Life Draw | 3 | yes | yes | yes | yes | yes |
| Ricochet | 3 | | yes | | | |
| Overdrive | 5 | | | yes | | |
| Multishot | 3 | | | | yes | |
| Parry | 3 | | | | | yes |
| Slots | | 10 | 10 | 10 | 9 | 9 |

## Levels

| Augment | I | II | III | IV | V |
|---|---|---|---|---|---|
| Capacity, FE (rifle, bow, sword) | 2,500,000 | 5,000,000 | 10,000,000 | 25,000,000 | 50,000,000 |
| Capacity, pistol magazine | 16 | 20 | 24 | 30 | 36 |
| Capacity, SMG magazine | 50 | 60 | 75 | 90 | 120 |
| Range, rifle, blocks | 24 | 32 | 40 | 52 | 64 |
| Range, pistol, blocks | 40 | 48 | 56 | 72 | 96 |
| Range, SMG, blocks | 36 | 44 | 52 | 64 | 80 |
| Range, bow: arrow speed | +10% | +20% | +30% | +45% | +60% |
| Efficiency: FE saved, or reload time saved on the pistol and SMG | 10% | 20% | 30% | 40% | 50% |
| Chain Arc: jumps on the rifle | 1 | 2 | 3 | 4 | 6 |
| Chain Arc: jumps on the sword (2 without the chip) | 3 | 4 | 5 | 6 | 8 |
| Chain Arc: jump reach on the rifle, blocks (the sword never jumps less than 4) | 3 | 3.5 | 4 | 4.5 | 5 |
| Chain Arc: damage kept each jump | 60% | 65% | 70% | 75% | 80% |
| Pierce: extra mobs on the line | 1 | 2 | 3 | 4 | 6 |
| Static Stun: ticks | 20 | 30 | 40 | 50 | 60 |
| Looting | I | II | III | | |
| Life Draw: share of a killed mob's health | 10% | 20% | 30% | | |
| Ricochet: walls a bolt bounces off | 1 | 2 | 3 | | |
| Overdrive: fire rate after 3 seconds of holding | 1.25x | 1.5x | 1.75x | 2x | 2.25x |
| Multishot: arrows, 8 degrees apart | 3 | 4 | 5 | | |
| Parry: reach, blocks | 3.5 | 4 | 5 | | |
| Parry: ticks a swing keeps deflecting | 6 | 9 | 12 | | |

## How they work

- A rifle shot hits the first mob on the line; a bolt hits the first mob it reaches. Pierce lets either pass through, each mob
  taking 85% of the one before.
- Every bolt and every arrow counts, even inside a mob's damage cooldown. The lightning from one bow release reaches a mob once,
  however many arrows of the fan burst next to it.
- The bow's burst breaks no blocks.
- Ricochet: a bolt that hits a wall turns toward the nearest mob within 12 blocks of that spot that it can see and has not hit.
  With no such mob it ends there.
- Overdrive: the SMG's rate climbs evenly over the first 60 ticks of holding use and starts over when the trigger is let go.
- Chain Arc, and the sword's own lightning, jump to the nearest valid mob in reach that is visible, never the same mob twice.
- The sword's wave is thrown by a swing that begins with the attack meter full, at a mob, a block or the air. It widens from 2.4
  to 5.6 blocks over its 8 blocks and hits each mob once.
- Parry: a swing sends every projectile in reach that is coming at the player, and not from behind, back at whoever fired it.
- Pistol and SMG: an empty magazine reloads by itself while the gun is held and an Energy Cell is carried. The cell is used up
  when the reload finishes, so putting the gun away mid-reload costs nothing. In creative no cells are needed.
- Static Stun slows the mob to a stop; a mob on a later jump is stunned a little longer.
- Targeting adds a mode to the weapon's settings page: All hits everything; No Friends spares tamed pets, villagers, iron and snow
  golems, players and any mob with a name tag; Hostiles Only hits hostile mobs and mobs that are after the player. Without the chip
  a weapon hits everything. Players are only hit where player damage is allowed. A melee hit lands on whatever was clicked; the
  sword's lightning and wave follow the mode.
- Collector puts what a killed mob drops, and its experience, straight into the player's inventory.
- Looting is the vanilla enchantment on the weapon. A Life Draw chip is made with a Totem of Undying and two ghast tears, so level
  III takes three totems.

## Energy

- Each effect adds to the FE cost of a shot, a release, a powered hit and a wave: Chain Arc 12% a level, Pierce 10%, Static Stun 8%,
  Looting 5%, Life Draw 15%, Multishot 25%, Parry 5%. Efficiency then takes 10% a level off.
- An empty rifle or bow does not fire; an empty sword is a plain blade with no lightning and no wave.
- Battery packs top the FE weapons up as they do the drill, and the Charging Station charges them. The pistol and the SMG take no FE.

## Energy Cells

One Assembly Table craft makes 8: 2 copper ingots, 4 redstone, 1 glass. One cell fills one magazine, whatever its size.
