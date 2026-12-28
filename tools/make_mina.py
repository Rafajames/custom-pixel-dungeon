#!/usr/bin/env python3
"""Arte das minas do Ferreiro (cristais, gnolls e fungos; o resto da dos fungos sai de make_fungos.py): traz as folhas do Shattered (4.0) para o jogo.

A folha de peças do Shattered novo tem outra ordem; aqui cada peça vai para o lugar que ela tem no
nosso DungeonTileSheet. As gramas ficam as nossas (pisada, seca), que o original não tem.

Uso: python3 tools/make_mina.py PASTA_DO_SHATTERED
"""
import os
import re
import shutil
import sys

from PIL import Image

ROOT = os.path.join(os.path.dirname(os.path.abspath(__file__)), "..", "core", "src", "main")
ASSETS = os.path.join(ROOT, "assets")
SPD = os.path.join(sys.argv[1], "core", "src", "main", "assets")

# (primeira peça na folha nova, quantas, primeira peça na nossa)
MOVES = [
    (0, 13, 0), (16, 7, 16),                # chão, escadas, poço, pedestal, escada da mina
    (24, 5, 48), (32, 16, 32),              # buraco, água
    (48, 7, 64), (56, 6, 80),               # parede e portas vistas de cima
    (64, 2, 99), (72, 2, 97), (76, 3, 108),  # caldeirão, barricada, estátuas, cristais (de cima)
    (80, 32, 112), (112, 5, 144),           # paredes e portas de frente
    (120, 2, 163), (128, 2, 161), (132, 6, 149),  # caldeirão, barricada, estátuas, cristais (de frente)
    (144, 16, 176), (176, 16, 192),         # miolo das paredes e das estantes
    (160, 11, 53), (171, 5, 71),            # miolo das paredes com ouro (lugares livres)
    (192, 4, 208), (196, 4, 86), (200, 4, 228),   # beirada da parede, da parede com ouro, da estante
    (208, 4, 216), (212, 4, 212), (216, 4, 220), (220, 4, 224),  # portas de lado
    (224, 6, 233), (230, 1, 249),
    (232, 2, 241), (240, 1, 240), (244, 3, 250),  # pontas: caldeirão, barricada, estátua, cristais ou pedras
]

# na mina dos fungos o mato alto são os cogumelos das cavernas do Shattered (na nossa folha é capim)
MUSHROOMS = [(66, 2, 101), (69, 2, 104), (122, 2, 165), (125, 2, 169), (234, 2, 243), (237, 2, 246)]


def box(n):
    return n % 16 * 16, n // 16 * 16, n % 16 * 16 + 16, n // 16 * 16 + 16


def tiles(source, target, extra=()):
    out = Image.new("RGBA", (256, 256), (0, 0, 0, 0))
    kt = open(os.path.join(ROOT, "java/com/qsr/customspd/assets/tiles/CavesTile.kt"), encoding="utf-8").read()
    for path, pos in re.findall(r'\("([^"]+)",\s*(\d+)\)', kt):
        out.paste(Image.open(os.path.join(ASSETS, path)).convert("RGBA").crop((0, 0, 16, 16)), box(int(pos)))
    new = Image.open(os.path.join(SPD, source)).convert("RGBA")
    for first, count, to in MOVES + list(extra):
        for i in range(count):
            piece = new.crop(box(first + i))
            if piece.getbbox():
                out.paste(piece, box(to + i))
    out.save(os.path.join(ASSETS, target), optimize=True)


tiles("environment/tiles_caves_crystal.png", "environment/worlds/tiles_crystal_mine.png")
tiles("environment/tiles_caves_gnoll.png", "environment/worlds/tiles_gnoll_mine.png")
tiles("environment/tiles_caves.png", "environment/worlds/tiles_fungi_mine.png", MUSHROOMS)
# a pedra que o Geomante atira: item 10 da segunda fileira da folha de itens
items = Image.open(os.path.join(SPD, "sprites/items.png")).convert("RGBA")
boulder = 16 + 2 + 10
items.crop((boulder % 16 * 16, boulder // 16 * 16, boulder % 16 * 16 + 16, boulder // 16 * 16 + 15)).save(
    os.path.join(ASSETS, "sprites/items/geo_boulder.png"), optimize=True)
for src, dst in [
    ("environment/custom_tiles/caves_quest.png", "environment/custom_tiles/caves_quest.png"),
    ("sprites/crystal_wisp.png", "sprites/chars/crystal_wisp.png"),
    ("sprites/crystal_guardian.png", "sprites/chars/crystal_guardian.png"),
    ("sprites/crystal_spire.png", "sprites/chars/crystal_spire.png"),
    ("sprites/gnoll_geomancer.png", "sprites/chars/gnoll_geomancer.png"),
    ("sprites/gnoll_guard.png", "sprites/chars/gnoll_guard.png"),
    ("sprites/gnoll_sapper.png", "sprites/chars/gnoll_sapper.png"),
    ("sprites/fungal_spinner.png", "sprites/chars/fungal_spinner.png"),
    ("music/caves_tense.ogg", "music/caves_tense.ogg"),
    ("sounds/mine.mp3", "sounds/mine.mp3"),
]:
    shutil.copyfile(os.path.join(SPD, src), os.path.join(ASSETS, dst))
