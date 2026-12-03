#!/usr/bin/env python3
"""Melhora a leitura dos 20 cenarios novos (rodar na raiz do repositorio).
A) portas de madeira (fechada/aberta/trancada/cristal) no tom de cada cenario
B) escadas: entrada com borda azul + seta para cima, saida com borda dourada + seta para baixo
C) (desativado) ajuste de contraste do chao
Origem: tools/world_tiles_src/ (originais). Destino: core/.../environment/worlds/"""
import glob, os, colorsys
from PIL import Image

ENV = 'core/src/main/assets/environment/'
SRC = 'tools/world_tiles_src/'
OUT = ENV + 'worlds/'
S = 16
sew = Image.open(ENV + 'REFERENCE_tiles_sewers.png').convert('RGBA')

def tile(im, i): return im.crop(((i % 16) * S, (i // 16) * S, (i % 16) * S + S, (i // 16) * S + S))
def put(im, i, t): im.paste(t, ((i % 16) * S, (i // 16) * S))
def lum(p): return 0.299 * p[0] + 0.587 * p[1] + 0.114 * p[2]

DOOR_IDX = list(range(80, 84)) + list(range(144, 149)) + list(range(212, 228)) + list(range(233, 239))

def ramp(wall):
    px = sorted([p for p in wall.getdata() if p[3] > 0], key=lum)
    n = len(px)
    return [px[min(n - 1, int(n * q))][:3] for q in (0, .25, .5, .75, .999)], sum(lum(p) for p in px) / n

def mapstone(l, r):
    t = min(3.999, max(0, l / 255 * 4 * 1.15)); a = int(t); f = t - a
    return tuple(int(r[a][k] * (1 - f) + r[a + 1][k] * f) for k in range(3))

def recolor(t, r):
    t = t.copy(); px = t.load()
    for y in range(S):
        for x in range(S):
            p = px[x, y]
            if p[3] == 0: continue
            h, s, v = colorsys.rgb_to_hsv(*(c / 255 for c in p[:3]))
            wood = 0.02 < h < 0.14 and s > 0.3
            if wood:   # madeira: mantem e deixa um pouco mais viva
                c = tuple(min(255, int(k * 1.12 + 8)) for k in p[:3])
            elif s < 0.25:  # pedra/moldura: usa a paleta da parede do cenario
                c = mapstone(lum(p), r)
            else:      # cristal etc.
                c = p[:3]
            px[x, y] = c + (p[3],)
    return t

def border_arrow(t, col, up):
    t = t.copy(); px = t.load(); dark = (20, 16, 10, 255); c = col + (255,)
    for i in range(S):
        for q in (0, S - 1):
            px[i, q] = c; px[q, i] = c
    rows = [(7, 1), (6, 3), (5, 5), (4, 7)] if up else [(4, 1), (5, 3), (6, 5), (7, 7)]
    base = 3
    for k, (xs, w) in enumerate([(0, 1), (1, 3), (2, 5), (3, 7)]):
        yy = base + (k if not up else 3 - k)
        for x in range(8 - (w // 2) - 1, 8 + (w // 2) + 1 - 1 + 1):
            if abs(x - 7.5) <= w / 2:
                px[x, yy] = c
    return t

def fix_floor(im, wl):
    fl = [tile(im, i) for i in (0, 1)]
    fm = sum(sum(lum(p) for p in f.getdata() if p[3] > 0) / max(1, sum(1 for p in f.getdata() if p[3] > 0)) for f in fl) / 2
    if abs(fm - wl) >= 28: return fm, fm
    target = wl + 38 if wl < 190 else wl - 38
    k = max(0.6, min(1.9, target / max(1, fm)))
    for i in (0, 1, 4, 5, 6, 7, 10, 11, 12, 13):
        t = tile(im, i); px = t.load()
        for y in range(S):
            for x in range(S):
                p = px[x, y]
                if p[3]: px[x, y] = tuple(min(255, int(c * k)) for c in p[:3]) + (p[3],)
        put(im, i, t)
    return fm, fm * k

for f in sorted(glob.glob(SRC + 'tiles_*.png')):
    im = Image.open(f).convert('RGBA')
    r, wl = ramp(tile(im, 112))
    for i in DOOR_IDX:
        put(im, i, recolor(tile(sew, i), r))
    put(im, 16, border_arrow(tile(im, 16), (110, 190, 255), False))
    put(im, 17, border_arrow(tile(im, 17), (255, 200, 60), True))
    a = b = 0  # contraste do chao desativado (pedido do James)
    im.save(OUT + os.path.basename(f))
    print(os.path.basename(f)[6:-4], 'parede %.0f chao %.0f -> %.0f' % (wl, a, b))
