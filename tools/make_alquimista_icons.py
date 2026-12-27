#!/usr/bin/env python3
"""Ícone do talento Manifestar Elemento (Alquimista): a poção do jogo com o fogo girando em volta, no fundo preto dos
talentos do Mago. Rodar na raiz do repositório."""
from PIL import Image

OUT = 'core/src/main/assets/interfaces/talent_icons/james_al_manifest.png'
im = Image.new('RGBA', (16, 16), (0, 0, 0, 255))
Y, O, R = (255, 255, 90, 255), (255, 170, 30, 255), (238, 80, 0, 255)


def dots(cor, *pts):
    for p in pts:
        im.putpixel(p, cor)


# parte de trás do anel, a poção, parte da frente
dots(R, (12, 6), (13, 6), (2, 6), (3, 6))
p = Image.open('core/src/main/assets/sprites/items/potion_amber.png').convert('RGBA')
for y in range(p.height):
    for x in range(p.width):
        c = p.getpixel((x, y))
        if c[3] > 200:
            im.putpixel((x + 2, y + 1), c)
dots(R, (0, 8), (1, 7), (15, 8), (14, 7), (2, 12), (13, 12))
dots(O, (0, 9), (1, 8), (15, 9), (14, 8), (1, 11), (14, 11), (3, 12), (12, 12), (4, 13), (11, 13))
dots(Y, (0, 10), (1, 9), (1, 10), (15, 10), (14, 9), (14, 10), (2, 11), (13, 11), (5, 13), (6, 13), (7, 13), (8, 13), (9, 13), (10, 13))
im.save(OUT)
