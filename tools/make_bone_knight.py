#!/usr/bin/env python3
"""Cavaleiro de osso (especial da subclasse Necromante): caveira do esqueleto do Shattered sobre a armadura
de placas da estátua do Shattered, com elmo, capa e espada. Gera sprites/chars/james_bone_knight.png (28x20 por quadro)."""
import os
from PIL import Image

A = os.path.join(os.path.dirname(__file__), '..', 'core/src/main/assets/sprites/chars/')
SK, ST = (Image.open(A + n + '.png').convert('RGBA') for n in ('skeleton', 'statue'))
W, H, OX, OY = 28, 20, 8, 5
OUT, STEEL, LIGHT, SHINE = (22, 26, 34), (74, 84, 100), (128, 142, 158), (206, 218, 224)
CAPE, CAPE2 = (38, 92, 92), (24, 58, 64)
EYE = (120, 255, 224)
BLADE, EDGE, GOLD = (214, 226, 230), (120, 196, 190), (176, 140, 60)


def cut(im, k):
    c = im.width // 12
    return im.crop((k % c * 12, k // c * 15, k % c * 12 + 12, k // c * 15 + 15))


def put(im, x, y, c):
    if 0 <= x < W and 0 <= y < H:
        im.putpixel((x, y), c + (255,))


def line(im, x, y, dx, dy, n, c):
    for i in range(n):
        put(im, round(x + dx * i), round(y + dy * i), c)


def sword(im, hx, hy, way):
    """espada saindo da mão: atrás do ombro, erguida ou no golpe"""
    dx, dy = {'back': (-0.55, -1), 'up': (-0.35, -1), 'hit': (1, 0.12)}[way]
    sx, sy = (1, 0) if way != 'hit' else (0, 1)
    n = 9
    line(im, hx + dx * 2 + sx, hy + dy * 2 + sy, dx, dy, n - 1, EDGE)
    line(im, hx + dx * 2, hy + dy * 2, dx, dy, n, BLADE)
    gx, gy = hx + dx, hy + dy
    for t in (-1, 0, 1, 2):
        put(im, round(gx + sx * t), round(gy + sy * t), GOLD)


# (quadro do esqueleto para a caveira, quadro da armadura, altura extra, mão, jeito da espada, balanço da capa)
FRAMES = [(0, 0, 0, (1, 10), 'back', 0), (0, 1, 0, (1, 10), 'back', 1)]
RUN = [(1, 10), (1, 9), (0, 10), (1, 10), (0, 10), (0, 9)]
FRAMES += [(4 + i, 2 + i, 0, RUN[i], 'back', i % 3) for i in range(6)]
FRAMES += [(14, 8, 0, (0, 9), 'back', 1), (15, 9, 0, (0, 5), 'up', 2), (16, 10, 0, (8, 9), 'hit', 2)]


def frame(sk, st, _, hand, way, sway):
    im = Image.new('RGBA', (W, H))
    bones, plate = cut(SK, sk), cut(ST, 65 + st)
    # topo da caveira deste quadro (ela sobe e desce no passo)
    top = min(y for y in range(8) for x in range(12) if bones.getpixel((x, y))[3])
    # capa, atrás de tudo
    for y in range(8, 14):
        for x in range(1 - (y - 8) * (1 + sway) // 5, 5):
            put(im, OX + x, OY + y, CAPE2 if (x + y) % 3 == 0 or y == 13 else CAPE)
    if way != 'hit':
        sword(im, OX + hand[0], OY + hand[1], way)
    # corpo: só a armadura, do pescoço para baixo, mais escura
    neck = top + 7
    for y in range(15):
        for x in range(12):
            p = plate.getpixel((x, y))
            if not p[3] or (y < neck and not (way == 'up' and x < 2)):
                continue
            r, g, b = p[:3]
            if r > g and b > g:  # detalhes roxos da placa viram aço claro
                v = (r + g + b) // 3
                c = SHINE if v > 180 else LIGHT if v > 120 else STEEL
            else:
                c = (int(r * .72), int(g * .74), int(b * .82))
            put(im, OX + x, OY + y, c)
    # caveira
    for y in range(top, top + 7):
        for x in range(2, 12):
            p = bones.getpixel((x, y))
            if p[3]:
                put(im, OX + x, OY + y, EYE if p[:3] == (0, 0, 0) else p[:3])
    xs = [x for x in range(2, 12) if bones.getpixel((x, top + 1))[3]]
    l, r = min(xs), max(xs)
    # elmo aberto: calota, nuca e chifres
    for x in range(l, r + 1):
        put(im, OX + x, OY + top + 1, LIGHT if x > l + 1 else STEEL)
        if l < x < r:
            put(im, OX + x, OY + top, SHINE if l + 2 < x < r - 1 else LIGHT)
    for y in range(top + 1, top + 5):
        put(im, OX + l, OY + y, STEEL)
        put(im, OX + l - 1, OY + y, OUT)
    put(im, OX + l + 1, OY + top + 2, STEEL)
    for hx, s in ((l, -1), (r, 1)):
        put(im, OX + hx, OY + top, (190, 184, 160))
        put(im, OX + hx + s, OY + top - 1, (222, 216, 190))
        put(im, OX + hx + s, OY + top - 2, (240, 236, 214))
    if way == 'hit':
        sword(im, OX + hand[0], OY + hand[1], way)
    # ombreira da frente
    if way != 'up':
        put(im, OX + 2, OY + neck, SHINE)
        put(im, OX + 3, OY + neck, LIGHT)
    return im


def main():
    frames = [frame(*f) for f in FRAMES]
    # morte: a do esqueleto (a caveira rola)
    for k in (10, 11, 12, 13):
        im = Image.new('RGBA', (W, H))
        im.paste(cut(SK, k), (OX, OY))
        frames.append(im)
    sheet = Image.new('RGBA', (512, 32))
    for i, f in enumerate(frames):
        sheet.paste(f, (i * W, 0))
    sheet.save(A + 'james_bone_knight.png')
    return frames


if __name__ == '__main__':
    main()
