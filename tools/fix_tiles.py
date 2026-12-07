#!/usr/bin/env python3
"""Rodar na raiz do repositorio, depois de qualquer make_region*.py / make_floors.py.
1) converte os cenarios de worlds/ para a ordem de blocos que este jogo le (paredes, portas, abismo);
2) padroniza as portas de madeira e redesenha as gramas (5 regioes base, terrain_features e todos os cenarios).
Pode rodar de novo: so converte o que ainda esta na ordem antiga (as gramas sao redesenhadas)."""
import colorsys, glob, os, random
from PIL import Image

ENV = 'core/src/main/assets/environment/'
SRC = 'tools/world_tiles_src/'
S = 16
ref = Image.open(ENV + 'REFERENCE_tiles_sewers.png').convert('RGBA')

def box(i): return ((i % 16) * S, (i // 16) * S, (i % 16) * S + S, (i // 16) * S + S)
def tile(im, i): return im.crop(box(i))
def put(im, i, t): im.paste(t, box(i))
def used(t): return sum(t.getchannel('A').histogram()[1:])
def lum(p): return 0.299 * p[0] + 0.587 * p[1] + 0.114 * p[2]
def mean(t):
    px = [p for p in t.convert('RGBA').getdata() if p[3] > 128]
    return tuple(sum(p[k] for p in px) / max(1, len(px)) for k in range(3))

def span(dst, src, n=1): return {dst + k: src + k for k in range(n)}

# destino (jogo) <- origem (Shattered atual)
NEW = {}
for m in (span(0, 0, 21), span(32, 32, 16), span(48, 24, 5), span(64, 48, 3), span(68, 52, 3),
          span(80, 56, 4), span(84, 61), span(97, 72, 2), span(99, 64, 4), span(104, 69, 2),
          span(112, 80, 32), span(144, 112, 5), span(161, 72, 2), span(163, 120, 4), span(169, 125, 2),
          span(176, 144, 16), span(192, 176, 16), span(208, 192, 4), span(212, 212, 4), span(216, 208, 4),
          span(220, 216, 8), span(228, 200, 4), span(233, 224, 6), span(240, 240), span(241, 232, 4),
          span(246, 237, 2), span(249, 230)):
    NEW.update(m)
FROM_REF_NEW = [85, 96, 160]
# destino <- origem (ordem antiga sem porta de cristal: fortress, flesh_lair, thecore)
OLD = {i: i for i in range(256) if i not in (83, 84, 85, 147, 148) and not 224 <= i <= 238}
for m in (span(84, 83, 2), span(148, 147), span(228, 224, 4), span(233, 229, 2), span(236, 231, 2)):
    OLD.update(m)
FROM_REF_OLD = [83, 147, 224, 225, 226, 227, 235, 238]
OLD_SHEETS = ('tiles_fortress.png', 'tiles_flesh_lair.png', 'tiles_thecore.png')

def remap(im, table, from_ref):
    out = Image.new('RGBA', im.size)
    for d, s in table.items(): put(out, d, tile(im, s))
    for i in from_ref: put(out, i, tile(ref, i))
    return out

def arrow(t, col, up):
    t = t.copy(); px = t.load(); c = col + (255,)
    for i in range(S):
        for q in (0, S - 1): px[i, q] = c; px[q, i] = c
    for k, w in enumerate((1, 3, 5, 7)):
        y = 3 + (k if not up else 3 - k)
        for x in range(S):
            if abs(x - 7.5) <= w / 2: px[x, y] = c
    return t

def convert(path):
    name = os.path.basename(path)
    cur = Image.open(path).convert('RGBA')
    original = os.path.exists(SRC + name)
    # ja convertido: o jogo nao usa o bloco 24 e usa o 144
    if used(tile(cur, 24)) == 0 and used(tile(cur, 144)) and used(tile(cur, 228)) and used(tile(cur, 224)):
        return cur, False
    if name in OLD_SHEETS:
        return remap(cur, OLD, FROM_REF_OLD), True
    im = Image.open(SRC + name).convert('RGBA') if original else cur
    # make_floors/make_region escureciam os blocos 48-52 achando que eram abismo (sao as paredes lisas)
    if mean(tile(im, 49)) and lum(mean(tile(im, 49))) < 0.55 * lum(mean(tile(im, 53))):
        for i in range(48, 53):
            r, g, b, a = tile(im, i).split()
            r, g, b = [c.point(lambda v: min(255, v * 100 // 35)) for c in (r, g, b)]
            put(im, i, Image.merge('RGBA', (r, g, b, a)))
    out = remap(im, NEW, FROM_REF_NEW)
    if original:
        put(out, 16, arrow(tile(out, 16), (110, 190, 255), False))
        put(out, 17, arrow(tile(out, 17), (255, 200, 60), True))
    return out, True

# ---------- portas ----------
DOOR_IDX = list(range(80, 84)) + list(range(144, 148)) + list(range(212, 228)) + list(range(233, 239))

def draw_doors(im):
    """mesma porta de madeira em todo cenario; so a pedra em volta pega o tom da parede dele"""
    wall = sorted((p for p in tile(im, 112).getdata() if p[3]), key=lum)
    ramp = [wall[min(len(wall) - 1, int(len(wall) * q))][:3] for q in (0, .25, .5, .75, .999)]
    for i in DOOR_IDX:
        t = tile(ref, i); px = t.load()
        for y in range(S):
            for x in range(S):
                p = px[x, y]
                if not p[3]: continue
                h, s, v = colorsys.rgb_to_hsv(*(c / 255 for c in p[:3]))
                if .02 < h < .14 and s > .3:      # madeira
                    c = tuple(min(255, int(k * 1.12 + 8)) for k in p[:3])
                elif s < .25 and ((i in (82, 146) and 3 <= x <= 12 and 2 <= y <= 13)
                                  or (220 <= i <= 223 and y <= 5) or i == 237):   # cadeado dourado
                    c = tuple(min(255, int(lum(p) * k + b)) for k, b in ((1.25, 40), (1.0, 25), (.25, 0)))
                elif s < .25:                     # pedra
                    f = min(3.999, max(0, lum(p) / 255 * 4.6)); a = int(f); f -= a
                    c = tuple(int(ramp[a][k] * (1 - f) + ramp[a + 1][k] * f) for k in range(3))
                else:
                    c = p[:3]
                px[x, y] = c + (p[3],)
        put(im, i, t)

# ---------- gramas ----------
def shades(rgb):
    h, s, v = colorsys.rgb_to_hsv(*(c / 255 for c in rgb))
    f = lambda s2, v2, dh=0: tuple(int(c * 255) for c in colorsys.hsv_to_rgb((h + dh) % 1, min(1, s2), min(1, v2))) + (255,)
    return f(s * 1.1, v * .45), f(s, v * .75), f(s, v), f(s * .75, v * 1.28, -.02)   # sombra, escuro, medio, ponta

def blade(px, x, base, height, lean, col, tip):
    """folha curva: nasce grossa embaixo e afina, entortando para um lado perto da ponta"""
    for k in range(height):
        f = k / max(1, height - 1)
        bx = x + (lean if f > .65 else 0) + (lean if f > .9 else 0)
        y = base - k
        if 0 <= bx < S and 0 <= y < S: px[bx, y] = tip if k >= height - 2 else col

def clump(px, x, base, h, pal, wide=True):
    shadow, dark, mid, tip = pal
    for dx in range(-2, 3):
        if 0 <= x + dx < S: px[x + dx, base] = shadow
    if wide:
        blade(px, x - 1, base, max(2, h - 2), -1, dark, mid)
        blade(px, x + 1, base, max(2, h - 3), 1, dark, mid)
    blade(px, x, base, h, 1 if (x + base) % 2 else -1, mid, tip)

def clear(): return Image.new('RGBA', (S, S))

def tuft(px, x, y, h, pal):
    """tufo em pe: folha do meio alta e duas abertas em V"""
    shadow, dark, mid, tip = pal
    pts = [(x, y - k, tip if k == h - 1 else mid) for k in range(h)]
    pts += [(x - 1, y, dark), (x - 1, y - 1, mid), (x - 2, y - 2, tip), (x + 1, y, dark), (x + 1, y - 1, mid), (x + 2, y - 2, tip),
            (x, y + 1, shadow), (x - 1, y + 1, shadow), (x + 1, y + 1, shadow)]
    for xx, yy, c in pts:
        if 0 <= xx < S and 0 <= yy < S: px[xx, yy] = c

def short_grass(pal, alt):
    t = clear(); px = t.load()
    spots = [(3, 5, 5), (11, 4, 4), (7, 10, 5), (12, 14, 5), (2, 14, 4)] if not alt else \
            [(5, 4, 4), (12, 7, 5), (3, 11, 5), (9, 14, 5), (13, 14, 3)]
    for x, y, h in spots: tuft(px, x, y, h, pal)
    return t

def tall_grass(pal, alt):
    t = clear(); px = t.load()
    back = (pal[0], pal[0], pal[1], pal[2])
    for x, h in ((1, 10), (6, 12), (11, 11), (15, 9)): clump(px, x if not alt else 15 - x, 8 + h // 4, h, back)
    for x, h in ((3, 11), (8, 14), (13, 12)): clump(px, x if not alt else 15 - x, 15, h, pal)
    for x, h in ((0, 6), (6, 7), (11, 6), (15, 5)): clump(px, x if not alt else 15 - x, 15, h, pal)
    return t

def overhang(pal, alt):
    t = clear(); px = t.load()
    for x, h in ((2, 6), (5, 4), (8, 8), (11, 5), (13, 7)):
        x = x if not alt else 15 - x
        blade(px, x, 15, h, 1 if x % 2 else -1, pal[2], pal[3])
        if x + 1 < S: blade(px, x + 1, 15, max(2, h - 3), 1, pal[1], pal[2])
    return t

def cut_grass(pal, alt):
    """grama pisada/aparada: tocos baixinhos"""
    t = clear(); px = t.load()
    shadow, dark, mid, tip = pal
    for n, (x, y) in enumerate([(2, 4), (7, 3), (12, 5), (4, 8), (10, 9), (14, 11), (2, 13), (7, 14), (12, 14)]):
        if alt: x = 15 - x
        for dx, h in ((-1, 2), (0, 3 + n % 2), (1, 2)):
            for k in range(h):
                if 0 <= x + dx < S: px[x + dx, y - k] = tip if k == h - 1 else mid if dx == 0 else dark
        for dx in (-1, 0, 1):
            if 0 <= x + dx < S and y + 1 < S: px[x + dx, y + 1] = shadow
    return t

def on(floor, over):
    t = floor.convert('RGBA'); t.alpha_composite(over); return t

def trample(rgb):
    h, s, v = colorsys.rgb_to_hsv(*(c / 255 for c in rgb))
    h = h + (0.13 - h) * 0.4 if 0.13 < h < 0.5 else h      # puxa o verde para palha
    return tuple(int(c * 255) for c in colorsys.hsv_to_rgb(h, s * .7, v * .92))

def art(color):
    p, c = shades(color), shades(trample(color))
    out = {}
    for alt, suf in ((False, ''), (True, '_alt')):
        out['grass' + suf] = short_grass(p, alt)
        out['high' + suf] = tall_grass(p, alt)
        out['over' + suf] = overhang(p, alt)
        out['cut' + suf] = cut_grass(c, alt)
        out['cutover' + suf] = overhang(c, alt).transform((S, S), Image.AFFINE, (1, 0, 0, 0, 1, -4))
    return out

# cor da grama de cada regiao base
REGION = {'sewers': (86, 170, 62), 'prison': (150, 168, 60), 'caves': (70, 160, 100),
          'city': (96, 176, 74), 'halls': (196, 92, 40)}

def draw_regions():
    for reg, col in REGION.items():
        a = art(col); d = ENV + reg + '/'
        floor = Image.open(d + 'floor.png')
        for suf in ('', '_alt'):
            for fname, key, bg in (('grass', 'grass', True), ('flat_high_grass', 'high', True),
                                   ('raised_high_grass', 'high', True), ('high_grass_overhang', 'over', False),
                                   ('flat_furrowed', 'cut', True), ('raised_furrowed', 'cut', True),
                                   ('furrowed_overhang', 'cutover', False)):
                f = fname + suf
                if fname.endswith('furrowed'):
                    f = fname + ('_alt' if suf else '_grass')
                if os.path.exists(d + f + '.png'):
                    (on(floor, a[key + suf]) if bg else a[key + suf]).save(d + f + '.png')
        for tf in glob.glob(ENV + 'terrain_features/%s_*grass*.png' % reg):
            n = os.path.basename(tf)
            key = 'high' if 'high' in n else 'cut' if 'furrowed' in n else 'grass'
            a[key + ('_alt' if n.endswith('_sp.png') else '')].save(tf)

# tipo de grama pelo nome do cenario: (matiz, saturacao); o resto e verde
KINDS = [(('ice', 'snow', 'frost', 'frozen', 'cold', 'glacier'), (.45, .35)),
         (('inferno', 'lava', 'forge', 'blood', 'crimson', 'flesh', 'dragon', 'dead'), (.06, .75)),
         (('sand', 'beach', 'desert', 'golden', 'amber', 'honey', 'treasure'), (.17, .70)),
         (('violet', 'void', 'eldritch', 'abyss', 'astral'), (.76, .45))]

def world_color(im, name):
    """cor da grama conforme o tema, sempre contrastando com o chao do cenario"""
    h, s = next((c for words, c in KINDS if any(w in name for w in words)), (.28, .62))
    fl = lum(mean(tile(im, 0))) / 255
    v = fl - .28 if fl > .6 else max(.58, fl + .3)
    return tuple(int(c * 255) for c in colorsys.hsv_to_rgb(h, s, min(.82, v)))

def draw_world(im, name):
    a = art(world_color(im, name)); floor = tile(im, 0)
    for i, key in ((2, 'grass'), (8, 'grass_alt'), (101, 'high'), (104, 'high_alt'), (102, 'cut'), (105, 'cut_alt'),
                   (165, 'high'), (169, 'high_alt'), (166, 'cut'), (170, 'cut_alt')):
        put(im, i, on(floor, a[key]))
    for i, key in ((243, 'over'), (246, 'over_alt'), (244, 'cutover'), (247, 'cutover_alt')):
        put(im, i, a[key])

if __name__ == '__main__':
    n = 0
    for f in sorted(glob.glob(ENV + 'worlds/tiles_*.png')):
        im, changed = convert(f); n += changed
        draw_doors(im); draw_world(im, os.path.basename(f)[6:-4]); im.save(f)
    draw_regions()
    print('cenarios convertidos:', n)
