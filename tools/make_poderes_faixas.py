"""Ícones da Névoa Gélida, Queda Espectral, Corrente do Pacto e Ataque Conjunto, e a katana gigante da Queda.
Tudo recortado ou recolorido das figuras do próprio jogo.

Uso: python3 tools/make_poderes_faixas.py
"""
from pathlib import Path
from PIL import Image, ImageOps

A = Path(__file__).resolve().parent.parent / "core/src/main/assets"
SOUL = [(0x0F, 0x3A, 0x2A), (0x3F, 0x80, 0x5E), (0xA0, 0xE0, 0xB8), (0xF0, 0xFF, 0xF4)]
ICE = [(0x26, 0x4E, 0x78), (0x4A, 0x86, 0xBE), (0x9F, 0xDC, 0xFF), (0xF0, 0xFC, 0xFF)]


def load(p):
    return Image.open(A / p).convert("RGBA")


def ramp(im, colors):
    """troca as cores mantendo o claro e escuro do desenho"""
    out = im.copy()
    lum = [sum(im.getpixel((x, y))[:3]) / 3 for x in range(im.width) for y in range(im.height) if im.getpixel((x, y))[3]]
    lo, hi = min(lum), max(lum)
    for x in range(im.width):
        for y in range(im.height):
            r, g, b, a = im.getpixel((x, y))
            if a:
                k = ((r + g + b) / 3 - lo) / max(1, hi - lo)
                out.putpixel((x, y), colors[min(3, int(k * 4))] + (a,))
    return out


def paste(to, im, at):
    layer = Image.new("RGBA", to.size)
    layer.paste(im, at)
    to.alpha_composite(layer)


def icon():
    return Image.new("RGBA", (16, 16))


# Névoa Gélida: a fumaça do Shattered em tons de gelo, com o floco da Nova de Gelo no meio
puff = load("effects/specks/steam.png")
puff = puff.crop(puff.getbbox())
print("fumaça", puff.size)
mist = icon()
# contorno, corpo e luz: o mesmo sopro três vezes, um ponto deslocado
def solid(im, c):
    out = Image.new("RGBA", im.size)
    for x in range(im.width):
        for y in range(im.height):
            if im.getpixel((x, y))[3] > 60: out.putpixel((x, y), c + (255,))
    return out
spots = [(0, 6), (4, 3), (9, 5), (3, 9), (8, 9)]
for dx, dy, c in ((-1, 0, ICE[0]), (1, 0, ICE[0]), (0, -1, ICE[0]), (0, 1, ICE[0]), (0, 0, ICE[1])):
    for (x, y) in spots:
        s = solid(puff, c)
        paste(mist, s, (x + dx, y + dy))
# luz de cima: o corpo logo abaixo do contorno
for x in range(16):
    for y in range(1, 8):
        if mist.getpixel((x, y))[:3] == ICE[1] and mist.getpixel((x, y - 1))[:3] in (ICE[0], (0, 0, 0)):
            mist.putpixel((x, y), ICE[2] + (255,))
for x, y in ((7, 5), (7, 6), (7, 7), (7, 8), (7, 9), (7, 10), (7, 11), (4, 8), (5, 8), (6, 8), (8, 8), (9, 8), (10, 8), (5, 6), (9, 6), (5, 10), (9, 10)):
    mist.putpixel((x, y), ICE[3] + (255,))
mist.save(A / "sprites/items/james_power_58.png")

# Queda Espectral: a Katana de Gelo de ponta para baixo, cravada no gelo
kat = load("sprites/items/james_ice_katana.png")
fall = icon()
paste(fall, ImageOps.flip(kat), (0, -1))
for x, y, k in ((9, 14, 2), (10, 13, 3), (11, 15, 2), (12, 15, 1), (13, 14, 2), (15, 13, 2), (15, 14, 1), (15, 15, 2), (14, 15, 3), (10, 14, 1), (10, 15, 1), (9, 15, 1), (13, 15, 1)):
    fall.putpixel((x, y), ICE[k] + (255,))
fall.save(A / "sprites/items/james_power_59.png")

# Corrente do Pacto: o fantasma do Invocar Aliado segurando a corrente das Correntes Etéreas
ghost = load("sprites/items/james_power_9.png")
ghost = ghost.crop(ghost.getbbox())
chain = icon()
# elos de 4 pontos na diagonal, com o contorno escuro da corrente
for i in (8, 11, 14):
    ring = [(i, i - 2), (i + 1, i - 1), (i + 1, i), (i - 1, i - 2), (i - 2, i - 1), (i - 2, i), (i - 1, i + 1), (i, i + 1)]
    for x, y in ring:
        for ox, oy in ((-1, 0), (1, 0), (0, -1), (0, 1)):
            if 0 <= x + ox < 16 and 0 <= y + oy < 16 and not chain.getpixel((x + ox, y + oy))[3]:
                chain.putpixel((x + ox, y + oy), SOUL[0] + (255,))
    for k, (x, y) in enumerate(ring):
        if x < 16 and y < 16: chain.putpixel((x, y), SOUL[2 if k in (0, 3, 4, 5) else 1] + (255,))
paste(chain, ghost, (0, 0))
chain.save(A / "sprites/items/james_power_60.png")

# Ataque Conjunto: duas espadas do jogo cruzadas, na cor das almas
sword = ramp(load("sprites/items/sword.png"), SOUL)
sword = sword.crop(sword.getbbox())
both = icon()
paste(both, ImageOps.mirror(sword), (0, 1))
paste(both, sword, (16 - sword.width, 1))
both.save(A / "sprites/items/james_power_61.png")

# A katana gigante, em pé: contorno, fio claro e cabo com as cores da Katana de Gelo
P = {".": (0, 0, 0, 0), "k": (0x22, 0x3A, 0x66, 255), "b": (0x63, 0xB6, 0xEA, 255), "l": (0xA8, 0xE4, 0xFF, 255),
     "w": (0xFF, 0xFF, 0xFF, 255), "h": (0x35, 0x52, 0xA0, 255), "g": (0x5E, 0x86, 0xD8, 255), "s": (0x24, 0x36, 0x70, 255)}
rows = ["...kkk...", "..khgsk..", "..kgsgk..", "..ksghk..", "..khgsk..", "..kgsgk..", "..ksghk..", "..khgsk..", ".kkkkkkk.", "kbllwllbk", ".kkkkkkk."]
rows += ["..kblwk.."] * 7 + ["..kbllwk."] * 8 + ["..kbllwk."] * 6 + ["...kblwk."] * 7 + ["...kblwk.", "...kblk..", "....klk..", "....klk..", ".....k..."]
blade = Image.new("RGBA", (9, len(rows)))
for y, r in enumerate(rows):
    assert len(r) == 9, (y, r)
    for x, c in enumerate(r):
        blade.putpixel((x, y), P[c])
blade.save(A / "effects/james_spectral_blade.png")
