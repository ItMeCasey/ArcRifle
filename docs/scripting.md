# Scripting

ModJS and KubeJS are optional. Both see an `ArcWeapons` global in startup and server scripts (`global.ArcWeapons` for KubeJS, through
a helper file written once to `kubejs/startup_scripts/arcweapons.js`). KubeJS has no 26.3 build yet.

Everything about the pistol, SMG, bow and sword here is for NeoForge 26.3. The other builds have the rifle only, with the events
`shot` and `kill` and the calls `augments()`, `statsFor(levels)` and `heldRifle(player)`.

## Recipes

The weapons, their parts, the Energy Cell and the chips are Assembly Table recipes: datapack JSON of type `arcdriller:assembly`, so
datapacks and script recipe events add, change and remove them. `category` is `part`, `assembly`, `drill` or `upgrade`; there can be
at most six ingredients.

```js
ServerEvents.recipes(event => {
    event.remove({ id: 'arcweapons:assembly/life_draw_upgrade' })
    event.custom({
        type: 'arcdriller:assembly',
        category: 'upgrade',
        ingredients: [{ ingredient: 'minecraft:totem_of_undying', count: 2 }],
        result: { id: 'arcweapons:life_draw_upgrade', count: 1 }
    }).id('mypack:life_draw_upgrade')
})
```

## Events

`ArcWeapons.on(name, event => ...)`. A reload drops the listeners of the scripts being reloaded.

| Name | When | `subject()` | `count()` | `damage()` |
|---|---|---|---|---|
| `shot` | a rifle shot, a bolt, a bow release, a powered sword hit or a crescent wave | entity type of the first mob a rifle shot hit, otherwise empty | mobs hit (rifle, sword hit), arrows loosed (bow), 1 (bolt, wave) | the attack's main damage, before armor |
| `kill` | a weapon kills a mob | the mob's entity type | the jump it died on, 0 for a direct hit | the killing hit, before armor |
| `reload` | a pistol or SMG finishes loading | `arcweapons:energy_cell` | rounds loaded | 0 |

Every event has `name()`, `weapon()` (`rifle`, `pistol`, `smg`, `bow` or `sword`), `player()`, `dimension()`, `x()`, `y()`, `z()`.

## Reads

| Call | Gives |
|---|---|
| `weapons()` | `rifle`, `pistol`, `smg`, `bow`, `sword` |
| `item('bow')` | the weapon's item id |
| `augments('pistol')` | each chip that weapon takes and its highest level, in slot order; `augments()` is the rifle's |
| `statsFor('smg', {overdrive: 3})` | what that weapon does with those levels; `statsFor(levels)` is the rifle's |
| `heldWeapon(playerName)` | the held weapon's stats plus `augments`, and `energy` or, for the pistol and SMG, `ammo` and `reloading`; null without one |
| `heldRifle(playerName)` | the same, but null unless it is the rifle |

Stats every weapon has: `weapon`, `color`, `damage`, `stunTicks`, `looting`, `lifeDraw`, `friendFilter`, `hostileLock`, `collector`.
On top of those:

| Weapon | Stats |
|---|---|
| rifle | `capacity`, `energyPerShot`, `range`, `chainHops`, `chainRange`, `pierceTargets` |
| pistol | `magazine`, `reloadTicks`, `range`, `pierceTargets`, `ricochets` |
| smg | `magazine`, `reloadTicks`, `range`, `pierceTargets`, `overdrive` |
| bow | `capacity`, `energyPerShot`, `arrows`, `arrowSpeed` |
| sword | `capacity`, `energyPerShot`, `chainHops`, `chainRange`, `energyPerWave`, `parryTicks` |
