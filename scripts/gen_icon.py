#!/usr/bin/env python3
"""Draws the mod icon: a shulker box hanging from a belt loop. 16x16 pixel art, scaled up without smoothing."""
from pathlib import Path
from PIL import Image

ROOT = Path(__file__).resolve().parent.parent
ART = [
    "................",
    ".....GGGGGG.....",
    "....Gg....gG....",
    "....G......G....",
    "..LLGLLLLLLGLL..",
    ".LllllllllllllD.",
    ".LlmmmmmmmmmmlD.",
    ".LlmmmmmmmmmmlD.",
    ".DDDDDDDDDDDDDD.",
    "..MmmmmmmmmmmK..",
    "..MmmmkkkkmmmK..",
    "..MmmmkllkmmmK..",
    "..MmmmkkkkmmmK..",
    "..MmmmmmmmmmmK..",
    "..KKKKKKKKKKKK..",
    "................",
]
COLORS = {
    ".": (0, 0, 0, 0),
    "G": (240, 190, 70, 255), "g": (170, 115, 40, 255),
    "L": (190, 150, 205, 255), "l": (160, 115, 180, 255), "m": (135, 95, 155, 255),
    "M": (150, 105, 170, 255), "D": (95, 65, 115, 255), "K": (70, 45, 90, 255), "k": (85, 55, 105, 255),
}


def main():
    art = Image.new("RGBA", (16, 16))
    art.putdata([COLORS[c] for row in ART for c in row])
    target = ROOT / "src/main/resources/assets/shulker_accessories/icon.png"
    target.parent.mkdir(parents=True, exist_ok=True)
    art.resize((128, 128), Image.NEAREST).save(target)
    (ROOT / "docs").mkdir(exist_ok=True)
    tile = Image.new("RGBA", (400, 400), (38, 30, 48, 255))
    big = art.resize((352, 352), Image.NEAREST)
    tile.alpha_composite(big, (24, 24))
    tile.save(ROOT / "docs/icon.png")


if __name__ == "__main__":
    main()
