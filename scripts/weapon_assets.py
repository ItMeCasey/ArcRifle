"""Writes the assets and recipes the four new weapons need on NeoForge 26.3: placeholder models with a palette texture, item
definitions, flat icon models for parts, cell and chips, and the assembly recipes. Run from the repo root:
python scripts/weapon_assets.py

The weapon models are placeholders for the model pass. Each item definition is laid out like the rifle's: a base model, then one
range dispatch per chip slot (custom model data index = slot) whose levels are empty until their parts are modeled.
"""
import json
from pathlib import Path

from PIL import Image

ROOT = Path(__file__).resolve().parent.parent
RES = ROOT / "version-26.3-weapons/src/main/resources"
ASSETS = RES / "assets/arcweapons"
RECIPES = RES / "data/arcweapons/recipe/assembly"

MAX = {"capacity": 5, "efficiency": 5, "range": 5, "targeting": 1, "chain_arc": 5, "pierce": 5, "static_stun": 5, "looting": 3,
       "collector": 1, "life_draw": 3, "ricochet": 3, "overdrive": 5, "multishot": 3, "parry": 3}
COMMON = ["static_stun", "looting", "collector", "life_draw"]
SLOTS = {
    "arc_pistol": ["capacity", "efficiency", "range", "targeting", "ricochet", "pierce"] + COMMON,
    "arc_smg": ["capacity", "efficiency", "range", "targeting", "overdrive", "pierce"] + COMMON,
    "arc_bow": ["capacity", "efficiency", "range", "targeting", "multishot"] + COMMON,
    "arc_sword": ["capacity", "efficiency", "targeting", "chain_arc", "parry"] + COMMON,
}
COLORS = {"arc_pistol": (0x16, 0xD9, 0xE8), "arc_smg": (0x3D, 0xFF, 0x6A), "arc_bow": (0x9B, 0x5C, 0xFF),
          "arc_sword": (0xFF, 0x2E, 0x3C)}
FLAT = ["pistol_frame", "smg_receiver", "bow_limb", "blade_emitter", "energy_cell", "ricochet_upgrade", "overdrive_upgrade",
        "multishot_upgrade", "parry_upgrade"]


def write(path, data):
    path.parent.mkdir(parents=True, exist_ok=True)
    path.write_text(json.dumps(data, indent=2) + "\n", encoding="utf-8", newline="\n")


