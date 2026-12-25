# Project Status
<!-- status-format: 1 -->
Updated: 2026-12-24
Summary: Arc Weapons (Arc Driller addon) 2026.12.1 is released with all five weapons on all 14 builds, uploaded to CurseForge as beta and awaiting approval; the ported builds have not been seen in a client.
Spend: ElevenLabs sound effects, 96 credits

## Arc Driller changes
- [x] Augment registry and tool types in Arc Driller, drill behavior unchanged (w:4)
- [x] Assembly Table Upgrade tab shows the slots of the tool in the bay, 12 slots (w:3)
- [x] Tool API, beam layers and dock display released in Arc Driller 2026.12.6 for NeoForge, Forge and Fabric 26.3 (w:2)

## Foundation
- [x] Design plan and decisions written, five-weapon design in docs/ARC_WEAPONS.md (w:1)
- [x] Local repository, license and readme (w:1)
- [x] GitHub repository (w:1)
- [~] GitHub repository renamed to ArcWeapons; the mod itself is renamed, the repository is still ArcRifle (w:1)
- [x] NeoForge 26.3 module builds on Barely Core (w:2)
- [~] Build workflow against Arc Driller's release jar and Arc Effects at a pinned commit, needs the two Barely Core Maven secrets on the repo; not run since the Arc Effects step was added (w:2)

## Rifle
- [x] Rifle item with energy use, firing and damage (w:4)
- [x] Plasma-stream beam with lightning-arc chain jumps (w:5)
- [x] Painted rifle model with parts for every chip (w:4)
- [x] Shared chips: Capacity, Efficiency, Range (w:2)
- [x] Targeting chip: All, No Friends, Hostiles Only (w:3)
- [x] Settings page on sneak + use, all 14 builds, self tested (w:3)
- [x] Chain Arc with jump limit, reach and damage falloff (w:4)
- [x] Pierce, Static Stun, Looting and Collector (w:3)
- [x] Life Draw (w:3)
- [x] Rifle parts and assembly recipes, each crafted on the table in the self test (w:3)
- [x] Rifle shown in the Charging Station while docked (w:2)

## Five weapons, NeoForge 26.3
- [x] Source split: NeoForge 26.3 builds from version-26.3-weapons, the other builds stay rifle-only (w:2)
- [x] Energy Cell, magazines and automatic reload, self tested (w:3)
- [x] Arc Pistol with Ricochet, self tested (w:3)
- [x] Arc SMG with full auto and Overdrive, self tested (w:3)
- [x] Arc Bow with draw, plasma burst without block damage and Multishot, self tested (w:4)
- [x] Arc Sword with chain lightning, crescent wave and Parry, self tested on the server (w:4)
- [x] Per-weapon chip acceptance on the Assembly Table, self tested (w:2)
- [~] Per-weapon settings page with color picker: values self tested, screen not seen in a client (w:3)
- [x] Parts, Energy Cell, chips and weapon recipes, each crafted on the table in the self test (w:2)
- [~] Weapon models baked in; display transforms, bow drawing frames, dock fit and muzzle points are calculated and not yet seen in a client (w:4)
- [~] Effects through Arc Effects in each weapon's color: calls in place, none seen in a client (w:3)
- [~] Reload animation on the held gun: written, not seen in a client (w:2)
- [~] New weapon sounds: own sound events pointing at Arc Effects sounds until Casey chooses final ones (w:2)
- [~] Parts on the four new models for fitted chips; baked, wired and self tested, not yet seen in a client (w:3)
- [ ] Played by Casey (w:3)

## Compatibility and tooling
- [~] BEI, JEI and REI recipe views: checked in a client for the rifle; the new recipes use the same type and have not been looked at; EMI has no 26.3 build (w:3)
- [x] ModJS global and events for all five weapons, with docs, unit tests and a headless run with ModJS installed (w:4)
- [~] KubeJS helper script bridge written; recipes are datapack JSON (w:2)
- [x] Unit tests, headless self test and Barely Core usage check pass (w:3)

## Arc Effects
- [x] Conversion plan written, docs/ARC_EFFECTS.md (w:1)
- [~] Move NeoForge 26.3 onto Arc Effects: CI builds and self-tests against released Arc Effects 2026.12.2, tour frames not compared with the old beam (w:3)
- [x] Move the other 13 builds onto Arc Effects 2026.12.2: build, unit tests and self test pass locally on all 14 (w:4)

## Release
- [~] CurseForge description, logo, banner and gallery drafts exist for the rifle; need redoing for five weapons (w:2)
- [~] Release workflow and upload script written, never run; needs the CurseForge project id (w:2)
- [~] Wiki Compatibility and Scripting pages drafted in docs/wiki, not published (w:1)
- [ ] Gallery retaken with the five weapons (w:1)
- [x] First CurseForge beta: 2026.12.1, all 14 builds uploaded, awaiting moderation (w:1)

## Open items
- [x] Custom rifle sounds, takes chosen by Casey (w:1)

## Ports
- [x] Forge and Fabric 26.3: build and self test (w:2)
- [x] NeoForge, Forge and Fabric 26.2: build and self test (w:2)
- [x] NeoForge, Forge and Fabric 26.1.2: build and self test (w:2)
- [x] NeoForge, Forge and Fabric 1.21.1: build, unit tests and self test locally (w:4)
- [x] Forge and Fabric 1.20.1: build, unit tests and self test locally (w:4)
- [x] All 14 builds rebuilt and self tested after the rename and the Arc Effects move, locally 2026-12-16 (w:2)
- [x] The four new weapons on the other 13 builds: build, unit tests and self test pass locally on all 14 (w:5)
- [ ] The ported weapons looked at in a client: models, chip parts, bow draw, dock fit, reload motion (and the Fabric client mixins), settings screen (w:3)
- [x] Flat icons for dropped and framed weapons, for FPS, on all 14 builds; measured and looked at in a client on NeoForge 26.3 (w:2)
- [ ] Flat icons looked at in a client on 1.21.1 and 1.20.1, where the switch is in the model code (w:1)
- [ ] Arc Driller 2026.12.8 released for 1.21.1 and 1.20.1, which CI for those builds downloads (w:2)
- [ ] The Arc Effects rifle beam looked at in a client on the 13 rifle-only builds (w:2)
- [ ] 1.21.1 and 1.20.1 checked in a client: beam, chip parts on the model, Upgrade-tab preview, dock display, hand animation (w:3)
- [ ] 1.21.1 and 1.20.1 recipe viewer check (w:1)
- [ ] Settings page and the no-recoil use result checked in a client on each version (w:2)

## Todo from playtesting
- [ ] Right-click the Assembly Table with a weapon to load it into the bay (Arc Driller change, branch `bay-and-undock`) (w:1)
- [x] Taking the sword off the Charging Station no longer swings it (fix on ArcDriller branch `bay-and-undock`, unreleased) (w:1)

## 2026.12.2 checks (5 builds)
- [x] Fabric: mixin configuration error at startup fixed (w:2)
- [x] Code review by an independent reviewer, findings fixed (w:1)
- [x] Jar check and server start with the log read, on 5 builds (w:1)
- [x] Client start and joining a server with the log read, on 5 builds (w:2)
- [ ] Released as 2026.12.2 (w:1)
