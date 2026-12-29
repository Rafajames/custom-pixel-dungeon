"""Guardião do Bosque: desenho próprio, peça por peça, no tamanho do jogo. Poses e ritmo seguem o vídeo do James (28/12).
Uso: python3 tools/make_golem_bosque.py <pasta de saída>; copiar james_golem_bosque.png para sprites/chars/. Cores de pedra: as do golem do Shattered (sprites/chars/golem.png), com dois tons mais claros."""
import math, sys, os
from PIL import Image
W, H, S = 60, 52, 0.78
OX, OY = -34.3 + 30, 0          # leva o meio do golem (44) ao meio do quadro
GROUND = 65.0
def T(x, y): return x * S + OX, (y - GROUND) * S + H - 1
def h(c): return (c >> 16, c >> 8 & 255, c & 255, 255)
STONE = [h(c) for c in (0x241d1c, 0x3c3331, 0x594f4c, 0x776a65, 0x988a82, 0xb8aa9f)]
LEAF = [h(c) for c in (0x4d4a08, 0x7d7a10, 0xb0a51a, 0xd9cc35)]
ROOT = [h(c) for c in (0x5e2c10, 0x9c4c1a, 0xcf7430)]
DARK = h(0x120e0e); EYE = h(0x2ff0c8); SPARK = h(0xffe9b0)

class Img:
    def __init__(s): s.p = {}
    def put(s, x, y, c):
        if 0 <= x < W and 0 <= y < H: s.p[x, y] = c

def inside(poly, x, y):
    r = False; j = len(poly) - 1
    for i in range(len(poly)):
        (xi, yi), (xj, yj) = poly[i], poly[j]
        if (yi > y) != (yj > y) and x < (xj - xi) * (y - yi) / (yj - yi) + xi: r = not r
        j = i
    return r

def rock(im, cx, cy, poly, rot=0, tone=0, cracks=(), facets=(), outline=True):
    """pedra: polígono local; a luz vem de cima. facets = (x, y, tom): lascas de cor chapada"""
    a = math.radians(rot); ca, sa = math.cos(a), math.sin(a)
    def loc(p): return cx + p[0] * ca - p[1] * sa, cy + p[0] * sa + p[1] * ca
    pts = [T(*loc(p)) for p in poly]
    fs = [(T(*loc(f)), f[2]) for f in facets]
    px = set()
    for x in range(W):
        for y in range(H):
            if inside(pts, x + .5, y + .5): px.add((x, y))
    if outline:
        for x, y in px:
            for d in ((1, 0), (-1, 0), (0, 1), (0, -1)):
                q = (x + d[0], y + d[1])
                if q not in px and q[1] < H: im.put(*q, STONE[0])
    for x, y in px:
        t = min(fs, key=lambda f: (f[0][0] - x - .5) ** 2 + (f[0][1] - y - .5) ** 2)[1] if fs else 3
        if (x, y - 1) not in px: t += 1
        if (x, y + 1) not in px: t -= 1
        im.put(x, y, STONE[max(1, min(5, t + tone))])
    for c in cracks: line(im, [loc(p) for p in c], [STONE[1]], keep=px)

def line(im, pts, cols, w=1, keep=None):
    q = [T(*p) for p in pts]
    done = []
    for (x0, y0), (x1, y1) in zip(q, q[1:]):
        n = max(1, int(max(abs(x1 - x0), abs(y1 - y0)) + .999))
        for i in range(n + 1):
            p = (int(x0 + (x1 - x0) * i / n), int(y0 + (y1 - y0) * i / n))
            if p not in done: done.append(p)
    for x, y in done:
        if keep is not None and (x, y) not in keep: continue
        im.put(x, y, cols[-1])
        if w > 1: im.put(x + 1, y, cols[-2])
        if w > 2: im.put(x - 1, y, cols[-2])
    if len(cols) > 1 and keep is None:      # sombra por baixo da raiz
        for x, y in done:
            if (x, y + 1) not in done and im.p.get((x, y + 1)) in STONE: im.put(x, y + 1, cols[0])

def leaf(im, x, y, rows):
    """folhagem em linhas prontas: 1 a 4 = tons; '.' vazio"""
    X, Y = T(x, y); X, Y = round(X), round(Y)
    for j, r in enumerate(rows):
        for i, c in enumerate(r):
            if c != '.': im.put(X + i, Y + j, LEAF[int(c) - 1])

CROWN = ["..........3444........",
         ".........34433443.....",
         "...444..3433343433444.",
         "..3443343323332334334.",
         ".334332332222332233332",
         "344332221211222112221.",
         "13221..11.11.111..11..",
         ".11..................."]