def palette(name):
    """Four vertical stripes: dark plate, light plate, the weapon's color, and that color washed toward white."""
    r, g, b = COLORS[name]
    stripes = [(38, 40, 48), (92, 98, 112), (r, g, b), ((r + 510) // 3, (g + 510) // 3, (b + 510) // 3)]
    image = Image.new("RGBA", (16, 16))
    for x in range(16):
        for y in range(16):
            image.putpixel((x, y), stripes[x // 4] + (255,))
    path = ASSETS / f"textures/item/{name}_model.png"
    path.parent.mkdir(parents=True, exist_ok=True)
    image.save(path)


def box(x1, y1, z1, x2, y2, z2, stripe):
    uv = [stripe * 4 + 1, 1, stripe * 4 + 3, 15]
    glow = {"light_emission": 15} if stripe >= 2 else {}
    return {"from": [x1, y1, z1], "to": [x2, y2, z2], **glow,
            "faces": {side: {"uv": uv, "texture": "#skin"} for side in ("north", "south", "east", "west", "up", "down")}}


def view(rotation, translation, scale):
    return {"rotation": rotation, "translation": translation, "scale": [scale] * 3}


def hands(first, third):
    return {"firstperson_righthand": first, "firstperson_lefthand": first,
            "thirdperson_righthand": third, "thirdperson_lefthand": third}


def gun_display(gui):
    return {"gui": view([25, -65, 30], [0, 0, 0], gui), "ground": view([0, 0, 0], [0, 2, 0], 0.4),
            "fixed": view([0, 90, 0], [0, 0, 0], gui),
            **hands(view([0, 0, 0], [0, 3.5, 0], 0.5), view([0, 0, 0], [0, 1.5, -1], 0.5))}


def bow(string):
    elements = [box(7.25, 6, 6.5, 8.75, 10, 8.5, 0)]
    for up in (1, -1):
        def limb(a, b, z1, z2, stripe):
            lo, hi = sorted((8 + up * a, 8 + up * b))
            return box(7.5, lo, z1, 8.5, hi, z2, stripe)
        elements += [limb(2, 6, 7.5, 9.5, 1), limb(6, 9.5, 9, 11.5, 2), limb(9.5, 11, 10.5, 13, 3)]
    if string <= 12:
        elements.append(box(7.85, -3, 12, 8.15, 19, 12.3, 3))
    else:
        # drawn: the string comes back in steps to the nock
        for i in range(6):
            z = 12 + (string - 12) * i / 5
            elements.append(box(7.85, -3 + i * 11 / 6, z, 8.15, -3 + (i + 1) * 11 / 6, z + 0.3, 3))
            elements.append(box(7.85, 19 - (i + 1) * 11 / 6, z, 8.15, 19 - i * 11 / 6, z + 0.3, 3))
        elements.append(box(7.6, 7.6, -2, 8.4, 8.4, string, 2))
    return elements


MODELS = {
    "arc_pistol": ([box(7, 0.5, 9, 9, 7, 12.5, 0), box(6.75, 7, 0, 9.25, 10, 13, 1), box(7.5, 8, -3, 8.5, 9, 0, 2),
                    box(6.6, 8, 4, 9.4, 9, 9, 3), box(7.4, 4.5, 6, 8.6, 7, 9, 0)], gun_display(0.8)),
    "arc_smg": ([box(7, 0.5, 10, 9, 7, 13.5, 0), box(6.5, 7, -2, 9.5, 10.5, 15, 1), box(7, -1, 2, 9, 7, 5.5, 0),
                 box(7.5, 8, -8, 8.5, 9, -2, 2), box(6.35, 8.2, 0, 9.65, 9.2, 9, 3), box(7, 5.5, 15, 9, 10, 21, 0)], gun_display(0.58)),
    "arc_bow": (bow(12), None),
    "arc_sword": ([box(7.25, -4, 7.25, 8.75, 3, 8.75, 0), box(4.5, 3, 7, 11.5, 5, 9, 1), box(6.75, 5, 7.6, 9.25, 24, 8.4, 2),
                   box(7.6, 5, 7.45, 8.4, 26, 8.55, 3)], None),
}
DISPLAYS = {
    "arc_bow": {"gui": view([0, 90, -45], [0, 0, 0], 0.68), "ground": view([0, 0, 0], [0, 2, 0], 0.4),
                "fixed": view([0, 90, 0], [0, 0, 0], 0.6),
                **hands(view([0, 0, 0], [0, 2.5, 0], 0.55), view([0, 0, 0], [0, 1, 0], 0.55))},
    "arc_sword": {"gui": view([0, 0, -45], [-1.5, -1.5, 0], 0.55), "ground": view([0, 0, 0], [0, 2, 0], 0.4),
                  "fixed": view([0, 0, -45], [0, 0, 0], 0.55),
                  **hands(view([0, -90, 25], [1, 4.5, 1], 0.55), view([0, -90, 55], [0, 5, 0.5], 0.62))},
}


def model_ref(path):
    return {"type": "minecraft:model", "model": f"arcweapons:item/{path}"}


def definition(name, base):
    parts = [base]
    for index, chip in enumerate(SLOTS[name]):
        parts.append({"type": "minecraft:range_dispatch", "property": "minecraft:custom_model_data", "index": index,
                      "entries": [{"threshold": level, "model": {"type": "minecraft:empty"}} for level in range(1, MAX[chip] + 1)],
                      "fallback": {"type": "minecraft:empty"}})
    return {"type": "minecraft:composite", "models": parts}


def weapons():
    for name, (elements, display) in MODELS.items():
        palette(name)
        textures = {"skin": f"arcweapons:item/{name}_model", "particle": f"arcweapons:item/{name}_model"}
        display = display or DISPLAYS[name]
        write(ASSETS / f"models/item/{name}.json", {"textures": textures, "display": display, "elements": elements})
        write(ASSETS / f"models/item/preview/{name}.json",
              {"parent": f"arcweapons:item/{name}", "display": {"gui": view([20, -65, 0], [0, 0, 0], 2.0)}})
        base = model_ref(name)
        if name == "arc_bow":
            for i, string in enumerate((14, 16, 18)):
                write(ASSETS / f"models/item/arc_bow_pulling_{i}.json", {"textures": textures, "display": display, "elements": bow(string)})
            base = {"type": "minecraft:condition", "property": "minecraft:using_item", "on_false": model_ref(name),
                    "on_true": {"type": "minecraft:range_dispatch", "property": "minecraft:use_duration", "scale": 0.05,
                                "entries": [{"threshold": 0.65, "model": model_ref("arc_bow_pulling_1")},
                                            {"threshold": 0.9, "model": model_ref("arc_bow_pulling_2")}],
                                "fallback": model_ref("arc_bow_pulling_0")}}
        write(ASSETS / f"items/{name}.json", {"model": definition(name, base)})
        write(ASSETS / f"items/{name}_preview.json", {"oversized_in_gui": True, "model": definition(name, model_ref(f"preview/{name}"))})


def flat():
    for name in FLAT:
        write(ASSETS / f"models/item/{name}.json", {"parent": "minecraft:item/generated", "textures": {"layer0": f"arcweapons:item/{name}"}})
        write(ASSETS / f"items/{name}.json", {"model": model_ref(name)})


def recipe(name, category, count, *ingredients):
    write(RECIPES / f"{name}.json", {"type": "arcdriller:assembly", "category": category,
                                     "ingredients": [{"ingredient": item, "count": n} for item, n in ingredients],
                                     "result": {"id": f"arcweapons:{name}", "count": count}})


def recipes():
    d, m, w = "arcdriller:", "minecraft:", "arcweapons:"
    recipe("energy_cell", "part", 8, (m + "copper_ingot", 2), (m + "redstone", 4), (m + "glass", 1))
    recipe("pistol_frame", "part", 1, (m + "iron_ingot", 4), (m + "copper_ingot", 2), (m + "redstone", 2), (d + "copper_coil", 1))
    recipe("smg_receiver", "part", 1, (m + "iron_ingot", 6), (m + "copper_ingot", 4), (m + "redstone", 4), (d + "copper_coil", 2))
    recipe("bow_limb", "part", 1, (m + "iron_ingot", 3), (m + "copper_ingot", 4), (m + "amethyst_shard", 4), (d + "copper_coil", 2))
    recipe("blade_emitter", "part", 1, (m + "iron_ingot", 4), (m + "diamond", 2), (m + "redstone", 6), (d + "copper_coil", 3))
    recipe("arc_pistol", "drill", 1, (w + "pistol_frame", 1), (d + "grip_assembly", 1), (d + "copper_coil", 2), (d + "control_board", 1))
    recipe("arc_smg", "drill", 1, (w + "smg_receiver", 1), (d + "grip_assembly", 1), (d + "emitter_head", 1), (d + "control_board", 1),
           (d + "copper_coil", 2))
    recipe("arc_bow", "drill", 1, (w + "bow_limb", 2), (d + "power_pack", 1), (d + "emitter_head", 1), (d + "control_board", 1))
    recipe("arc_sword", "drill", 1, (w + "blade_emitter", 1), (d + "grip_assembly", 1), (d + "power_pack", 1), (d + "control_board", 1),
           (d + "singularity_lens", 1))
    chip = [(d + "control_board", 1), (m + "redstone", 4), (d + "singularity_lens", 1)]
    recipe("ricochet_upgrade", "upgrade", 1, *chip, (m + "slime_block", 2))
    recipe("overdrive_upgrade", "upgrade", 1, *chip, (m + "blaze_rod", 2))
    recipe("multishot_upgrade", "upgrade", 1, *chip, (m + "amethyst_shard", 4))
    recipe("parry_upgrade", "upgrade", 1, *chip, (m + "shield", 1))


SOUNDS = {
    "pistol_shot": ("arceffects:bullet", 0.7, "Arc Pistol fires"),
    "smg_shot": ("arceffects:bullet", 0.45, "Arc SMG fires"),
    "gun_empty": ("arceffects:hit_marker_metal", 0.5, "Arc weapon is empty"),
    "reload_start": ("arceffects:charge_up", 0.5, "Arc weapon reloads"),
    "reload_done": ("arceffects:tether", 0.5, "Arc weapon is loaded"),
    "ricochet": ("arceffects:ricochet", 0.6, "Arc bolt ricochets"),
    "bow_shot": ("arceffects:pulse", 0.7, "Arc Bow fires"),
    "bow_burst": ("arceffects:burst", 0.7, "Plasma arrow bursts"),
    "sword_hit": ("arceffects:lightning", 0.5, "Arc Sword strikes"),
    "sword_wave": ("arceffects:shockwave", 0.7, "Arc Sword throws a wave"),
    "parry": ("arceffects:hit_marker_shield", 0.8, "Projectile is parried"),
}

LANG = {
    "item.arcweapons.arc_pistol": "Arc Pistol",
    "item.arcweapons.arc_smg": "Arc SMG",
    "item.arcweapons.arc_bow": "Arc Bow",
    "item.arcweapons.arc_sword": "Arc Sword",
    "item.arcweapons.energy_cell": "Energy Cell",
    "item.arcweapons.pistol_frame": "Pistol Frame",
    "item.arcweapons.smg_receiver": "SMG Receiver",
    "item.arcweapons.bow_limb": "Bow Limb",
    "item.arcweapons.blade_emitter": "Blade Emitter",
    "item.arcweapons.ricochet_upgrade": "Ricochet Upgrade",
    "item.arcweapons.overdrive_upgrade": "Overdrive Upgrade",
    "item.arcweapons.multishot_upgrade": "Multishot Upgrade",
    "item.arcweapons.parry_upgrade": "Parry Upgrade",
    "tooltip.arcweapons.magazine": "Magazine",
    "tooltip.arcweapons.rounds": "%s / %s",
    "gui.arcweapons.settings.rifle": "Rifle Settings",
    "gui.arcweapons.settings.pistol": "Pistol Settings",
    "gui.arcweapons.settings.smg": "SMG Settings",
    "gui.arcweapons.settings.bow": "Bow Settings",
    "gui.arcweapons.settings.sword": "Sword Settings",
    "gui.arcweapons.color": "Color",
    "gui.arcweapons.color.default": "Default",
    "gui.arcweapons.ricochet": "Ricochet",
    "gui.arcweapons.overdrive": "Overdrive",
    "gui.arcweapons.arrows": "Arrows",
}


def lang_and_sounds():
    base = ROOT / "common/src/main/resources/assets/arcweapons"
    lang = json.loads((base / "lang/en_us.json").read_text(encoding="utf-8"))
    del lang["gui.arcweapons.settings"]
    lang.update(LANG)
    sounds = json.loads((base / "sounds.json").read_text(encoding="utf-8"))
    for name, (event, volume, subtitle) in SOUNDS.items():
        sounds[name] = {"subtitle": f"subtitles.arcweapons.{name}", "sounds": [{"name": event, "type": "event", "volume": volume}]}
        lang[f"subtitles.arcweapons.{name}"] = subtitle
    write(ASSETS / "lang/en_us.json", lang)
    write(ASSETS / "sounds.json", sounds)


if __name__ == "__main__":
    weapons()
    flat()
    recipes()
    lang_and_sounds()
    print("ok")
