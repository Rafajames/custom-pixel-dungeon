"""Ícones das subclasses do Invocador e dos dois poderes delas, recortados dos próprios sprites do jogo.

Uso: python3 tools/make_summoner_subclass_icons.py
"""
from pathlib import Path
from PIL import Image, ImageOps

A = Path(__file__).resolve().parent.parent / "core/src/main/assets"


def load(p):
    return Image.open(A / p).convert("RGBA")


def dark():
    """fundo preto de cantos cortados, igual ao ícone do Bruxo do Shattered"""
    im = Image.new("RGBA", (16, 16), (0, 0, 0, 255))
    for x in (0, 15):
        for y in (0, 15):
            im.putpixel((x, y), (0, 0, 0, 0))
    return im


def gold(im):
    out = im.copy()
    ramp = [(0x7A, 0x3A, 0x10), (0xB8, 0x64, 0x1A), (0xE8, 0xA0, 0x32), (0xFF, 0xDC, 0x82)]
    for x in range(im.width):
        for y in range(im.height):
            r, g, b, a = im.getpixel((x, y))
            if a:
                out.putpixel((x, y), ramp[min(3, g // 64)] + (a,))
    return out


def paste(to, im, at):
    layer = Image.new("RGBA", to.size)
    layer.paste(im, at)
    to.alpha_composite(layer)


knight = load("sprites/chars/james_bone_knight.png").crop((0, 0, 28, 20))
head = knight.crop((10, 4, 21, 15))
hero = load("sprites/chars/james_summoner.png").crop((3, 0, 15, 9))
ghost = load("sprites/items/james_power_9.png")
ghost = ghost.crop(ghost.getbbox())

power = Image.new("RGBA", (16, 16))
paste(power, knight.crop((4, 4, 20, 20)), (0, 0))
power.save(A / "sprites/items/james_power_52.png")

swap = Image.new("RGBA", (16, 16))
paste(swap, ghost, (0, 0))
paste(swap, gold(ImageOps.mirror(ghost)), (16 - ghost.width, 16 - ghost.height))
swap.save(A / "sprites/items/james_power_53.png")

necro = dark()
paste(necro, head, (3, 3))
necro.save(A / "interfaces/hero_icons/james_necromante.png")

double = dark()
paste(double, gold(hero), (4, 0))
paste(double, hero, (0, 7))
double.save(A / "interfaces/hero_icons/james_doppelganger.png")
