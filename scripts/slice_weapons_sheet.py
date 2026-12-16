"""Cuts art/weapons_sheet.jpg (a 3x3 sheet on black) into the 64x64 item textures of the weapon parts and the Energy Cell. The
sheet's last four cells are older chip art: the chip textures come from art/weapon_chips_sheet.jpg and are not written here. Run from the repo root: python scripts/slice_weapons_sheet.py
"""
from pathlib import Path

from PIL import Image, ImageDraw

ROOT = Path(__file__).resolve().parent.parent
OUT = ROOT / "common/src/main/resources/assets/arcweapons/textures/item"
if not OUT.exists():
    OUT = ROOT / "common/src/main/resources/assets/arcweapons/textures/item"
NAMES = ["energy_cell", "pistol_frame", "smg_receiver", "bow_limb", "blade_emitter"]
KEY = (255, 0, 255)


def main():
    sheet = Image.open(ROOT / "art/weapons_sheet.jpg").convert("RGB")
    cell = sheet.width // 3
    for i, name in enumerate(NAMES):
        tile = sheet.crop(((i % 3) * cell, (i // 3) * cell, (i % 3 + 1) * cell, (i // 3 + 1) * cell))
        # the background is the near-black reachable from the cell's edge, so dark plates inside an icon stay
        marked = tile.copy()
        for x in range(0, cell, 16):
            for seed in ((x, 0), (x, cell - 1), (0, x), (cell - 1, x)):
                if marked.getpixel(seed) != KEY and sum(marked.getpixel(seed)) < 60:
                    ImageDraw.floodfill(marked, seed, KEY, thresh=42)
        icon = tile.convert("RGBA")
        src, dst = marked.load(), icon.load()
        for y in range(cell):
            for x in range(cell):
                if src[x, y] == KEY:
                    dst[x, y] = (0, 0, 0, 0)
        icon = icon.crop(icon.getbbox())
        scale = 62 / max(icon.size)
        icon = icon.resize((max(1, round(icon.width * scale)), max(1, round(icon.height * scale))), Image.LANCZOS)
        out = Image.new("RGBA", (64, 64))
        out.paste(icon, ((64 - icon.width) // 2, (64 - icon.height) // 2), icon)
        out.save(OUT / f"{name}.png", optimize=True)
        print("wrote", name)


if __name__ == "__main__":
    main()
