# Project Status
<!-- status-format: 1 -->
Updated: 2026-12-15
Summary: Arc Rifle (Arc Driller addon) is playable on NeoForge 26.3 with 11 chips, its beam, model and Charging Station display; on a private GitHub repo, nothing released.
Spend: none

## Arc Driller changes
- [x] Augment registry and tool types in Arc Driller, drill behavior unchanged (w:4)
- [x] Assembly Table Upgrade tab shows the slots of the tool in the bay, 12 slots (w:3)
- [~] Tool API, beam layers and dock display are in Arc Driller 26.3 sources as 2026.12.3 on NeoForge; not committed or released, Forge and Fabric 26.3 not built (w:2)

## Foundation
- [x] Design plan and decisions written (w:1)
- [x] Local repository, license and readme (w:1)
- [x] GitHub repository (w:1)
- [x] NeoForge 26.3 module builds on Barely Core (w:2)
- [ ] CI and release workflows, with Arc Driller available as a dependency on the private Maven (w:2)

## Rifle
- [x] Rifle item with energy use, firing and damage (w:4)
- [x] Plasma-stream beam with lightning-arc chain jumps (w:5)
- [x] Painted rifle model with parts for every chip (w:4)
- [x] Shared chips: Capacity, Efficiency, Range (w:2)
- [x] Friend Filter and Hostile Lock (w:3)
- [x] Chain Arc with jump limit, reach and damage falloff (w:4)
- [x] Pierce, Static Stun, Looting and Collector (w:3)
- [x] Life Draw (w:3)
- [~] Rifle parts and assembly recipes; they load, crafting them on the table has no test (w:3)
- [x] Rifle shown in the Charging Station while docked (w:2)

## Compatibility and tooling
- [~] BEI, JEI, REI and EMI recipe views: recipes use Arc Driller's category, not checked in a viewer (w:3)
- [~] ModJS global and events written; docs and tests pending (w:4)
- [~] KubeJS helper script bridge written; recipes are datapack JSON (w:2)
- [ ] Wiki Compatibility and Scripting pages (w:1)
- [x] Unit tests, headless self test and Barely Core usage check pass (w:3)

## Open items
- [ ] Custom rifle sounds (paid spend, ask Casey first) (w:1)

## Ports
- [ ] Other Minecraft versions and loaders (w:5)
