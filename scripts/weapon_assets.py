"""Writes what the four new weapons need on NeoForge 26.3 besides their models: flat icon models for parts, cell and chips, the
assembly recipes, and that build's lang and sounds. Run from the repo root: python scripts/weapon_assets.py
(The weapon models and their item definitions come from scripts/make_assets.py.)
"""
import json
from pathlib import Path

ROOT = Path(__file__).resolve().parent.parent
RES = ROOT / "version-26.3-weapons/src/main/resources"
ASSETS = RES / "assets/arcweapons"
RECIPES = RES / "data/arcweapons/recipe/assembly"

FLAT = ["pistol_frame", "smg_receiver", "bow_limb", "blade_emitter", "energy_cell", "ricochet_upgrade", "overdrive_upgrade",
        "multishot_upgrade", "parry_upgrade"]


def write(path, data):
    path.parent.mkdir(parents=True, exist_ok=True)
    path.write_text(json.dumps(data, indent=2) + "\n", encoding="utf-8", newline="\n")


def model_ref(path):
    return {"type": "minecraft:model", "model": f"arcweapons:item/{path}"}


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
    flat()
    recipes()
    lang_and_sounds()
    print("ok")
