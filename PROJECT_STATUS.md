# Project Status
<!-- status-format: 1 -->
Updated: 2026-12-15
Summary: Arc Rifle (Arc Driller addon) builds and passes its self test on NeoForge, Forge and Fabric 26.3, 26.2, 26.1.2 and 1.21.1 and on Forge and Fabric 1.20.1; public on GitHub, nothing released.
Spend: ElevenLabs sound effects, 96 credits

## Arc Driller changes
- [x] Augment registry and tool types in Arc Driller, drill behavior unchanged (w:4)
- [x] Assembly Table Upgrade tab shows the slots of the tool in the bay, 12 slots (w:3)
- [x] Tool API, beam layers and dock display released in Arc Driller 2026.12.6 for NeoForge, Forge and Fabric 26.3 (w:2)

## Foundation
- [x] Design plan and decisions written (w:1)
- [x] Local repository, license and readme (w:1)
- [x] GitHub repository (w:1)
- [x] NeoForge 26.3 module builds on Barely Core (w:2)
- [~] Build workflow against Arc Driller's release jar, needs the two Barely Core Maven secrets on the repo; no release workflow yet (w:2)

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

## Compatibility and tooling
- [x] BEI, JEI and REI recipe views, checked in a client; EMI has no 26.3 build (w:3)
- [x] ModJS global and events with docs, unit tests and an in-game check with ModJS installed (w:4)
- [~] KubeJS helper script bridge written; recipes are datapack JSON (w:2)
- [x] Unit tests, headless self test and Barely Core usage check pass (w:3)

## Arc Effects
- [x] Conversion plan written, docs/ARC_EFFECTS.md (w:1)
- [ ] Move NeoForge 26.3 onto Arc Effects, once Arc Effects is released (w:3)
- [ ] Move the other 13 builds, once Arc Effects is ported to their versions (w:4)

## Release
- [x] CurseForge description, logo, banner and gallery drafts (w:2)
- [~] Release workflow and upload script written, never run; needs the CurseForge project id (w:2)
- [~] Wiki Compatibility and Scripting pages drafted in docs/wiki, not published (w:1)
- [ ] Gallery retaken after the Arc Effects move (w:1)
- [ ] First CurseForge beta, all 14 builds, when Casey says (w:1)

## Open items
- [x] Custom rifle sounds, takes chosen by Casey (w:1)

## Ports
- [x] Forge and Fabric 26.3: build and self test (w:2)
- [x] NeoForge, Forge and Fabric 26.2: build and self test (w:2)
- [x] NeoForge, Forge and Fabric 26.1.2: build and self test (w:2)
- [x] NeoForge, Forge and Fabric 1.21.1: build, unit tests and self test locally (w:4)
- [x] Forge and Fabric 1.20.1: build, unit tests and self test locally (w:4)
- [ ] Arc Driller 2026.12.8 released for 1.21.1 and 1.20.1, which CI for those builds downloads (w:2)
- [ ] 1.21.1 and 1.20.1 checked in a client: beam, chip parts on the model, Upgrade-tab preview, dock display, hand animation (w:3)
- [ ] 1.21.1 and 1.20.1 recipe viewer check (w:1)
- [ ] Settings page and the no-recoil use result checked in a client on each version (w:2)
