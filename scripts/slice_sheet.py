"""Cuts art/item_sheet.png (a 3x3 sheet made with an image model) into the mod's 64x64 item textures.
Order, left to right and top to bottom: friend_filter, hostile_lock, chain_arc, pierce, static_stun, looting, collector,
rifle_stock, helix_coil. Run from the repo root: python scripts/slice_sheet.py
"""
import os
from PIL import Image

ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
# the first cell (a shield) is from before the two targeting chips were merged and is skipped
NAMES = [None, "targeting_upgrade", "chain_arc_upgrade", "pierce_upgrade", "static_stun_upgrade",
         "looting_upgrade", "collector_upgrade", "rifle_stock", "helix_coil"]
OUT = os.path.join(ROOT, "common", "src", "main", "resources", "assets", "arcweapons", "textures", "item")


def main():
    sheet = Image.open(os.path.join(ROOT, "art", "item_sheet.png")).convert("RGBA")
    cell = sheet.width // 3
    for i, name in enumerate(NAMES):
        if name is None:
            continue
        tile = sheet.crop(((i % 3) * cell, (i // 3) * cell, (i % 3 + 1) * cell, (i // 3 + 1) * cell))
        # the sheet's background is black or empty: anything darker than the chip plate and outside the icon is background
        px = tile.load()
        for y in range(tile.height):
            for x in range(tile.width):
                r, g, b, a = px[x, y]
                if a < 40 or (r < 14 and g < 14 and b < 14):
                    px[x, y] = (0, 0, 0, 0)
        box = tile.getbbox()
        icon = tile.crop(box)
        size = 62 if name.endswith("_upgrade") else 54
        scale = size / max(icon.size)
        icon = icon.resize((max(1, round(icon.width * scale)), max(1, round(icon.height * scale))), Image.LANCZOS)
        out = Image.new("RGBA", (64, 64), (0, 0, 0, 0))
        out.paste(icon, ((64 - icon.width) // 2, (64 - icon.height) // 2), icon)
        out.save(os.path.join(OUT, name + ".png"))
        print(name, box, out.size)


if __name__ == "__main__":
    main()
