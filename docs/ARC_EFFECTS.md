# Moving Arc Rifle onto Arc Effects

Written 2026-12-15 against Arc Effects `f588ec2` (NeoForge 26.3). Arc Effects already has the rifle's beam as presets, `rifle` and
`rifle_jump`, pixel-compared against this mod, so the move should not change how anything looks.

**Status, 2026-12-15:** done for NeoForge 26.3, against Arc Effects `8f1654c` (see docs/ARC_WEAPONS.md), in 
`version-26.3-weapons/`; the rifle calls are in `Looks.java`. The tour-frame comparison below has not been run. The rest of this
page still applies to the other 13 builds.

## Waiting on

- Arc Effects released for NeoForge 26.3, so this mod can depend on a pinned jar.
- Arc Effects ported to the other versions and loaders before this mod's other 13 builds can move.
- Arc Driller's own move onto Arc Effects is independent, except that the rifle stops using Arc Driller's beam classes here.

## Changes, per version folder

| Now | After |
|---|---|
| `client/HelixBeam.java` draws the stream and the arcs | delete |
| `client/ArcRifleClient.java` adds `HelixBeam::submit` to Arc Driller's `BeamRenderer.LAYERS` | keep only the settings screen registration |
| `net/ShotPayload.java`, registered in `ArcRifle.init` | delete; Arc Effects sends its own packets |
| `RifleShot.shoot` builds `ShotPayload.Segment`s and sends them | `ArcEffects.preset("rifle")` for the line and `ArcEffects.preset("rifle_jump")` for each jump |

The calls, roughly:

```java
ArcEffects.preset("rifle").from(Anchor.hand(player, hand) /* + muzzle offset */).to(Anchor.at(end)).life(10).silent().play(level);
ArcEffects.preset("rifle_jump").from(Anchor.middle(from)).to(Anchor.middle(to)).strength((float) Math.pow(0.8, hop)).life(10).silent().play(level);
```

## Details to keep

- The muzzle sits 0.13 blocks left and 0.26 blocks up from Arc Driller's drill muzzle point (`HelixBeam.NUDGE_*`), tuned by screenshot.
- `.silent()`: the rifle plays its own four sounds, scaled by the volume setting.
- Jump strength is `0.8^hop`; a shot shows for 10 ticks.
- The line ends at the last mob it passes through, or at the wall.

## Build and metadata

- Add the Arc Effects jar next to Arc Driller's in each module's `libs/`, and to the download step in `build.yml` and `release.yml`.
- Add `arceffects` as a required dependency in `neoforge.mods.toml`, `mods.toml` and `fabric.mod.json`, and `arc-effects` to
  `.github/scripts/publish_curseforge.py` and the description.
- Arc Driller stays required: the Assembly Table, chips, energy and dock are its.

## Done when

- `grep -r "arcdriller.client.Beam\|arcdriller.beam" version-*/src/main` finds nothing.
- Unit tests, all self tests and `scripts/check_core_usage.py` pass.
- Tour frames (`python scripts/client_tour.py`) match the frames from before the move: bare, pierce, chain, all chips.
