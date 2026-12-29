"""Guardião do Bosque: desenho próprio, peça por peça, no tamanho do jogo. Poses e ritmo seguem o vídeo do James (28/12).
2ª versão (James, 28/12): "mais detalhes" e "mais sombrio": pedra lascada escura, raízes cor de vinho, folhas de sangue, olhos em brasa.
Uso: python3 make_golem_bosque.py <pasta de saída>; copiar james_golem_bosque.png para sprites/chars/."""
import math, sys, os, random
from PIL import Image
W, H, S = 78, 66, 1.0
OX, OY = 39 - 44, 0              # leva o meio do golem (44) ao meio do quadro
GROUND = 65.0
def T(x, y): return x * S + OX, (y - GROUND) * S + H - 1
def h(c): return (c >> 16, c >> 8 & 255, c & 255, 255)
STONE = [h(c) for c in (0x0b0b11, 0x16171f, 0x23252f, 0x333643, 0x474b5a, 0x5e6373, 0x7b8190, 0x9ba1ac)]
LEAF = [h(c) for c in (0x1d060c, 0x3a0a14, 0x5e101c, 0x861a24, 0xb03030)]
ROOT = [h(c) for c in (0x170a0c, 0x35181a, 0x5a2b27, 0x82463a)]
MOSSC = [h(c) for c in (0x14180f, 0x262e18, 0x3f4a22, 0x5e6a30)]
DARK = h(0x050507); EYE = h(0xff4a24); SPARK = h(0xd8d2cc); CHIP = h(0x7b8190); GLOW = (255, 60, 30)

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

CACHE = {}
def rock(im, cx, cy, poly, rot=0, tone=0, cracks=(), facets=(), outline=True, moss=0):
    """pedra lascada: muitas lascas pequenas com quina clara em cima e fresta embaixo. A textura anda junto com a peça"""
    X, Y = T(cx, cy); X, Y = round(X), round(Y)
    key = (tuple(poly), round(rot), tone, moss)
    if key not in CACHE: CACHE[key] = carve(poly, round(rot), tone, moss, cracks)
    px = CACHE[key]
    if outline:
        for x, y in px:
            for d in ((1, 0), (-1, 0), (0, 1), (0, -1)):
                if (x + d[0], y + d[1]) not in px and Y + y + d[1] < H: im.put(X + x + d[0], Y + y + d[1], STONE[0])
    for (x, y), c in px.items(): im.put(X + x, Y + y, c)

def carve(poly, rot, tone, moss, cracks):
    rnd = random.Random(repr(poly)); a = math.radians(rot); ca, sa = math.cos(a), math.sin(a)
    xs = [p[0] for p in poly]; ys = [p[1] for p in poly]
    seeds = []
    gx = min(xs)
    while gx <= max(xs) + 2:
        gy = min(ys)
        while gy <= max(ys) + 2:
            seeds.append((gx + rnd.uniform(-2, 2), gy + rnd.uniform(-1.8, 1.8), rnd.uniform(-1.3, 1.3))); gy += 3.9
        gx += 4.3
    pts = [(p[0] * ca - p[1] * sa, p[0] * sa + p[1] * ca) for p in poly]
    x0, x1 = min(p[0] for p in pts), max(p[0] for p in pts); y0, y1 = min(p[1] for p in pts), max(p[1] for p in pts)
    cell = {}
    for x in range(-14, 15):
        for y in range(-14, 15):
            if not inside(pts, x + .5, y + .5): continue
            lx, ly = x * ca + y * sa, -x * sa + y * ca
            cell[x, y] = min(range(len(seeds)), key=lambda i: (seeds[i][0] - lx) ** 2 + (seeds[i][1] - ly) ** 2)
    lit = {}
    for i in set(cell.values()):               # tom da lasca: a luz vem de cima, um pouco da esquerda
        q = [p for p in cell if cell[p] == i]
        mx = sum(p[0] for p in q) / len(q); my = sum(p[1] for p in q) / len(q)
        v = (my - (y0 + y1) / 2) / max(1, (y1 - y0) / 2); u = (mx - (x0 + x1) / 2) / max(1, (x1 - x0) / 2)
        lit[i] = 4.0 - 1.9 * v - .7 * u + seeds[i][2] + tone
    gash = set()
    for c in cracks:
        for (ax, ay), (bx, by) in zip(c, c[1:]):
            for k in range(13):
                x, y = ax + (bx - ax) * k / 12, ay + (by - ay) * k / 12
                gash.add((math.floor(x * ca - y * sa), math.floor(x * sa + y * ca)))
    out = {}
    for (x, y), i in cell.items():
        t = lit[i]; up, dn, lf = cell.get((x, y - 1)), cell.get((x, y + 1)), cell.get((x - 1, y))
        if up != i: t += 1.3
        if dn != i: t -= 1.2
        elif lf is not None and lf != i: t -= .7
        n = (x * 7 + y * 13 + i * 5) % 17
        if n == 0: t += 1
        if n == 8: t -= 1
        c = STONE[max(1, min(7, round(t)))]
        if (x, y) in gash: c = STONE[0]
        elif moss and up is None and (x * 5 + y * 3) % 4 < moss: c = MOSSC[2 + (x % 2)]
        elif moss and (x, y - 2) not in cell and (x * 3 + y) % 4 < moss - 1: c = MOSSC[1]
        out[x, y] = c
    return out

