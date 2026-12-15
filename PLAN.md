# Arc Rifle: design plan

An addon to Arc Driller. A handheld rifle for killing mobs. It uses Arc Driller's Assembly Table, Charging Station,
Arc Generator, Battery Packs and chip system, and has its own beam and its own chips.

## Decisions (Casey, 2026-12-15)

- Separate mod, `arcrifle`, with Arc Driller as a required dependency. Goes through Barely Core everywhere.
- Shares the chip system. Arc Driller gets an augment registry and tool types first (see "Arc Driller changes").
- Beam look: **helix pair**. Two thin intertwined strands, one amber and one magenta, twisting down the shot.
  Different from the drill's cyan sine-plasma stream.

## Arc Driller changes (released before the addon)

- Augment registry: id, max tier, chip item, tools it fits (`drill`, `rifle`, `generator`).
- Tool types on the Assembly Table: the Upgrade tab shows the slots of the tool in the middle and rejects chips it
  does not accept.
- Public API in `common` for registering a tool type, chips and recipes. The drill's behavior must not change.

## Chips

Shared with the drill (same item, the rifle has its own tables): Capacity, Efficiency, Range, Collector.
Rifle only: Friend Filter, Hostile Lock, Chain Arc, Pierce, Static Stun, Looting.
Later: Species Filter, Priority Target, Through-Wall Lock, Fork, Ricochet, Homing, Overcharge Shot, Ignite, Overload,
Armor Shred, Siphon, Smite, Bane, Burst Fire, Rapid Fire, Scope, Silent Arc, Safe Fire.
Drill only: Width, Height, Depth, Silk Touch, Auto-smelt, Fortune, Speed.

Chain Arc: jumps mob to mob, each hop deals a fraction of the last (start 70%). Chips raise hops and jump range and
improve the falloff.

## Beam: helix pair

- Two strands, amber (#FFB000) and magenta (#FF2A9D), a white-hot thin core between them.
- Short shot: the beam shows for 3 to 4 ticks and fades; a faint tracer lingers about a second.
- Twist tightens and the radius grows with the rifle's fitted tiers (the same idea as the drill's `power()`).
- Chain Arc: the helix continues between mobs, thinner and dimmer with each hop, so the damage falloff is readable.
- Fork: the helix splits into thinner helixes in a cone. Pierce: the helix keeps its width through each mob.
- Muzzle: short cone of light with a heat shimmer. No hint text anywhere.

## Packaging and compatibility

NeoForge 26.3 first, then the other builds. BEI, JEI, REI and EMI where they exist (Assembly Table recipes),
ModJS global first and KubeJS bridge second, datapack JSON recipes. `scripts/check_core_usage.py` passes in CI.
Sound effects are a paid spend: ask Casey before generating any.