SIDE = ["...344..", ".3433443", "33223221", ".11.11.."]
MOSS = ["..344.", "344332", "233221", ".1..1."]
MOSS2 = ["344433", ".23221"]

FIST = [(-8.5, 6), (-9, 0), (-6, -5), (-1, -7), (4, -6), (8, -2), (9, 3), (8.5, 6)]
FISTF = [(-5, -3, 4), (1, -4, 4), (5, -1, 3), (-7, 3, 3), (-3, 3, 4), (2, 3, 3), (6, 4, 2)]
FISTC = [[(-5.2, 2), (-5.2, 7)], [(-1.4, 0), (-.6, 3), (-.6, 7)], [(4.2, 1), (4.2, 7)], [(-3.5, -3), (-2, -1.5)]]
ARM = [(-6, 5), (-7, -1), (-4, -6), (2, -6), (6, -2), (6, 4), (2, 6)]
ARMF = [(-3, -3, 4), (2, -2, 3), (-4, 3, 3), (3, 3, 2)]
UP = [(-5, 4), (-5, -3), (0, -6), (5, -3), (5, 4), (0, 6)]
UPF = [(-2, -2, 3), (2, 1, 2)]

def arm(im, sh, fx, fy, rot, side, out, up=0):
    """ombro -> braço -> antebraço -> punho; up = 1 com o punho acima da cabeça"""
    ex = (sh[0] * .35 + fx * .65) + out * side
    ey = sh[1] * .45 + fy * .55 + (5 * up)
    mx, my = (sh[0] + ex) / 2, (sh[1] + ey) / 2
    ang = math.degrees(math.atan2(fy - ey, fx - ex)) - 90
    rock(im, mx, my, UP, 0, -1, facets=UPF)
    rock(im, ex, ey, ARM, ang * .6, 0, facets=ARMF)
    line(im, [(ex - 6 * side * -1, ey + 3), (ex + 6 * side, ey - 2), (ex + 1 * side, ey - 6), (ex - 5 * side, ey - 3)], ROOT)
    rock(im, fx, fy, FIST, rot, 0, FISTC, FISTF)
    if side > 0:
        line(im, [(fx - 5, fy - 7), (fx + 3, fy - 7), (fx + 7.5, fy - 3), (fx + 9, fy + 4)] if not up else
                 [(fx + 7, fy - 5), (fx + 10, fy), (fx + 8, fy + 6)], ROOT, 2)
    if not up: leaf(im, ex - 3, ey - 7, ["343", ".21"])

