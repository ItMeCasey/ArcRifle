"""Draws art/rifle_preview.png from the rifle's model JSON: three views of its boxes, flat shaded. Not the game's renderer."""
import json, math, os
from PIL import Image, ImageDraw

ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
ASSETS = os.path.join(ROOT, "common", "src", "main", "resources", "assets", "arcweapons")
model = json.load(open(os.path.join(ASSETS, "models", "item", "arc_rifle.json")))
import glob
top = {}
for f in glob.glob(os.path.join(ASSETS, "models", "item", "augment", "*.json")):
    name, level = os.path.basename(f)[:-5].rsplit("_", 1)
    if int(level) >= top.get(name, (0, None))[0]:
        top[name] = (int(level), f)
for _, f in top.values():
    model["elements"] += json.load(open(f))["elements"]
atlas = Image.open(os.path.join(ASSETS, "textures", "item", "arc_rifle_model.png")).convert("RGBA")

def color(face):
    u = face["uv"]
    return atlas.getpixel((int(u[0]) + 1, int(u[1]) + 1))[:3]

def view(yaw, pitch, size=520, scale=12):
    img = Image.new("RGB", (size, size), (44, 46, 54))
    d = ImageDraw.Draw(img)
    cy, sy = math.cos(math.radians(yaw)), math.sin(math.radians(yaw))
    cp, sp = math.cos(math.radians(pitch)), math.sin(math.radians(pitch))
    def proj(p):
        x, y, z = p[0] - 8, p[1] - 8, p[2] - 10
        x, z = x * cy + z * sy, -x * sy + z * cy
        y, z = y * cp - z * sp, y * sp + z * cp
        return (size / 2 + x * scale, size / 2 - y * scale), z
    polys = []
    for el in model["elements"]:
        (x0, y0, z0), (x1, y1, z1) = el["from"], el["to"]
        faces = {
            "north": [(x0, y0, z0), (x1, y0, z0), (x1, y1, z0), (x0, y1, z0)],
            "south": [(x0, y0, z1), (x1, y0, z1), (x1, y1, z1), (x0, y1, z1)],
            "west": [(x0, y0, z0), (x0, y0, z1), (x0, y1, z1), (x0, y1, z0)],
            "east": [(x1, y0, z0), (x1, y0, z1), (x1, y1, z1), (x1, y1, z0)],
            "down": [(x0, y0, z0), (x1, y0, z0), (x1, y0, z1), (x0, y0, z1)],
            "up": [(x0, y1, z0), (x1, y1, z0), (x1, y1, z1), (x0, y1, z1)],
        }
        shade = {"up": 1.0, "north": 0.85, "south": 0.7, "east": 0.8, "west": 0.8, "down": 0.55}
        for name, quad in faces.items():
            pts = [proj(p) for p in quad]
            depth = sum(p[1] for p in pts) / 4
            rgb = tuple(int(c * shade[name]) for c in color(el["faces"][name]))
            polys.append((depth, [p[0] for p in pts], rgb))
    for _, pts, rgb in sorted(polys, key=lambda t: -t[0]):
        d.polygon(pts, fill=rgb, outline=(10, 10, 12))
    return img

sheet = Image.new("RGB", (520 * 3, 520))
for i, (yaw, pitch) in enumerate([(90, 6), (125, 20), (-35, 20)]):
    sheet.paste(view(yaw, pitch), (520 * i, 0))
os.makedirs(os.path.join(ROOT, "art"), exist_ok=True)
sheet.save(os.path.join(ROOT, "art", "rifle_preview.png"))