def line(im, pts, cols, w=1, keep=None):
    """raiz: casca com luz em cima, sombra embaixo e nós"""
    q = [T(*p) for p in pts]; done = []
    for (x0, y0), (x1, y1) in zip(q, q[1:]):
        n = max(1, int(max(abs(x1 - x0), abs(y1 - y0)) + .999))
        for i in range(n + 1):
            p = (int(x0 + (x1 - x0) * i / n), int(y0 + (y1 - y0) * i / n))
            if p not in done: done.append(p)
    body = {}
    for k, (x, y) in enumerate(done):
        ww = w + (1 if k % 7 == 3 else 0)
        for j in range(ww): body[x + j - ww // 2, y] = max(body.get((x + j - ww // 2, y), 0), 3 if j == 0 and k % 5 else 2 if j < ww - 1 or ww == 1 else 1)
        if ww == 1: body[x, y] = 3 if k % 4 else 2
    for (x, y) in body:
        if (x, y + 1) not in body and (x, y + 1) in im.p: im.put(x, y + 1, ROOT[0])
        if w > 1 and (x + 1, y) not in body and (x + 1, y) in im.p: im.put(x + 1, y, ROOT[0])
    for (x, y), c in body.items(): im.put(x, y, ROOT[c])
    # radículas penduradas
    for k in range(4, len(done), 9):
        x, y = done[k]
        for j in range(1, 3 + k % 2): im.put(x, y + j, ROOT[1 if j > 1 else 2])

def foliage(im, x, y, blobs, seed):
    """copa em tufos: (dx, dy, raio x, raio y); folhas claras em cima, buracos e folhas soltas embaixo"""
    X, Y = T(x, y); X, Y = round(X), round(Y); out = {}
    for b, (bx, by, rx, ry) in enumerate(blobs):
        for i in range(-rx - 1, rx + 2):
            for j in range(-ry - 1, ry + 2):
                n = random.Random(seed * 991 + (bx + i) * 131 + (by + j) * 17).random()
                d = (i / rx) ** 2 + (j / ry) ** 2
                if d > .72 + n * .55: continue
                t = 2.4 - 1.7 * j / ry - .5 * i / rx + (n - .5) * 2.0
                if d > .9 and j > 0: t -= 1
                out[bx + i, by + j] = LEAF[max(0, min(4, round(t)))]
    for (i, j), c in out.items():
        if (i, j + 1) not in out and (i * 7 + j) % 3 == 0: im.put(X + i, Y + j + 1, LEAF[1])
        im.put(X + i, Y + j, c)

CROWN = [(-12, 5, 6, 2), (-7, 1, 6, 3), (9, 3, 7, 3), (15, 5, 5, 2), (1, -1, 8, 4), (4, 3, 5, 2)]
SIDE = [(0, 0, 5, 2), (5, 1, 4, 2)]
FIST = [(-8.5, 6), (-9, 0), (-6, -5), (-1, -7), (4, -6), (8, -2), (9, 3), (8.5, 6)]
FISTF = [(-5, -3, 4), (1, -4, 4), (5, -1, 3), (-7, 3, 3), (-3, 3, 4), (2, 3, 3), (6, 4, 2)]
FISTC = [[(-5.2, 1), (-5.2, 7)], [(-1.4, -1), (-.6, 3), (-.6, 7)], [(4.2, 0), (4.2, 7)], [(-3.5, -3), (-2, -1.5)], [(-8, 3), (-6, 3)], [(-4, 4), (-2, 4)], [(1, 3), (3, 3)], [(5.5, 4), (8, 4)]]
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
    rock(im, ex, ey, ARM, ang * .6, 0, facets=ARMF, moss=0 if up else 2)
    line(im, [(ex - 6 * side * -1, ey + 3), (ex + 6 * side, ey - 2), (ex + 1 * side, ey - 6), (ex - 5 * side, ey - 3)], ROOT)
    rock(im, fx, fy, FIST, rot, 0, FISTC, FISTF)
    if side > 0:
        line(im, [(fx - 5, fy - 7), (fx + 3, fy - 7), (fx + 7.5, fy - 3), (fx + 9, fy + 4)] if not up else
                 [(fx + 7, fy - 5), (fx + 10, fy), (fx + 8, fy + 6)], ROOT, 2)
    if not up: rock(im, ex - 4 * side, ey + 5, [(-2.5, 2), (-2, -2), (2, -2.5), (3, 1.5)], 0, -.6)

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
        line(im, [tr(43.5, 46), tr(46, 38), tr(50, 28), tr(55, 23), tr(53, 18), tr(47, 15)], ROOT, 3)
        line(im, [tr(47, 34), tr(51, 27)], ROOT, 2)
        line(im, [tr(54, 18), tr(56, 13)], ROOT)
    def crown():
        foliage(im, *tr(49, 11), CROWN, 3); foliage(im, *tr(64, 21), SIDE, 5)
    if tree and behind: crown()
    # pernas (pés no chão)
    if legs:
        hip = by * .6
        rock(im, 55 + dx * .3, 53 + hip * .7, [(-5, 4), (-5, -3), (0, -6), (5, -3), (5, 3), (2, 5)], 0, -1, facets=[(-1, -2, 3), (2, 2, 2)])
        rock(im, 55, 58, [(-3.5, 3), (-3, -3), (3, -3), (3.5, 3)], 0, -1.6)
        rock(im, 55, 62, [(-6, 3), (-4, -3), (3, -3), (6, 3)], 0, -1, facets=[(-3, 0, 3), (2, 0, 2)], cracks=[[(-1, 0), (-1, 3)], [(2.5, 0), (2.5, 3)]])
        rock(im, 37 + dx * .3, 53 + hip * .7, [(-4, 4), (-4, -3), (0, -6), (5, -4), (4, 4)], 0, -1, facets=[(-1, -2, 3), (2, 2, 2)])
        rock(im, 37, 58, [(-3, 3), (-3, -3), (2.5, -3), (3, 3)], 0, -1.6)
        rock(im, 37, 62, [(-5, 3), (-4, -3), (3, -3), (5, 3)], 0, -1, facets=[(-3, 0, 3), (2, 0, 2)], cracks=[[(-1.5, 0), (-1.5, 3)], [(2, 0), (2, 3)]])
    rock(im, *B(47, 47), [(-8, 0), (-8, -4), (8, -4), (8, 0), (4, 5), (-4, 5)], 0, -1, facets=[(-3, -2, 2), (4, 1, 1)])
    # tronco
    rock(im, *B(44, 38), [(-13, 6), (-15, -2), (-9, -9), (2, -12), (12, -8), (17, 0), (14, 8), (0, 10)], 0, -1,
         facets=[(-10, -2, 2), (-2, -8, 3), (8, -5, 3), (12, 3, 2), (0, 5, 1)])
    if legs:
        X, Y = T(*B(45, 48)); X, Y = int(X), int(Y); bone = {'1': h(0xb9b2a2), '2': h(0x7d776c), '0': h(0x0b0b11)}
        for j, row in enumerate(('.111.', '11112', '10102', '.112.', '.1.2.')):
            for i, c in enumerate(row):
                if c != '.': im.put(X + i, Y + j, bone[c])
    fl, fr = L, R
    if not upR: arm(im, B(58, 39), fr[0], fr[1], fr[2], 1, 3)
    if not upL: arm(im, B(27, 38), fl[0], fl[1], fl[2], -1, 3)
    # ombros
    rock(im, *B(52, 36), [(-6, 4), (-6, -3), (-1, -7), (5, -5), (8, 0), (6, 5), (0, 6)], 0, 0, moss=2)
    rock(im, *B(27, 36), [(-5, 4), (-5, -2), (0, -6), (5, -4), (5, 3), (0, 5)], 0, 0, moss=3)
    rock(im, *B(33.5, 46), [(-3, 2), (-3, -2), (1, -3), (3, 0), (2, 2.5)], 0, -1)
    rock(im, *B(60, 31), [(-3, 2), (-2, -2.5), (2, -2), (3, 2)], 0, -.5, moss=2)
    # cabeça: testa de pedra e rosto escuro
    face = [B(*p) for p in ((31, 34), (45, 34), (44, 40), (40, 44), (35, 42.5), (31.5, 38.5))]
    fp = [T(*p) for p in face]
    for x in range(W):
        for y in range(H):
            if inside(fp, x + .5, y + .5): im.put(x, y, DARK)
    rock(im, *B(38, 30.5), [(-7.5, 4), (-7, -2), (-2, -6), (4, -6.5), (8, -2), (7.5, 4)], 0, 0,
         facets=[(-4, -2, 4), (1, -3, 5), (5, -1, 4), (-3, 3, 3), (3, 3, 3)], cracks=[[(-1, 0), (1, 1.5), (3, 1)]])
    line(im, [B(34, 25), B(38, 23), B(43, 22.5), B(48, 25)], ROOT)
    # queixo de pedra partida, com dentes de lasca
    rock(im, *B(38, 44.5), [(-5.5, -1), (-2, 1), (3, .5), (6, -2), (4, 3), (-3, 3.2)], 0, -.8)
    for i, x in enumerate((34.5, 37.5, 41)):
        X, Y = T(*B(x, 43)); im.put(int(X), int(Y), STONE[4 - i % 2])
    line(im, [B(31.5, 38), B(35, 44), B(41, 47), B(48, 46)], ROOT)
    for x0, y0 in ((40, 47), (46, 46), (52, 43)):      # raízes soltas pendendo do peito
        line(im, [B(x0, y0), B(x0 + 1, y0 + 4)], ROOT)
    if tree: trunk()
    if tree and not behind: crown()
    if upR: arm(im, B(58, 39), fr[0], fr[1], fr[2], 1, 9, 1)
    if upL: arm(im, B(27, 38), fl[0], fl[1], fl[2], -1, 5, 1)
    ex, ey = T(*B(35.2, 37.6)); ex, ey = int(ex), int(ey)
    hot = [h(0x4a120e), h(0x8a2014)]
    if eyes and not white:                    # brasa nas frestas da pedra; apaga junto com os olhos
        for path in (((49, 34), (51, 36), (50, 38), (53, 40)), ((26, 33), (27, 36), (25, 38)), ((40, 26), (41, 28), (43, 29))):
            q = [T(*B(*p)) for p in path]
            for (x0, y0), (x1, y1) in zip(q, q[1:]):
                for i in range(4): im.put(int(x0 + (x1 - x0) * i / 4), int(y0 + (y1 - y0) * i / 4), hot[i % 2])
        for i in range(-1, 7):
            for j in (-1, 2): im.put(ex + i, ey + j, hot[0])
        for j in (0, 1): im.put(ex - 1, ey + j, hot[0]); im.put(ex + 2, ey + j, hot[1]); im.put(ex + 3, ey + j, hot[0]); im.put(ex + 6, ey + j, hot[0])
    if glow:                                  # luz ciano saindo do rosto
        for (x, y), c in list(im.p.items()):
            d = math.hypot(x - ex - 2, (y - ey) * .9)
            k = glow * max(0, 1 - d / (7 + 8 * glow))
            k = round(k * 5) / 5              # em degraus, como cor chapada
            if k > 0:
                g = GLOW; im.p[x, y] = tuple(int(c[i] + (g[i] - c[i]) * min(.72, k)) for i in range(3)) + (255,)
    if eyes:
        c = h(0xffe0a0) if glow > .8 else EYE
        for i in ((0, 0), (1, 0), (0, 1), (1, 1), (4, 0), (5, 0), (4, 1), (5, 1)): im.put(ex + i[0], ey + i[1], c)
    elif eyes is None: pass
    if white:
        for q, c in im.p.items(): im.p[q] = tuple(int(c[i] + ((226, 222, 226)[i] - c[i]) * white) for i in range(3)) + (255,)
    if dust:                                  # lascas do golpe no chão
        for s0, x0 in ((-1, 12), (1, 69), (-1, 40), (1, 41)):
            k = dust - 1
            for i in range(3 - k // 2):
                X, Y = T(x0 + s0 * (1 + 2.2 * k + i * 1.6), 64 - (1 + i * 1.6) * (1 + .5 * k))
                im.put(int(X), int(Y), SPARK if k < 2 else CHIP)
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
                im.put(int(X), int(Y), SPARK if spark == 1 else CHIP)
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
