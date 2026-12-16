# Upgrade tiers

Chips are fitted on Arc Driller's Assembly Table: put the rifle in the bay and the Upgrade tab shows its chip slots (ten). One chip
per augment; a stack of chips is the level. Capacity, Efficiency and Range are Arc Driller's own chips and work on the drill too.

The bare rifle: reach 16, holds 1,000,000 FE, 5,000 FE a shot, 6 damage (three hearts), a shot every 8 ticks.

| Augment | I | II | III | IV | V |
|---|---|---|---|---|---|
| Capacity, FE | 2,500,000 | 5,000,000 | 10,000,000 | 25,000,000 | 50,000,000 |
| Range, blocks | 24 | 32 | 40 | 52 | 64 |
| Efficiency: energy saved | 10% | 20% | 30% | 40% | 50% |
| Chain Arc: jumps | 1 | 2 | 3 | 4 | 6 |
| Chain Arc: jump reach, blocks | 3 | 3.5 | 4 | 4.5 | 5 |
| Chain Arc: damage kept each jump | 60% | 65% | 70% | 75% | 80% |
| Pierce: extra mobs on the line | 1 | 2 | 3 | 4 | 6 |
| Static Stun: ticks | 20 | 30 | 40 | 50 | 60 |

Looting has levels I to III and is the vanilla Looting enchantment on the rifle. Life Draw has levels I to III: each level gives the
shooter back 10% of a killed mob's maximum health (30% at III). A Life Draw chip is made with a Totem of Undying and two ghast
tears, so level III takes three totems. Targeting and Collector have one level each.

## How they combine

- A shot hits the first mob on the line. Pierce lets it pass through, each mob taking 85% of the one before.
- Chain Arc starts from the last mob on the line and jumps to the nearest valid mob in reach that it can see, never the same
  mob twice. Each jump deals the kept share of the damage of the mob before it.
- Static Stun slows the mob to a stop; a mob on a later jump is stunned a little longer.
- Targeting adds a mode to the rifle's settings page: All hits everything; No Friends spares tamed pets, villagers, iron and snow
  golems, players and any mob with a name tag; Hostiles Only hits hostile mobs and mobs that are after the shooter. Without the chip
  the rifle hits everything. Players are only hit where player damage is allowed.
- Collector puts what a killed mob drops, and its experience, straight into the shooter's inventory.
- Energy: each effect adds to the cost of a shot (Chain Arc 12% a level, Pierce 10%, Static Stun 8%, Looting 5%, Life Draw 15%), then
  Efficiency takes 10% a level off. An empty rifle does not fire. Battery packs top it up as they do the drill, and the
  Charging Station charges it.
