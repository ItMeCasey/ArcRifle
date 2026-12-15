"""Writes the Arc Rifle's textures and the rifle model (painted with detail_models.py, ported from Arc Driller). Run from the repo root: python scripts/make_assets.py

Chips are drawn on the plate of Arc Driller's own chip texture (given as --driller-assets, defaults to the sibling repo),
so they sit with the drill's chips in the Assembly Table. The art is a first pass made with this script, in amber and magenta
to match the helix beam.
"""
import json
import math
import os
import sys
from PIL import Image

import detail_models
import rifle_models

ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
DRILLER = os.path.join(os.path.dirname(ROOT), "ArcDriller", "common", "src", "main", "resources", "assets", "arcdriller", "textures", "item")
OUT = os.path.join(ROOT, "version-26.3", "src", "main", "resources", "assets", "arcrifle")
COMMON = os.path.join(ROOT, "common", "src", "main", "resources", "assets", "arcrifle")

PAL = {
    "A": (255, 176, 0, 255),    # amber
    "a": (255, 214, 120, 255),  # light amber
    "M": (255, 42, 157, 255),   # magenta
    "m": (255, 120, 196, 255),  # light magenta
    "W": (255, 246, 228, 255),  # white hot
    "S": (139, 145, 158, 255),  # steel
    "s": (91, 96, 107, 255),    # dark steel
    "C": (184, 105, 58, 255),   # copper
    "c": (222, 150, 96, 255),   # light copper
    "K": (21, 22, 26, 255),     # black
}

GLYPHS = {
    "friend_filter": [
        ".AAAAAAAA.",
        ".A......A.",
        ".A.MM.MM.A",
        ".A.MMMMM.A",
        ".A..MMM..A",
        ".A...M...A",
        "..A.....A.",
        "...A...A..",
        "....AAA...",
        "..........",
    ],
    "hostile_lock": [
        "....AA....",
        "..AA..AA..",
        ".A..AA..A.",
        ".A..AA..A.",
        "AAAAMMAAAA",
        "AAAAMMAAAA",
        ".A..AA..A.",
        ".A..AA..A.",
        "..AA..AA..",
        "....AA....",
    ],
    "chain_arc": [
        ".......MM.",
        "......AA..",
        ".....AA...",
        "....AAAA..",
        "...AAAAAA.",
        ".....AAA..",
        "....AAA...",
        "...AAA....",
        "..AA......",
        ".MM.......",
    ],
    "pierce": [
        "..........",
        "...A..M...",
        "...A..M.A.",
        "...A..M..A",
        "AAAAAAAAAA",
        "AAAAAAAAAA",
        "...A..M..A",
        "...A..M.A.",
        "...A..M...",
        "..........",
    ],
    "static_stun": [
        "....MM....",
        "A...MM...A",
        ".A..MM..A.",
        "..A.AA.A..",
        "MMMAWWAMMM",
        "MMMAWWAMMM",
        "..A.AA.A..",
        ".A..MM..A.",
        "A...MM...A",
        "....MM....",
    ],
    "looting": [
        "...AAAA...",
        "..AaaaaA..",
        ".AaAAAAaA.",
        "AaAAMMAAaA",
        "AaAMMMMAaA",
        "AaAMMMMAaA",
        "AaAAMMAAaA",
        ".AaAAAAaA.",
        "..AaaaaA..",
        "...AAAAA..",
    ],
    "life_draw": [
        "..MM..MM..",
        ".MMMMMMMM.",
        "MMmMMMMMMM",
        "MMMMMMMMMM",
        ".MMMMMMMM.",
        "..MMMMMM..",
        "...AMMA...",
        "....AA....",
        "....AA....",
        "...AAAA...",
    ],
    "collector": [
        "..........",
        "AA......MM",
        "AA......MM",
        "AA......MM",
        "AA......MM",
        "AAA....MMM",
        ".AAA..MMM.",
        "..AAAMMM..",
        "...AAMM...",
        "..........",
    ],
}


def plate():
    base = Image.open(os.path.join(DRILLER, "speed_upgrade_low.png")).convert("RGBA")
    img = base.copy()
    for y in range(13, 51):
        for x in range(13, 51):
            r, g, b, a = img.getpixel((x, y))
            # keep the plate's bevel at the rim, flatten the inside to a dark steel plate
            if 15 <= x < 49 and 15 <= y < 49:
                shade = 52 + ((x + y) % 5 == 0) * 3
                img.putpixel((x, y), (shade, shade + 1, shade, 255))
    return img


def chip(name):
    img = plate()
    rows = GLYPHS[name]
    cell = 3
    ox = 32 - len(rows[0]) * cell // 2
    oy = 32 - len(rows) * cell // 2
    for ry, row in enumerate(rows):
        for rx, ch in enumerate(row):
            if ch in PAL:
                for dy in range(cell):
                    for dx in range(cell):
                        img.putpixel((ox + rx * cell + dx, oy + ry * cell + dy), PAL[ch])
    return img


