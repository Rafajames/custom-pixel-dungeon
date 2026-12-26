#!/usr/bin/env python3
"""Fragmentos de armadura, varinha e anel: o fragmento de arma (james_fragment.png) com outras cores."""
from pathlib import Path
from PIL import Image

ITEMS = Path(__file__).resolve().parent.parent / "core/src/main/assets/sprites/items"
BASE = [(232, 244, 244), (150, 200, 208), (106, 160, 170), (90, 130, 150)]
CORES = {
    "armor": [(244, 226, 200), (214, 150, 96), (168, 104, 64), (128, 80, 60)],
    "wand": [(240, 226, 250), (186, 136, 224), (138, 92, 184), (104, 72, 150)],
    "ring": [(255, 248, 204), (250, 208, 84), (208, 152, 48), (160, 108, 44)],
}
base = Image.open(ITEMS / "james_fragment.png").convert("RGBA")
for nome, cores in CORES.items():
    troca = dict(zip(BASE, cores))
    novo = base.copy()
    for x in range(novo.width):
        for y in range(novo.height):
            r, g, b, a = novo.getpixel((x, y))
            if a:
                novo.putpixel((x, y), troca.get((r, g, b), (r, g, b)) + (a,))
    novo.save(ITEMS / f"james_fragment_{nome}.png")