def draw(dx=0, dy=0, squash=0, lag=(0, 0), L=(25, 58.5, 0), R=(54, 59, 0), upL=0, upR=0, eyes=1, legs=1,
         glow=0, tree=1, white=0, dust=0, spark=0, tilt=0):
    """dx, dy = corpo; squash = encolhida; lag = atraso da árvore; L, R = punhos (x, y, giro)"""
    im = Img(); by = dy + squash
    B = lambda x, y: (x + dx + tilt * (50 - y) / 30, y + by)
    # árvore atrás do corpo
    tx, ty = lag
    def tr(x, y):
        k = max(0, min(1, (36 - y) / 20)); X, Y = B(x, y); return X + tx * k, Y + ty * k
    behind = upL and upR
    def trunk():
        line(im, [tr(51, 27), tr(57, 31), tr(61, 35)], ROOT)
        line(im, [tr(56, 23), tr(62, 24)], ROOT)
        line(im, [tr(42, 45), tr(44, 37), tr(50, 28), tr(55, 23), tr(53, 18), tr(47, 15)], ROOT, 3)
        line(im, [tr(54, 18), tr(56, 13)], ROOT)
    def crown():
        leaf(im, *tr(36, 5.5), CROWN); leaf(im, *tr(60, 19), SIDE)
    if tree and behind: crown()
    # pernas (pés no chão)
    if legs:
        hip = by * .6
        rock(im, 55 + dx * .3, 53 + hip * .7, [(-5, 4), (-5, -3), (0, -6), (5, -3), (5, 3), (2, 5)], 0, -1, facets=[(-1, -2, 3), (2, 2, 2)])
        rock(im, 55, 62, [(-6, 3), (-4, -3), (3, -3), (6, 3)], 0, -1, facets=[(-3, 0, 3), (2, 0, 2)], cracks=[[(-1, 0), (-1, 3)], [(2.5, 0), (2.5, 3)]])
        rock(im, 37 + dx * .3, 53 + hip * .7, [(-4, 4), (-4, -3), (0, -6), (5, -4), (4, 4)], 0, -1, facets=[(-1, -2, 3), (2, 2, 2)])
        rock(im, 37, 62, [(-5, 3), (-4, -3), (3, -3), (5, 3)], 0, -1, facets=[(-3, 0, 3), (2, 0, 2)], cracks=[[(-1.5, 0), (-1.5, 3)], [(2, 0), (2, 3)]])
    rock(im, *B(47, 47), [(-8, 0), (-8, -4), (8, -4), (8, 0), (4, 5), (-4, 5)], 0, -1, facets=[(-3, -2, 2), (4, 1, 1)])
    # tronco
    rock(im, *B(44, 38), [(-13, 6), (-15, -2), (-9, -9), (2, -12), (12, -8), (17, 0), (14, 8), (0, 10)], 0, -1,
         facets=[(-10, -2, 2), (-2, -8, 3), (8, -5, 3), (12, 3, 2), (0, 5, 1)])
    fl, fr = L, R
    if not upR: arm(im, B(58, 39), fr[0], fr[1], fr[2], 1, 3)
    if not upL: arm(im, B(27, 38), fl[0], fl[1], fl[2], -1, 3)
    # ombros
    rock(im, *B(52, 36), [(-6, 4), (-6, -3), (-1, -7), (5, -5), (8, 0), (6, 5), (0, 6)], 0, 0, facets=[(-3, -2, 4), (3, -2, 3), (-1, 3, 3), (5, 3, 2)])
    rock(im, *B(27, 36), [(-5, 4), (-5, -2), (0, -6), (5, -4), (5, 3), (0, 5)], 0, 0, facets=[(-2, -2, 4), (2, 1, 3)])
    leaf(im, *B(22.5, 27.5), MOSS); leaf(im, *B(49, 29), MOSS2)
    # cabeça: testa de pedra e rosto escuro
    face = [B(*p) for p in ((31, 34), (45, 34), (44, 40), (40, 44), (35, 42.5), (31.5, 38.5))]
    fp = [T(*p) for p in face]
    for x in range(W):
        for y in range(H):
            if inside(fp, x + .5, y + .5): im.put(x, y, DARK)
    rock(im, *B(38, 30.5), [(-7.5, 4), (-7, -2), (-2, -6), (4, -6.5), (8, -2), (7.5, 4)], 0, 0,
         facets=[(-4, -2, 4), (1, -3, 5), (5, -1, 4), (-3, 3, 3), (3, 3, 3)], cracks=[[(-1, 0), (1, 1.5), (3, 1)]])
    line(im, [B(34, 25), B(38, 23), B(43, 22.5), B(48, 25)], ROOT)
    line(im, [B(31.5, 38), B(36, 43), B(41, 45), B(48, 45)], ROOT)
    if tree: trunk()
    if tree and not behind: crown()
    if upR: arm(im, B(58, 39), fr[0], fr[1], fr[2], 1, 9, 1)
    if upL: arm(im, B(27, 38), fl[0], fl[1], fl[2], -1, 5, 1)
    ex, ey = T(*B(35.2, 37.6)); ex, ey = int(ex), int(ey)
    if glow:                                  # luz ciano saindo do rosto
        for (x, y), c in list(im.p.items()):
            d = math.hypot(x - ex - 2, (y - ey) * .9)
            k = glow * max(0, 1 - d / (8 + 9 * glow))
            k = round(k * 5) / 5              # em degraus, como cor chapada
            if k > 0:
                g = (70, 245, 205); im.p[x, y] = tuple(int(c[i] + (g[i] - c[i]) * min(.85, k)) for i in range(3)) + (255,)
    if eyes:
        c = h(0xe8fff8) if glow > .8 else EYE
        for i in ((0, 0), (1, 0), (0, 1), (1, 1), (4, 0), (5, 0), (4, 1), (5, 1)): im.put(ex + i[0], ey + i[1], c)
    elif eyes is None: pass
    if white:
        for q, c in im.p.items(): im.p[q] = tuple(int(c[i] + ((255, 246, 214)[i] - c[i]) * white) for i in range(3)) + (255,)
    if dust:                                  # lascas do golpe no chão
        for s0, x0 in ((-1, 12), (1, 69), (-1, 40), (1, 41)):
            k = dust - 1
            for i in range(3 - k // 2):
                X, Y = T(x0 + s0 * (1 + 2.2 * k + i * 1.6), 64 - (1 + i * 1.6) * (1 + .5 * k))
                im.put(int(X), int(Y), SPARK if k < 2 else h(0xc79a62))
                if k == 0: im.put(int(X), int(Y) - 1, SPARK)
        if dust < 3:
            for x0 in (9, 41, 66):
                X, Y = T(x0, 64.9)
                for i in range(6 - dust * 2): im.put(int(X) + i, H - 1, SPARK)
    if spark:                                 # faíscas de quem levou o golpe
        for a in range(5):
            t = math.radians(175 + a * 24); r = 14 + spark * 2.5
            for j in range(3 - spark):
                X, Y = T(33 + math.cos(t) * (r + j * 1.4), 40 + math.sin(t) * (r + j * 1.4))
                im.put(int(X), int(Y), SPARK if spark == 1 else h(0xc79a62))
    return im

def rubble(k):
    """a queda: 0 a 4"""
    im = draw(dy=1 + k * 3.6, L=(24 - k * .8, 59 + k * .7, -9 * k), R=(55 + k * .8, 59.5 + k * .7, 9 * k), legs=k < 2, eyes=0, lag=(k * 1.4, k * .8), tilt=-k * .5)
    return im

F = []; A = {}
def add(name, *fr): A[name] = list(range(len(F), len(F) + len(fr))); F.extend(fr)
D = draw
# parado: respira, e a árvore atrasa um quadro
add('parado', D(), D(dy=.7, lag=(0, -.7)), D(dy=1.4, lag=(0, -.7)), D(dy=.7, lag=(0, .8)))
# andando: ergue e avança um punho de cada vez, o corpo balança para o lado que apoia
add('andando',
    D(), D(dx=1, dy=-1, R=(52, 55.5, 0)), D(dx=2, dy=-1.3, R=(50.5, 53.5, 0), L=(27, 58.5, 0), lag=(1, 0)), D(dx=1.4, dy=0, R=(51, 57, 0), L=(28, 58.5, 0), lag=(1, 0)),
    D(dy=1, R=(52, 59, 0), L=(28, 58.5, 0)), D(dx=-1, dy=-1, R=(53, 59, 0), L=(27, 55, 0)), D(dx=-1.5, dy=-1.3, R=(54, 59, 0), L=(23.5, 53, 4), lag=(-1, 0)), D(dx=-.7, dy=0, L=(24, 56.5, 0), lag=(-1, 0)))
# levando dano: clarão, encolhe para trás com os olhos apagados, volta
add('dano', D(dx=1, white=.85, spark=1), D(dx=4, dy=3.5, eyes=0, tilt=2, white=.25, spark=1, L=(27, 59, 0)), D(dx=4, dy=4, eyes=0, tilt=2, spark=2, L=(27, 59, 0)), D(dx=2, dy=2, spark=2, L=(26, 59, 0)))
# esmagar: agacha, abre os braços, ergue os dois punhos, segura, desce de uma vez, lascas, volta
add('esmagar', D(dy=2.5), D(dy=0, L=(21, 50, 20), R=(57, 51, -10)), D(dy=-2, L=(19, 38, 60), R=(58, 38, -40)),
    D(dy=-3, L=(20.5, 20, 160), R=(56, 21, 190), upL=1, upR=1), D(dy=-4, L=(22, 17, 165), R=(54, 18, 185), upL=1, upR=1),
    D(dy=-1, L=(19, 38, 60), R=(58, 38, -40), lag=(0, -2)),
    D(dy=6, L=(27, 59.5, 0), R=(51, 59.5, 0), dust=1, lag=(0, 2)), D(dy=6.5, L=(27, 59.5, 0), R=(51, 59.5, 0), dust=2, lag=(0, 3)),
    D(dy=4.5, L=(26.5, 59, 0), R=(52, 59, 0), dust=3), D(dy=2, L=(26, 58.5, 0), R=(53, 59, 0), dust=5))
# raio: agacha, a luz junta no rosto, acende tudo, apaga
add('raio', D(dy=1.5), D(dy=2.2, glow=.35), D(dy=2, glow=.55), D(dy=-1, glow=1, dx=-1), D(dy=-.3, glow=.9, dx=-.6), D(dy=1, glow=.4))
# queda: os olhos apagam e as pedras cedem
add('queda', *[rubble(k) for k in range(6)])

def pil(im, flip=True):
    o = Image.new('RGBA', (W, H))
    for (x, y), c in im.p.items(): o.putpixel((W - 1 - x if flip else x, y), c)
    return o
if __name__ == '__main__':
    out = sys.argv[1]; os.makedirs(out, exist_ok=True)
    cols = 8; rows = -(-len(F) // cols)
    sh = Image.new('RGBA', (W * cols, H * rows))
    for i, f in enumerate(F): sh.paste(pil(f), (i % cols * W, i // cols * H))
    sh.save(out + '/james_golem_bosque.png')
    bg = Image.new('RGBA', sh.size, (62, 92, 48, 255)); bg.alpha_composite(sh)
    bg.resize((sh.width * 4, sh.height * 4), 0).save(out + '/todos_os_quadros.png')
    print(A, sh.size)