def part(kind):
    img = Image.new("RGBA", (16, 16), (0, 0, 0, 0))
    d = img.putpixel
    if kind == "rifle_stock":
        for y in range(5, 12):
            for x in range(2, 14):
                d((x, y), PAL["s"] if (x + y) % 7 else PAL["S"])
        for x in range(2, 14):
            d((x, 5), PAL["S"])
            d((x, 11), PAL["K"])
        for y in range(3, 14):
            d((2, y), PAL["K"])
        for y in range(6, 11):
            d((12, y), PAL["C"])
            d((13, y), PAL["c"])
    else:  # helix_coil
        for i in range(16):
            for j in range(3):
                d((i, 4 + j + (i // 2) % 2 * 4), PAL["A"] if (i % 4) < 2 else PAL["a"])
                d((15 - i, 6 + j + (i // 2) % 2 * 4), PAL["M"] if (i % 4) < 2 else PAL["m"])
        for i in range(16):
            d((i, 8), PAL["W"])
    return img.resize((64, 64), Image.NEAREST)


def gui_rotation(yaw, pitch, tilt):
    """Display rotation (applied X, Y, Z) for a model turned by yaw, tipped by pitch, then rolled on screen by tilt."""
    def turn(axis, degrees):
        c, s = math.cos(math.radians(degrees)), math.sin(math.radians(degrees))
        i, j = [(1, 2), (2, 0), (0, 1)][axis]
        m = [[float(r == k) for k in range(3)] for r in range(3)]
        m[i][i], m[i][j], m[j][i], m[j][j] = c, -s, s, c
        return m

    def times(a, b):
        return [[sum(a[r][k] * b[k][c] for k in range(3)) for c in range(3)] for r in range(3)]

    m = times(turn(2, tilt), times(turn(0, pitch), turn(1, yaw)))
    return [round(math.degrees(v), 1) for v in (math.atan2(-m[1][2], m[2][2]), math.asin(m[0][2]), math.atan2(-m[0][1], m[0][0]))]


def write(path, data):
    os.makedirs(os.path.dirname(path), exist_ok=True)
    json.dump(data, open(path, "w"), indent=2)


def rifle_model():
    """The rifle and every chip's parts, painted into one atlas, with the item definitions that switch the parts on."""
    pieces = rifle_models.augments()
    atlas, models = detail_models.bake({"rifle": rifle_models.rifle(), **pieces})
    tex = os.path.join(COMMON, "textures", "item")
    os.makedirs(tex, exist_ok=True)
    atlas.save(os.path.join(tex, "arc_rifle_model.png"))
    texture = "arcrifle:item/arc_rifle_model"
    # the rifle is about twice as long as the drill, so everything is smaller than the drill's display
    hand = {"rotation": [0, 0, 0], "translation": [-1.0, 5.7, 0.5], "scale": [0.3, 0.3, 0.3]}
    other = {"rotation": [0, 0, 0], "translation": [0, 1, -3], "scale": [0.4, 0.4, 0.4]}
    icon = {"rotation": gui_rotation(-65, 15, 38), "translation": [0, 0, 0], "scale": [0.46, 0.46, 0.46]}
    preview = {"rotation": [20, -65, 0], "translation": [0, 0, 0], "scale": [2.5, 2.5, 2.5]}
    ground = {"rotation": [0, 0, 0], "translation": [0, 2, 0], "scale": [0.28, 0.28, 0.28]}
    fixed = {"rotation": gui_rotation(-90, 0, 35), "translation": [0, 0, 0], "scale": [0.45, 0.45, 0.45]}
    display = {"gui": icon, "ground": ground, "fixed": fixed, "firstperson_righthand": hand, "firstperson_lefthand": hand,
              "thirdperson_righthand": other, "thirdperson_lefthand": other}
    models_dir = os.path.join(COMMON, "models", "item")

    def piece(path, elements):
        write(os.path.join(models_dir, path + ".json"), {"textures": {"atlas": texture, "particle": texture}, "elements": elements, "display": display})
        write(os.path.join(models_dir, "preview", path + ".json"), {"parent": "arcrifle:item/" + path, "display": {"gui": preview}})

    def layers(folder):
        out = [{"type": "minecraft:model", "model": f"arcrifle:item/{folder}arc_rifle"}]
        for index, (name, tiers) in enumerate(rifle_models.AUGMENT_TIERS.items()):
            out.append({"type": "minecraft:range_dispatch", "property": "minecraft:custom_model_data", "index": index,
                        "entries": [{"threshold": t, "model": {"type": "minecraft:model", "model": f"arcrifle:item/{folder}augment/{name}_{t}"}} for t in range(1, tiers + 1)],
                        "fallback": {"type": "minecraft:empty"}})
        return {"type": "minecraft:composite", "models": out}

    piece("arc_rifle", models["rifle"])
    for name, tiers in rifle_models.AUGMENT_TIERS.items():
        for t in range(1, tiers + 1):
            piece(f"augment/{name}_{t}", models[f"{name}_{t}"])
    write(os.path.join(OUT, "items", "arc_rifle.json"), {"model": layers("")})
    write(os.path.join(OUT, "items", "arc_rifle_preview.json"), {"oversized_in_gui": True, "model": layers("preview/")})
    return models


def main():
    tex = os.path.join(COMMON, "textures", "item")
    os.makedirs(tex, exist_ok=True)
    os.makedirs(os.path.join(OUT, "items"), exist_ok=True)
    # once art/item_sheet.png exists, scripts/slice_sheet.py makes the chip and part textures; chips missing from it keep a placeholder
    sheet_done = os.path.exists(os.path.join(ROOT, "art", "item_sheet.png"))
    for name in GLYPHS:
        target = os.path.join(tex, name + "_upgrade.png")
        if not (sheet_done and os.path.exists(target)):
            chip(name).save(target)
    if not sheet_done:
        for name in ("rifle_stock", "helix_coil"):
            part(name).save(os.path.join(tex, name + ".png"))
    flat = lambda n: {"parent": "minecraft:item/generated", "textures": {"layer0": "arcrifle:item/" + n}}
    items = ["rifle_stock", "helix_coil"] + [g + "_upgrade" for g in GLYPHS]
    for n in items:
        write(os.path.join(COMMON, "models", "item", n + ".json"), flat(n))
        write(os.path.join(OUT, "items", n + ".json"), {"model": {"type": "minecraft:model", "model": "arcrifle:item/" + n}})
    rifle_model()


if __name__ == "__main__":
    sys.exit(main())
