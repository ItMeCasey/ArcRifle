"""The banner at the top of the CurseForge description and the GitHub social preview, from the logo.

Run from the repository root after make_icon.py: python branding/source/make_banner.py
"""
from pathlib import Path

from PIL import Image, ImageDraw, ImageFont

HERE = Path(__file__).resolve().parent
OUT = HERE.parent / "banners"


def banner(width, height, icon_size, text_size):
    image = Image.new("RGB", (width, height))
    draw = ImageDraw.Draw(image)
    for y in range(height):
        t = y / height
        draw.line([0, y, width, y], fill=tuple(int(a + (b - a) * t) for a, b in zip((15, 14, 26), (38, 24, 18))))
    draw.rectangle([0, 0, width - 1, height - 1], outline=(58, 42, 30), width=max(2, height // 75))
    icon = Image.open(HERE.parent / "icon" / "icon_512.png").convert("RGBA").resize((icon_size, icon_size), Image.LANCZOS)
    font = ImageFont.truetype("arialbd.ttf", text_size)
    box = draw.textbbox((0, 0), "Arc Rifle", font=font)
    gap = icon_size // 4
    left = (width - icon_size - gap - (box[2] - box[0])) // 2
    image.paste(icon, (left, (height - icon_size) // 2), icon)
    x, y = left + icon_size + gap, (height - (box[3] - box[1])) // 2 - box[1]
    shadow = max(2, text_size // 18)
    draw.text((x + shadow, y + shadow), "Arc Rifle", font=font, fill=(90, 40, 0))
    draw.text((x, y), "Arc Rifle", font=font, fill=(255, 182, 46))
    return image


OUT.mkdir(parents=True, exist_ok=True)
banner(1600, 300, 230, 150).save(OUT / "banner.png", optimize=True)
banner(1280, 640, 360, 190).save(OUT / "social.png", optimize=True)
print("wrote", OUT)
