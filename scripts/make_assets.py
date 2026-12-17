"""Writes the Arc Rifle's textures and the models of all five weapons (painted with detail_models.py, ported from Arc Driller):
the rifle from rifle_models.py, and the pistol, SMG, bow and sword, which only NeoForge 26.3 has, from weapon_models.py.
Run from the repo root: python scripts/make_assets.py

Item definitions, weapon models and their textures are written into the NeoForge 26.3 folder and copied from there to the 26.2 and
26.1.2 folders; the 1.21.1 and 1.20.1 builds read the 26.3 folder when they are built.

Chips are drawn on the plate of Arc Driller's own chip texture (given as --driller-assets, defaults to the sibling repo),
so they sit with the drill's chips in the Assembly Table. The art is a first pass made with this script, in amber and magenta
to match the helix beam.
"""
import json
import math
import os
import shutil
import sys
from PIL import Image

import check_zfight
import detail_models
import rifle_models
import weapon_chips
import weapon_models

ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
DRILLER = os.path.join(os.path.dirname(ROOT), "ArcDriller", "common", "src", "main", "resources", "assets", "arcdriller", "textures", "item")
OUT = os.path.join(ROOT, "version-26.3-weapons", "src", "main", "resources", "assets", "arcweapons")
COMMON = os.path.join(ROOT, "common", "src", "main", "resources", "assets", "arcweapons")
WEAPONS_OUT = os.path.join(ROOT, "version-26.3-weapons", "src", "main", "resources", "assets", "arcweapons")
COPIES = [os.path.join(ROOT, f"version-{v}-weapons", "src", "main", "resources", "assets", "arcweapons") for v in ("26.2", "26.1.2")]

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
    "targeting": [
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


# ---- the flat picture a weapon is drawn as when dropped or framed, where the full model is too heavy to draw many times

# each face as origin, across and down, in fractions of the box
FACE_QUADS = {
    "north": ((1, 1, 0), (-1, 0, 0), (0, -1, 0)), "south": ((0, 1, 1), (1, 0, 0), (0, -1, 0)),
    "west": ((0, 1, 0), (0, 0, 1), (0, -1, 0)), "east": ((1, 1, 1), (0, 0, -1), (0, -1, 0)),
    "up": ((0, 1, 0), (1, 0, 0), (0, 0, 1)), "down": ((0, 0, 1), (1, 0, 0), (0, 0, -1)),
}


def picture(atlas, elements, view, behind=(), size=128, over=3):
    """Renders baked elements the way the inventory shows them (orthographic, through a gui display transform). Elements in
    `behind` hide what is behind them but are not drawn, which leaves a chip's parts alone as a layer over the weapon."""
    big = size * over
    image = Image.new("RGBA", (big, big))
    pixels, texels = image.load(), atlas.load()
    depth = [-1e9] * (big * big)
    m = matrix(view["rotation"])
    scale, shift = view["scale"][0], view["translation"]
    solid = [(e, False) for e in behind] + [(e, True) for e in elements]
    for e, drawn in solid:
        turn = e.get("rotation")
        spin = None
        if turn:
            angles = [0, 0, 0]
            angles["xyz".index(turn["axis"])] = turn["angle"]
            spin = matrix(angles)

        def place(f):
            p = [e["from"][i] + f[i] * (e["to"][i] - e["from"][i]) for i in range(3)]
            if spin:
                rel = apply(spin, [p[i] - turn["origin"][i] for i in range(3)])
                p = [rel[i] + turn["origin"][i] for i in range(3)]
            v = apply(m, [c - 8 for c in p])
            x, y, z = (v[i] * scale + shift[i] for i in range(3))
            return ((x + 8) * big / 16, (8 - y) * big / 16, z)

        for name, face in e["faces"].items():
            o, du, dv = FACE_QUADS[name]
            a = place(o)
            b = place([o[i] + du[i] for i in range(3)])
            c = place([o[i] + dv[i] for i in range(3)])
            ux, uy, uz = (b[i] - a[i] for i in range(3))
            vx, vy, vz = (c[i] - a[i] for i in range(3))
            det = ux * vy - uy * vx
            if abs(det) < 1e-9:
                continue
            nx, ny, nz = uy * vz - uz * vy, uz * vx - ux * vz, det
            length = math.sqrt(nx * nx + ny * ny + nz * nz * (big / 16) ** 2)
            light = 1.0 if e.get("light_emission") else 0.6 + 0.4 * abs(nz * big / 16) / length
            u0, v0, u1, v1 = (t * atlas.width / 16 for t in face["uv"])
            xs = (a[0], b[0], c[0], b[0] + vx)
            ys = (a[1], b[1], c[1], b[1] + vy)
            for py in range(max(0, int(min(ys))), min(big, int(max(ys)) + 1)):
                for px in range(max(0, int(min(xs))), min(big, int(max(xs)) + 1)):
                    rx, ry = px + 0.5 - a[0], py + 0.5 - a[1]
                    u = (rx * vy - ry * vx) / det
                    v = (ux * ry - uy * rx) / det
                    if not (0 <= u <= 1 and 0 <= v <= 1):
                        continue
                    z = a[2] + u * uz + v * vz
                    if z <= depth[py * big + px]:
                        continue
                    r, g, blue, alpha = texels[min(int(u0 + u * (u1 - u0)), int(u1) - 1), min(int(v0 + v * (v1 - v0)), int(v1) - 1)]
                    if alpha < 128:
                        continue
                    depth[py * big + px] = z
                    pixels[px, py] = (int(r * light), int(g * light), int(blue * light), 255) if drawn else (0, 0, 0, 0)
    small = image.resize((size, size), Image.BOX)
    small.putalpha(small.getchannel("A").point(lambda x: 255 if x >= 110 else 0))
    return small


def icons(item, atlas, base, baked_parts, slots, view):
    """Writes the flat icon of one weapon: the weapon itself and one transparent sheet per chip level, all in one view. Later
    chips' sheets are a little thicker, so they sit on top from either side. `baked_parts` is keyed by `<chip>_<level>`."""
    sheets = [(item, base, (), 0)]
    for index, (chip_name, levels) in enumerate(slots):
        for t in range(1, levels + 1):
            sheets.append((f"{item}/{chip_name}_{t}", baked_parts[f"{chip_name}_{t}"], base, index + 1))
    for key, elements, behind, layer in sheets:
        path = os.path.join(WEAPONS_OUT, "textures", "item", "icon", *key.split("/")) + ".png"
        os.makedirs(os.path.dirname(path), exist_ok=True)
        picture(atlas, elements, view, behind).save(path)
        d = round(0.02 * (layer + 1), 2)
        face = {"uv": [0, 0, 16, 16], "texture": "#icon"}
        write(os.path.join(WEAPONS_OUT, "models", "item", "icon", key + ".json"), {
            "textures": {"icon": f"arcweapons:item/icon/{key}", "particle": f"arcweapons:item/icon/{key}"},
            "elements": [{"from": [0, 0, round(8 - d, 2)], "to": [16, 16, round(8 + d, 2)], "faces": {"south": face, "north": face}}],
            "display": {"ground": {"rotation": [0, 0, 0], "translation": [0, 2, 0], "scale": [0.5] * 3},
                        "fixed": {"rotation": [0, 180, 0], "translation": [0, 0, 0], "scale": [1] * 3}}})


def flat_in_the_world(item, slots, full):
    """The item's model: its flat icon when dropped or framed, `full` everywhere else (hands, inventory, the Charging Station)."""
    def ref(path):
        return {"type": "minecraft:model", "model": "arcweapons:item/icon/" + path}

    parts = [ref(item)]
    for index, (chip_name, levels) in enumerate(slots):
        parts.append({"type": "minecraft:range_dispatch", "property": "minecraft:custom_model_data", "index": index,
                      "entries": [{"threshold": t, "model": ref(f"{item}/{chip_name}_{t}")} for t in range(1, levels + 1)],
                      "fallback": {"type": "minecraft:empty"}})
    return {"type": "minecraft:select", "property": "minecraft:display_context",
            "cases": [{"when": ["ground", "fixed"], "model": {"type": "minecraft:composite", "models": parts}}], "fallback": full}


def rifle_model():
    """The rifle and every chip's parts, painted into one atlas, with the item definitions that switch the parts on."""
    pieces = rifle_models.augments()
    body = rifle_models.rifle()
    atlas, models = detail_models.bake({"rifle": body, **pieces})
    tex = os.path.join(COMMON, "textures", "item")
    os.makedirs(tex, exist_ok=True)
    atlas.save(os.path.join(tex, "arc_rifle_model.png"))
    texture = "arcweapons:item/arc_rifle_model"
    # the rifle is about twice as long as the drill, so everything is smaller than the drill's display
    hand = {"rotation": [0, 0, 0], "translation": [-1.0, 5.7, 0.5], "scale": [0.3, 0.3, 0.3]}
    other = {"rotation": [0, 0, 0], "translation": [0, 1, -3], "scale": [0.4, 0.4, 0.4]}
    icon = {"rotation": gui_rotation(-65, 15, 38), "translation": [0, 0, 0], "scale": [0.46, 0.46, 0.46]}
    preview = {"rotation": [20, -65, 0], "translation": [0, 0, 0], "scale": [2.0, 2.0, 2.0]}
    ground = {"rotation": [0, 0, 0], "translation": [0, 2, 0], "scale": [0.28, 0.28, 0.28]}
    fixed = {"rotation": gui_rotation(-90, 0, 35), "translation": [0, 0, 0], "scale": [0.45, 0.45, 0.45]}
    display = {"gui": icon, "ground": ground, "fixed": fixed, "firstperson_righthand": hand, "firstperson_lefthand": hand,
              "thirdperson_righthand": other, "thirdperson_lefthand": other}
    models_dir = os.path.join(COMMON, "models", "item")

    def piece(path, elements):
        write(os.path.join(models_dir, path + ".json"), {"textures": {"atlas": texture, "particle": texture}, "elements": elements, "display": display})
        write(os.path.join(models_dir, "preview", path + ".json"), {"parent": "arcweapons:item/" + path, "display": {"gui": preview}})

    def layers(folder):
        out = [{"type": "minecraft:model", "model": f"arcweapons:item/{folder}arc_rifle"}]
        for index, (name, tiers) in enumerate(rifle_models.AUGMENT_TIERS.items()):
            out.append({"type": "minecraft:range_dispatch", "property": "minecraft:custom_model_data", "index": index,
                        "entries": [{"threshold": t, "model": {"type": "minecraft:model", "model": f"arcweapons:item/{folder}augment/{name}_{t}"}} for t in range(1, tiers + 1)],
                        "fallback": {"type": "minecraft:empty"}})
        return {"type": "minecraft:composite", "models": out}

    piece("arc_rifle", models["rifle"])
    for name, tiers in rifle_models.AUGMENT_TIERS.items():
        for t in range(1, tiers + 1):
            piece(f"augment/{name}_{t}", models[f"{name}_{t}"])
    slots = list(rifle_models.AUGMENT_TIERS.items())
    # framed wide enough for the biggest chip parts, so every sheet shares one frame
    most = [e for name, tiers in slots for e in pieces[f"{name}_{tiers}"]]
    icons("arc_rifle", atlas, models["rifle"], models, slots, fitted(body + most, icon["rotation"], 15.5, 15.5))
    write(os.path.join(OUT, "items", "arc_rifle.json"), {"model": flat_in_the_world("arc_rifle", slots, layers(""))})
    write(os.path.join(OUT, "items", "arc_rifle_preview.json"), {"oversized_in_gui": True, "model": layers("preview/")})
    return models


# ---- the pistol, SMG, bow and sword

MAX_LEVEL = {"capacity": 5, "efficiency": 5, "range": 5, "targeting": 1, "chain_arc": 5, "pierce": 5, "static_stun": 5, "looting": 3,
             "collector": 1, "life_draw": 3, "ricochet": 3, "overdrive": 5, "multishot": 3, "parry": 3}
SHARED_TAIL = ["static_stun", "looting", "collector", "life_draw"]
WEAPON_SLOTS = {
    "pistol": ["capacity", "efficiency", "range", "targeting", "ricochet", "pierce"] + SHARED_TAIL,
    "smg": ["capacity", "efficiency", "range", "targeting", "overdrive", "pierce"] + SHARED_TAIL,
    "bow": ["capacity", "efficiency", "range", "targeting", "multishot"] + SHARED_TAIL,
    "sword": ["capacity", "efficiency", "targeting", "chain_arc", "parry"] + SHARED_TAIL,
}


def matrix(rotation):
    """A display rotation as a matrix, the way the game builds it: X, then Y, then Z."""
    def turn(axis, degrees):
        c, s = math.cos(math.radians(degrees)), math.sin(math.radians(degrees))
        i, j = [(1, 2), (2, 0), (0, 1)][axis]
        m = [[float(r == k) for k in range(3)] for r in range(3)]
        m[i][i], m[i][j], m[j][i], m[j][j] = c, -s, s, c
        return m

    def times(a, b):
        return [[sum(a[r][k] * b[k][c] for k in range(3)) for c in range(3)] for r in range(3)]

    return times(turn(0, rotation[0]), times(turn(1, rotation[1]), turn(2, rotation[2])))


def apply(m, v):
    return [sum(m[r][k] * v[k] for k in range(3)) for r in range(3)]


def corners(elements):
    for e in elements:
        for x in (e["from"][0], e["to"][0]):
            for y in (e["from"][1], e["to"][1]):
                for z in (e["from"][2], e["to"][2]):
                    p = [x, y, z]
                    turn = e.get("rotate")
                    if turn:
                        axis = "xyz".index(turn["axis"])
                        rotation = [0, 0, 0]
                        rotation[axis] = turn["angle"]
                        rel = apply(matrix(rotation), [p[i] - turn["origin"][i] for i in range(3)])
                        p = [rel[i] + turn["origin"][i] for i in range(3)]
                    yield p


def held(rotation, scale, grip, at):
    """The display transform that turns and scales a model and puts its grip point at `at`."""
    offset = apply(matrix(rotation), [(grip[i] - 8) * scale for i in range(3)])
    return {"rotation": rotation, "translation": [round(at[i] - offset[i], 2) for i in range(3)], "scale": [scale] * 3}


def fitted(elements, rotation, width, height):
    """The display transform that turns a model, scales it to fit a width by height pixel box and centers it there."""
    m = matrix(rotation)
    points = [apply(m, [c - 8 for c in p]) for p in corners(elements)]
    lo = [min(p[i] for p in points) for i in range(2)]
    hi = [max(p[i] for p in points) for i in range(2)]
    scale = round(min(4.0, width / (hi[0] - lo[0]), height / (hi[1] - lo[1])), 3)
    center = [(lo[i] + hi[i]) / 2 for i in range(2)]
    return {"rotation": rotation, "translation": [round(-center[0] * scale, 2), round(-center[1] * scale, 2), 0], "scale": [scale] * 3}


def settle(elements):
    """Sinks a face by a hair wherever two boxes' faces would share a plane and flicker against each other."""
    out = [dict(e, **{"from": list(e["from"]), "to": list(e["to"])}) for e in elements]
    for _ in range(40):
        moved = False
        flat = [e for e in out if not e.get("rotate")]
        for i, a in enumerate(flat):
            for b in flat[i + 1:]:
                hit = check_zfight.clash(a, b)
                if hit:
                    axis, sign, _, _ = hit
                    side = "to" if sign > 0 else "from"
                    b[side][axis] = round(b[side][axis] - sign * 0.017, 4)
                    moved = True
        if not moved:
            return out
    raise ValueError("coplanar faces did not settle")


def weapon_elements():
    return {name: settle(build()) for name, build in weapon_models.WEAPONS.items()}


def bow_drawn(elements, pull):
    """The bow with its string pulled back by `pull` units to a nock, and a plasma arrow on it."""
    string = weapon_models._base["bow"]()[-1]
    out = [e for e in elements if not (e["material"] == string["material"] and abs(e["from"][1] - string["from"][1]) < 0.1
                                       and abs(e["to"][1] - string["to"][1]) < 0.1)]
    top, bottom = string["to"][1] - 0.6, string["from"][1] + 0.6
    mid, z = (top + bottom) / 2, (string["from"][2] + string["to"][2]) / 2
    nock = z + pull
    for tip, sign in ((top, 1), (bottom, -1)):
        length = math.hypot(tip - mid, pull)
        angle = round(-sign * math.degrees(math.atan2(pull, abs(tip - mid))), 2)
        lo, hi = sorted((mid, mid + sign * length))
        out.append(detail_models.box([7.7, lo, nock - 0.3], [8.3, hi, nock + 0.3], "plasma_violet", True,
                                     {"origin": [8, mid, nock], "axis": "x", "angle": angle}))
    out.append(detail_models.box([4.85, mid - 0.4, nock - 24], [5.55, mid + 0.4, nock], "plasma_violet", True))
    out.append(detail_models.box([5.55, mid - 0.25, nock - 0.6], [7.7, mid + 0.25, nock], "plasma_violet", True))
    return out


def docked(elements):
    """The same model lying along z with its top end toward -z, for the Charging Station, which draws models as they are."""
    out = []
    for e in elements:
        a, b = e["from"], e["to"]
        rotate = e.get("rotate")
        if rotate:
            o = rotate["origin"]
            axis, angle = {"x": ("x", rotate["angle"]), "y": ("z", -rotate["angle"]), "z": ("y", rotate["angle"])}[rotate["axis"]]
            rotate = {"origin": [o[0], o[2], 16 - o[1]], "axis": axis, "angle": angle}
        out.append(detail_models.box([a[0], a[2], 16 - b[1]], [b[0], b[2], 16 - a[1]], e["material"], e["glows"], rotate))
    return out


def weapon_displays(name, elements):
    # the rifle's own hand transforms are the reference: each gun's grip lands where the rifle's does
    rifle_grip = [8, 3.5, 16.1]
    first = [-1.0 + 0.3 * (rifle_grip[0] - 8), 5.7 + 0.3 * (rifle_grip[1] - 8), 0.5 + 0.3 * (rifle_grip[2] - 8)]
    third = [0.4 * (rifle_grip[0] - 8), 1 + 0.4 * (rifle_grip[1] - 8), -3 + 0.4 * (rifle_grip[2] - 8)]
    # the other four sit lower and nearer the screen than the rifle
    first = [first[0], first[1] - 1.3, first[2] + 1.8]
    if name == "pistol":
        grip = [8, 3.45, 17.5]
        fp, tp = held([0, 0, 0], 0.34, grip, first), held([0, 0, 0], 0.42, grip, third)
        icon, fixed, bay, ground = gui_rotation(-65, 15, 38), gui_rotation(-90, 0, 35), [20, -65, 0], 0.34
    elif name == "smg":
        grip = [8, 3.7, 17.45]
        fp, tp = held([0, 0, 0], 0.29, grip, first), held([0, 0, 0], 0.38, grip, third)
        icon, fixed, bay, ground = gui_rotation(-65, 15, 38), gui_rotation(-90, 0, 35), [20, -65, 0], 0.27
    elif name == "bow":
        grip = [8, 4.7, 5.5]
        fp, tp = held([15, 8, 0], 0.27, grip, [-1.5, 2.7, 2.8]), held([0, 0, 0], 0.36, grip, third)
        icon, fixed, bay, ground = gui_rotation(-90, 0, -45), gui_rotation(-90, 0, -45), gui_rotation(-72, 12, -90), 0.26
    else:
        grip = [8, -6.5, 8]
        fp, tp = held([-20, -80, 8], 0.3, grip, [0.5, 1.3, 3.3]), held([-55, 90, 0], 0.42, grip, third)
        icon, fixed, bay, ground = gui_rotation(0, 0, -45), gui_rotation(0, 0, -45), gui_rotation(-18, 12, -90), 0.25
    display = {"gui": fitted(elements, icon, 15.5, 15.5), "fixed": fitted(elements, fixed, 15, 15),
               "ground": {"rotation": [0, 0, 0], "translation": [0, 2, 0], "scale": [ground] * 3},
               "firstperson_righthand": fp, "firstperson_lefthand": fp, "thirdperson_righthand": tp, "thirdperson_lefthand": tp}
    return display, fitted(elements, bay, 62, 46)


def weapon_parts(name, elements):
    """Every chip level's parts for one weapon, sunk clear of the weapon itself and of the earlier chips' largest parts."""
    out, fitted_so_far = {}, list(elements)
    for chip_name in WEAPON_SLOTS[name]:
        for t in range(1, MAX_LEVEL[chip_name] + 1):
            parts = weapon_chips.PARTS[name](chip_name, t)
            out[f"{chip_name}_{t}"] = settle(fitted_so_far + parts)[len(fitted_so_far):]
        fitted_so_far += out[f"{chip_name}_{MAX_LEVEL[chip_name]}"]
    return out


def weapon_item(name, base, part):
    """Laid out like the rifle's: the base model, then one range dispatch per chip slot, indexed by the weapon's slot order."""
    parts = [base]
    for index, chip_name in enumerate(WEAPON_SLOTS[name]):
        parts.append({"type": "minecraft:range_dispatch", "property": "minecraft:custom_model_data", "index": index,
                      "entries": [{"threshold": t, "model": part(f"{chip_name}_{t}")} for t in range(1, MAX_LEVEL[chip_name] + 1)],
                      "fallback": {"type": "minecraft:empty"}})
    return {"type": "minecraft:composite", "models": parts}


def weapon_assets():
    def ref(path):
        return {"type": "minecraft:model", "model": "arcweapons:item/" + path}

    models_dir = os.path.join(WEAPONS_OUT, "models", "item")
    for name, elements in weapon_elements().items():
        item = "arc_" + name
        dockable = name in ("bow", "sword")
        variants = {item: elements}
        if name == "bow":
            for i, pull in enumerate((5, 9, 13)):
                variants[f"arc_bow_pulling_{i}"] = settle(bow_drawn(elements, pull))
        if dockable:
            variants[item + "_dock"] = settle(docked(elements))
        parts = weapon_parts(name, elements)
        for key, list_ in parts.items():
            variants[f"augment/{item}/{key}"] = list_
            if dockable:
                # the same parts in the dock model's pose
                dock = variants[item + "_dock"]
                variants[f"augment/{item}_dock/{key}"] = settle(dock + docked(list_))[len(dock):]
        for key, list_ in variants.items():
            for p in [v for e in list_ for v in e["from"] + e["to"]]:
                assert -16 <= p <= 32, (key, p)
        atlas, baked = detail_models.bake(variants)
        os.makedirs(os.path.join(WEAPONS_OUT, "textures", "item"), exist_ok=True)
        atlas.save(os.path.join(WEAPONS_OUT, "textures", "item", item + "_model.png"))
        texture = f"arcweapons:item/{item}_model"
        display, bay = weapon_displays(name, elements)
        for key, list_ in baked.items():
            write(os.path.join(models_dir, key + ".json"), {"textures": {"atlas": texture, "particle": texture}, "elements": list_, "display": display})
        for path in [item] + [f"augment/{item}/{key}" for key in parts]:
            write(os.path.join(models_dir, "preview", path + ".json"), {"parent": "arcweapons:item/" + path, "display": {"gui": bay}})

        def posed(path, dock_path):
            if not dockable:
                return ref(path)
            return {"type": "minecraft:select", "property": "minecraft:display_context",
                    "cases": [{"when": "none", "model": ref(dock_path)}], "fallback": ref(path)}

        base = ref(item)
        if name == "bow":
            base = {"type": "minecraft:condition", "property": "minecraft:using_item", "on_false": ref(item),
                    "on_true": {"type": "minecraft:range_dispatch", "property": "minecraft:use_duration", "scale": 0.05,
                                "entries": [{"threshold": 0.65, "model": ref("arc_bow_pulling_1")}, {"threshold": 0.9, "model": ref("arc_bow_pulling_2")}],
                                "fallback": ref("arc_bow_pulling_0")}}
        if dockable:
            base = {"type": "minecraft:select", "property": "minecraft:display_context",
                    "cases": [{"when": "none", "model": ref(item + "_dock")}], "fallback": base}
        slots = [(chip_name, MAX_LEVEL[chip_name]) for chip_name in WEAPON_SLOTS[name]]
        most = [e for chip_name, levels in slots for e in parts[f"{chip_name}_{levels}"]]
        icons(item, atlas, baked[item], {key: baked[f"augment/{item}/{key}"] for key in parts}, slots,
              fitted(elements + most, display["gui"]["rotation"], 15.5, 15.5))
        full = weapon_item(name, base, lambda key: posed(f"augment/{item}/{key}", f"augment/{item}_dock/{key}"))
        write(os.path.join(WEAPONS_OUT, "items", item + ".json"), {"model": flat_in_the_world(item, slots, full)})
        write(os.path.join(WEAPONS_OUT, "items", item + "_preview.json"),
              {"oversized_in_gui": True, "model": weapon_item(name, ref("preview/" + item), lambda key: ref(f"preview/augment/{item}/{key}"))})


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
    flat = lambda n: {"parent": "minecraft:item/generated", "textures": {"layer0": "arcweapons:item/" + n}}
    items = ["rifle_stock", "helix_coil"] + [g + "_upgrade" for g in GLYPHS]
    for n in items:
        write(os.path.join(COMMON, "models", "item", n + ".json"), flat(n))
        write(os.path.join(OUT, "items", n + ".json"), {"model": {"type": "minecraft:model", "model": "arcweapons:item/" + n}})
    shutil.rmtree(os.path.join(WEAPONS_OUT, "models", "item", "icon"), ignore_errors=True)
    shutil.rmtree(os.path.join(WEAPONS_OUT, "textures", "item", "icon"), ignore_errors=True)
    rifle_model()
    weapon_assets()
    for copy in COPIES:
        for folder in ("items", "models", "textures"):
            shutil.rmtree(os.path.join(copy, folder), ignore_errors=True)
            shutil.copytree(os.path.join(WEAPONS_OUT, folder), os.path.join(copy, folder))


if __name__ == "__main__":
    sys.exit(main())
