# Scripting

ModJS and KubeJS are optional. Both see an `ArcWeapons` global in startup and server scripts (`global.ArcWeapons` for KubeJS, through
a helper file written once to `kubejs/startup_scripts/arcweapons.js`). KubeJS has no 26.3 build yet.

## Recipes

The rifle, its parts and its chips are Assembly Table recipes: datapack JSON of type `arcdriller:assembly`, so datapacks and script
recipe events add, change and remove them. `category` is `part`, `assembly`, `drill` or `upgrade`; there can be at most six
ingredients.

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
| `shot` | the rifle fires | entity type of the first mob hit, or empty | mobs hit | all damage dealt, before armor |
| `kill` | a shot kills a mob | the mob's entity type | the jump it died on, 0 on the line | the killing hit, before armor |

Every event has `name()`, `player()`, `dimension()`, `x()`, `y()`, `z()`.

## Reads

| Call | Gives |
|---|---|
| `augments()` | each chip the rifle takes and its highest level |
| `statsFor({chain_arc: 3})` | `capacity`, `range`, `damage`, `energyPerShot`, `chainHops`, `chainRange`, `pierceTargets`, `stunTicks`, `looting`, `friendFilter`, `hostileLock`, `collector` for those levels |
| `heldRifle(playerName)` | the held rifle's stats plus `energy` and `augments`; null without a rifle |
