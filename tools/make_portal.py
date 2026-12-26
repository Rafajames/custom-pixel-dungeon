#!/usr/bin/env python3
"""Portal Arcano (sprites/chars/james_portal.png): arco de pedra com redemoinho roxo de miolo rosa.

Desenho próprio, com a ideia do vídeo que o James mandou em 26/12. Pedra em quatro tons com luz de cima, como as
paredes do Shattered. 12 quadros de 32x34 que se repetem sem emenda; a pedra é igual em todos.
Uso: python3 tools/make_portal.py
"""
import math
import os
import random

from PIL import Image

OUT = os.path.join(os.path.dirname(__file__), '..', 'core/src/main/assets/sprites/chars/james_portal.png')
W, H, N = 32, 34, 12
CX, CY = 15.5, 17.0            # centro do arco
RX, RY = 11.2, 11.2            # abertura
FOOT = 31                      # última linha da pedra

TOP, LIGHT, MID, DARK, SEAM = (0xCB, 0xD2, 0xD3), (0xA9, 0xAA, 0xB1), (0x8B, 0x86, 0x92), (0x69, 0x62, 0x74), (0x46, 0x3F, 0x55)
DEEP, NIGHT, VIOLET, LILAC, PINK, ROSE = (0x1C, 0x0B, 0x3B), (0x2E, 0x14, 0x5E), (0x5B, 0x35, 0xB5), (0x94, 0x6B, 0xF2), (0xE0, 0x72, 0xD8), (0xFF, 0x8F, 0xB4)


def inside(x, y):
    return ((x - CX) / RX) ** 2 + ((y - CY) / RY) ** 2 <= 1 and y < FOOT - 3


def solid(x, y):
    if y > FOOT or inside(x, y):
        return False
    if y <= CY:
        return math.hypot(x - CX, y - CY) <= 16.1
    if y >= FOOT - 3:          # pés: a abertura encosta no chão entre eles
        return 7.5 < abs(x - CX) < 14.6
    return abs(x - CX) <= 15.6


def block(x, y):
    """número da pedra: a chave em cima, três de cada lado, e as fileiras retas embaixo"""
    side = -1 if x < CX else 1
    if y > CY:
        return side * (10 + (0 if y < 23 else 1 if y < FOOT - 3 else 2))
    a = abs(math.degrees(math.atan2(x - CX, CY - y)))
    return 0 if a < 16 else side * (1 + int((a - 16) // 25))


def arch():
    im = Image.new('RGBA', (W, H))
    rnd = random.Random(7)
    for y in range(H):
        for x in range(W):
            if not solid(x, y):
                continue
            b = block(x, y)
            r = math.hypot(x - CX, y - CY)
            c = MID
            if y <= CY:
                c = LIGHT if r > 13.4 else MID
                if r > 13.4 and y < 13 and x < 25:
                    c = TOP
            elif not solid(x, y - 1) or block(x, y - 1) != b:
                c = LIGHT
            if x > CX and c == MID and abs(x - CX) > 13.5:
                c = DARK       # lado da sombra
            # junta entre as pedras: na de baixo ou na da direita
            if (solid(x + 1, y) and block(x + 1, y) != b) or (y > CY - 1 and solid(x, y + 1) and block(x, y + 1) != b):
                c = SEAM if y <= CY else DARK
            elif c == MID and rnd.random() < .16:
                c = rnd.choice([DARK, LIGHT])
            elif c == LIGHT and y > CY and rnd.random() < .1:
                c = MID
            # beirada de dentro na sombra; contorno da base
            if any(inside(x + dx, y + dy) for dx, dy in ((1, 0), (-1, 0), (0, 1))) and c != SEAM:
                c = DARK
            if y == FOOT:
                c = SEAM
            im.putpixel((x, y), c + (255,))
    # sombra no chão, na frente do arco
    for x in range(W):
        for y in (FOOT + 1, FOOT + 2):
            if abs(x - CX) < (14 if y == FOOT + 1 else 11) and (y == FOOT + 1 or (x * 7) % 3):
                im.putpixel((x, y), (20, 14, 34, 90 if y == FOOT + 1 else 55))
    return im


def noise(seed):
    rnd = random.Random(seed)
    g = [[rnd.random() for _ in range(6)] for _ in range(12)]

    def at(u, v):              # u dá a volta (12 casas), v é a distância
        u %= 12
        v = max(0, min(4.99, v))
        i, j = int(u), int(v)
        fu, fv = u - i, v - j
        fu, fv = fu * fu * (3 - 2 * fu), fv * fv * (3 - 2 * fv)
        a = g[i][j] * (1 - fu) + g[(i + 1) % 12][j] * fu
        b = g[i][j + 1] * (1 - fu) + g[(i + 1) % 12][j + 1] * fu
        return a * (1 - fv) + b * fv
    return at


def swirl(im, f):
    """redemoinho em volta de um miolo um pouco acima do centro; três braços, e um terço de volta fecha o ciclo"""
    ex, ey = CX + .3, CY - 4
    n = noise(3)
    for y in range(H):
        for x in range(W):
            if not inside(x, y):
                continue
            dx, dy = x - ex, (y - ey) * .92
            r = math.hypot(dx, dy)
            a = math.atan2(dy, dx) / (2 * math.pi) - f / N / 3 + r * .035
            arms = .5 + .5 * math.cos(2 * math.pi * 3 * a)
            grain = n(((a * 3) % 1) * 12, r / 3.4)
            v = arms * .5 + grain * .75 - r * .037
            c = DEEP
            if v > .33: c = NIGHT
            if v > .47: c = VIOLET
            if v > .60: c = LILAC
            pulse = .35 * math.sin(2 * math.pi * f / N)
            if r < 3.9 + pulse and v > .42: c = PINK
            if r < 2.4 + pulse: c = ROSE if v > .5 else PINK
            # borda escura: o redemoinho fica para dentro do arco
            if not all(inside(x + i, y + j) for i, j in ((1, 0), (-1, 0), (0, -1))):
                c = DEEP
            im.putpixel((x, y), c + (255,))
    for x in range(W):         # chão visto pela abertura
        for y in range(FOOT - 3, FOOT + 1):
            if im.getpixel((x, y))[3] == 0 and abs(x - CX) < 9:
                k = [150, 120, 90, 90][y - FOOT + 3]
                im.putpixel((x, y), (0x2E, 0x14, 0x5E, k))


def main():
    base = arch()
    sheet = Image.new('RGBA', (W * N, H))
    for f in range(N):
        im = base.copy()
        swirl(im, f)
        sheet.paste(im, (f * W, 0))
    sheet.save(OUT)


if __name__ == '__main__':
    main()
