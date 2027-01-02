"""Os golpes de cada arma (tools/visualizador/golpes.js) no corpo detalhado: cada passo do golpe vira camadas de pontos.
Um ponto do jogo = 2 pontos daqui; o desenho da arma é o do item. Braços e mãos usam cores simbólicas ('S', n), que cada herói
troca pelas suas: n de 0 a 17 no braço de perto (manga, antebraço, punho, mão 3x3) e de 18 a 35 no de longe."""
import math

import corpo as C

E = C.E
OMB = {-2: ((6, 18), (18, 18)), -1: ((6, 18), (18, 18)), 0: ((7, 18), (17, 18)), 1: ((9, 18), (16, 18)), 2: ((13, 18), (8, 18)), 3: ((13, 18), (7, 18))}
INC = {-2: -2, -1: 0, 0: 0, 1: 1, 2: 3, 3: 0}
SOCO = ('socos', 'sequencia', 'murro', 'fighter', 'pugilist', 'martial')
ALC = 14.                                     # comprimento do braço


def hexa(v):
    return tuple(int(v[i:i + 2], 16) for i in (0, 2, 4))


def inclina(k):
    return INC[k['v']] if k.get('L') is None else round(k['L'] * 1.5)


def agacha(k):
    return min(5, 2 * k.get('dy', 0))


def pos(m):
    return 2 * m[0] - 1.5, 2 * m[1] + 2


def limita(o, p, n=ALC):
    d = max(.01, math.hypot(p[0] - o[0], p[1] - o[1]))
    f = min(1, n / d)
    return o[0] + (p[0] - o[0]) * f, o[1] + (p[1] - o[1]) * f


def rapido(k):
    return abs(k.get('ox', 0)) + (2 if k.get('r') else 0) > 1


# ---------------------------------------------------------------- corpo sem braços (um por pose)
def chave(k):
    return k['v'], agacha(k), tuple(map(tuple, k['pe'])), inclina(k), rapido(k)


def perna(q, hx, pe, cor, dy):
    l, m, d, P1, P2 = cor
    if len(pe) > 2 or pe[1] > 2:              # chute ou joelhada: coxa, joelho e canela
        pts = [(hx + 1, 24 + min(2, dy))]
        if len(pe) > 2:
            pts.append((1.6 * pe[2] + 2.6, 28 - 2 * pe[3]))
        pts.append((1.6 * pe[0] + 2.6, 28 - 2 * pe[1]))
        passos = []
        for (a, b), (c, e) in zip(pts, pts[1:]):
            n = max(1, round(math.hypot(c - a, e - b) * 1.5))
            passos += [(a + (c - a) * t / n, b + (e - b) * t / n) for t in range(n)]
        passos.append(pts[-1])
        bota = len(passos) - 8
        for i, (x, y) in enumerate(passos):
            x, y = round(x), round(y)
            a, b, c = (l, m, d) if i >= bota else (P1, P1, P2)
            q.art([a + a + b, a + b + c, b + c + c], x, y - 1)
        x, y = round(pts[-1][0]), round(pts[-1][1])
        q.art([l + m, m + m, m + d, d + d], x + 2, y - 2)
        return
    fx, lev = 1.6 * pe[0] + 2.6, pe[1] * 2
    fim, top = 28 - lev, 24 + dy
    for y in range(top, fim + 1):
        k = (y - top) / max(1, fim - top)
        x = round(hx + (fx - hx) * k + (1.2 if lev else 0) * math.sin(math.pi * k))
        q.art([(l + l + m + d if y == 27 else l + m + m + d) if y >= 27 - (lev > 0) else P1 * 3 + P2], x, y)
    q.art([l + m + m + d + d], round(fx), fim + 1)


def tronco(q, v):
    """linhas 16 a 25: 3/4 pronto; de lado e de costas saem dele (pano liso, mesmas cores)"""
    c = q.d['tronco']
    if v < 2:
        return [('.' + r[1:-1] + '.' if j == 0 else r, 5) for j, r in enumerate(c)]
    o = []
    for j, r in enumerate(c):
        if v == 2:
            r = r[:5] + r[6:12]
        elif j != 7:
            e = r[0] if r[0] != '.' else r[1]
            a = r[1] if r[1] != '.' else e
            n = e + a * 5 + c[3][5] + a * 3 + c[3][4] + c[3][-2:]
            r = n if r[2] != '.' else n[:2] + '.' + n[3:6] + '.' + n[7:]
        o.append(('.' + r[1:-1] + '.' if j == 0 else r, 6 if v == 2 else 5))
    return o


def corpo(h, k, n=0):
    """corpo sem braços nem cabeça. n = número da pose, só para variar o cachecol"""
    q, v, c, L, abre = C.Tela(h), k['v'], agacha(k), inclina(k), 2 if rapido(k) else 0
    if h == 'spectral':
        q.art(E['CAU'][n % 4] if abre else [' ' * 3 + r for r in E['CAUDA'][n % 4]], -2 + (0 if v < 2 else 1) + min(0, L), 16 + c)
        perna(q, 13, k['pe'][1], E['LONGE'], c)
        perna(q, 9, k['pe'][0], E['PERTO'], c)
        for y, r in (E['PEITO'] if v < 0 else E['T34'] if v < 2 else E['LADO'] if v == 2 else E['COSTAS']).items():
            y = int(y)
            if y + c <= 27:
                q.art([r], (1 if v == 2 else 0) + round(L * max(0, 22 - y) / 10), y + c)
        b, n, y = E['BARRA'][abre], 3 - min(2, c), 26 + c if c < 2 else 27
        if v < 0:
            q.art(['.RrT', '.m..'][:n], 4, y)
            q.art(['Tm.', '.D.'][:n], 16, y)
        else:
            q.art(b[3 - n:] if c else b, 4 - abre, y)
            q.art(['r.', 'D.'][:n], 17, y)
        return q
    d = q.d
    if d['capa'] and v != 3:
        C.capa(q, abre, c, dx=max(0, v - 1))
    if 'costas' in d:
        q.art(d['costas'], 1 + round(L / 2), 8 + c)
    perna(q, 13, k['pe'][1], d['pernas'][1], c)
    perna(q, 9, k['pe'][0], d['pernas'][0], c)
    for j, (r, x) in enumerate(tronco(q, v)):
        if j + c <= 10:
            q.art([r], x + round(L * max(0, 6 - j) / 10), 16 + j + c)
    for j, r in enumerate(d['barra']):
        y = 26 + j + c
        if y <= 28:
            q.art([r[:6]], 5 - round(abre * (j + 1) / 3), y)
            q.art([r[6:]], 11, y)
    if d['capa'] and v == 3:
        C.capa(q, abre, c, costas=True)
    return q


def cabeca(h, nuca):
    q = C.Tela(h)
    C.cabeca(q, 0, 0, nuca=nuca)
    return q


def onde_cabeca(k):
    """deslocamento da cabeça e se aparece a nuca"""
    return round(inclina(k) * 1.2) + (0 if k['v'] < 0 else 1), agacha(k), k['v'] == 3


def cores_dos_bracos(h):
    """as 36 cores simbólicas de um herói; None = não pinta"""
    q = C.Tela(h)
    if h == 'spectral':
        cor = lambda s: [q.pal[c] if c != '.' else None for c in s]
        return cor('Rrm' + 'lqQ' * 2 + 'aababbbbc') + cor('mmD' + 'qQk' * 2 + 'bbcbccccd')
    p, d = C.pele(q), q.d
    cor = lambda s: [p[c] if c != '.' else None for c in s]
    m, pu, mao = d['manga'], d['pulso'], d['mao']
    return cor(m[0] * 2 + pu[0] + ''.join(mao)) + cor(m[1] * 2 + pu[1] + mao[1] + mao[2] + '...')


# ---------------------------------------------------------------- arma, braços e efeitos
class Camadas:
    """a = atrás do corpo, m = entre o corpo e a cabeça, f = na frente. Ponto: (x, y, cor, alfa); cor = (r, g, b) ou ('S', n)"""

    def __init__(s):
        s.a, s.m, s.f = [], [], []
        s.onde = s.a

    def rgb(s, x, y, c, a=255):
        x, y = math.floor(x + .5), math.floor(y + .5)
        if a >= 255:
            s.onde[:] = [p for p in s.onde if p[0] != x or p[1] != y]
        s.onde.append((x, y, c, a))

    def bloco(s, l, x, y, k=1.):
        """pontos do jogo (x, y, cor) a partir da mão: cada um vale 2x2"""
        x, y = round(x), round(y)
        for a, b, c in l:
            for i in (0, 1):
                for j in (0, 1):
                    s.rgb(x + 2 * a + i, y + 2 * b + j, hexa(c[:6]), int(c[6:], 16) if len(c) > 6 else 255)


def reta(q, a, b, cor, fim=None):
    n = max(1, round(max(abs(b[0] - a[0]), abs(b[1] - a[1]))))
    vert = abs(b[1] - a[1]) >= abs(b[0] - a[0])
    for t in range(n + 1):
        x, y = a[0] + (b[0] - a[0]) * t / n, a[1] + (b[1] - a[1]) * t / n
        base = fim if fim is not None and t >= n - 2 else cor
        for k in (-1, 0, 1):
            q.rgb(round(x) + (k if vert else 0), round(y) + (0 if vert else k), ('S', base + k + 1))


def braco(q, o, m, perto, it=None, cot=None, arma=None):
    """do ombro à mão, dobrando no cotovelo (que cai para baixo, a não ser que o golpe diga onde ele fica)"""
    s = 0 if perto else 18
    if cot:
        e = limita(o, cot, ALC * .62)
        m = limita(e, m, ALC * .62)
    else:
        d = math.hypot(m[0] - o[0], m[1] - o[1])
        h = math.sqrt(max(0, (ALC / 2) ** 2 - (d / 2) ** 2))
        ux, uy = ((m[0] - o[0]) / d, (m[1] - o[1]) / d) if d else (0, 1)
        nx, ny = -uy, ux
        if ny < 0 or (abs(ny) < .2 and nx > 0):
            nx, ny = -nx, -ny
        e = ((o[0] + m[0]) / 2 + nx * h * .8, (o[1] + m[1]) / 2 + ny * h * .8)
    reta(q, o, e, s)
    reta(q, e, m, s + 3, s + 6)
    x, y = round(m[0]), round(m[1])
    if arma:                                   # sai: a arma fica por baixo da mão
        q.bloco(arma, x, y)
    if it and it['estilo'] in SOCO and not it.get('nu') and it.get('base') != 'sai':
        return luva(q, x, y, it)
    for j in range(3):
        for i in range(3):
            q.rgb(x - 1 + i, y - 1 + j, ('S', s + 9 + j * 3 + i))


def luva(q, x, y, it):
    c = it['cores']
    a, b, s = c[1 if len(c) > 3 else 0], c[len(c) // 2], c[-2] if len(c) > 1 else c[-1]
    grande = it['estilo'] == 'murro' or it.get('base') == 'gauntlets'
    l = ['.ijji.', 'ijjjjJ', 'ijjjJk', 'jjjJJk', 'jjJJkk', '.JJkk.'] if grande else ['.ij.', 'ijJJ', 'jJJk', '.Jk.']
    cor = {'i': a, 'j': a if grande else b, 'J': b, 'k': s}
    d = 2 if grande else 1
    for j, r in enumerate(l):
        for i, z in enumerate(r):
            if z != '.':
                q.rgb(x - d + i, y - d - 1 + j + (1 if grande else 0), hexa(cor[z]))


def rastro(q, k, mao, alc, cor, frente, c, L):
    a0, a1 = k['r']
    ch = k.get('chato')
    alto = -20 if k.get('alto') else -16 if ch and k['m'][1] < 4 else 4 if ch and k['m'][1] > 10 else 0
    cx, cy = 12 + L, (20 if ch and not k.get('alto') else 17) + c + alto
    g = math.radians(k.get('a') or 0)
    tp = mao[0] + math.cos(g) * alc, mao[1] - math.sin(g) * alc
    R = max(20, min(34, abs(tp[0] - cx) if ch else math.hypot(tp[0] - cx, tp[1] - cy)))
    F, n, visto = .42 if ch else 1, int(abs(a1 - a0) * 1.2) + 2, set()
    for i in range(n):
        f = i / (n - 1)
        g = math.radians(a0 + (a1 - a0) * f)
        sn = math.sin(g)
        if (ch and sn > .05) == frente:
            continue
        esp, e = 1 + 6 * f, 0
        while e < esp:
            x, y = round(cx + math.cos(g) * (R - e)), round(cy - sn * (R - e) * F)
            e += .5
            if (x, y) in visto:
                continue
            visto.add((x, y))
            b = e / esp
            q.rgb(x, y, (255, 255, 255) if b < .45 and f > .35 else cor, int((60 + 195 * f) * (1 if b < .7 else .6)))


def curva(q, k, dx, dy):
    """rastro do punho ou do pé: do começo, pela curva, até a ponta"""
    (x0, y0), (x1, y1), (x2, y2) = (pos(p) for p in k['tr'])
    visto = set()
    for i in range(61):
        f = i / 60
        x = (1 - f) ** 2 * x0 + 2 * f * (1 - f) * x1 + f * f * x2 + dx * f
        y = (1 - f) ** 2 * y0 + 2 * f * (1 - f) * y1 + f * f * y2 + dy * f
        for e in range(1 + int(3 * f)):
            p = round(x), round(y) + e
            if p not in visto:
                visto.add(p)
                q.rgb(*p, (255, 255, 255), 85 if f < .35 else 150 if f < .7 else 220)


def linha(q, pts, c1, c2):
    for (a, b), (c, d) in zip(pts, pts[1:]):
        n = max(1, round(max(abs(c - a), abs(d - b))))
        for t in range(n + 1):
            x, y = round(a + (c - a) * t / n), round(b + (d - b) * t / n)
            q.rgb(x, y, hexa(c1 if (x + y) % 5 else c2))


BOLA = [(-1, -2, 'b4b4b4'), (0, -2, 'dcdcdc'), (1, -2, '8a8a8a'), (-2, -1, 'dcdcdc'), (-1, -1, 'ffffff'), (0, -1, 'b4b4b4'), (1, -1, '8a8a8a'), (2, -1, '6a6a6a'),
        (-2, 0, 'b4b4b4'), (-1, 0, 'b4b4b4'), (0, 0, '8a8a8a'), (1, 0, '6a6a6a'), (2, 0, '505050'), (-2, 1, '8a8a8a'), (-1, 1, '8a8a8a'), (0, 1, '6a6a6a'),
        (1, 1, '505050'), (-1, 2, '6a6a6a'), (0, 2, '505050')]
CHICOTE = {'atras': [(-5, -1), (-9, 4), (-8, 8)], 'roda': [(6, -3), (13, 0), (8, 2)], 'sobe': [(4, -2), (9, 1), (15, -5)], 'alto': [(-5, -4), (-11, -1)],
           'reto': [(7, -1), (15, 0), (19, -1)], 'cai': [(5, 1), (9, 5), (13, 5)], 'fim': [(2, 5), (-1, 8)]}


def cabo(q, m, ca, sa, n):
    for i in range(-4, 2 * n):
        for e in (0, 1):
            x, y = m[0] + ca * i + (abs(sa) > .5) * e, m[1] + sa * i + (abs(sa) <= .5) * e
            q.rgb(x, y, hexa('a4732c' if i // 2 % 3 and not e else '7a5420'))
    return m[0] + ca * 2 * n, m[1] + sa * 2 * n


def arco(q, it, k, t, m):
    """o arco do jogo, em pé na mão; a corda estica até a mão que puxa"""
    x, y = round(t[0]), round(t[1])
    p = {}
    for a, b, c in it['r']['0']:
        for i in (0, 1):
            for j in (0, 1):
                if not hexa(c)[2] > hexa(c)[0] + 40:
                    p[2 * a + i, 2 * b + j] = hexa(c)
    x += 2 - max(a for a, b in p if abs(b) < 3)          # a mão fecha no meio do arco
    topo, pe = min(p, key=lambda z: (z[1], z[0])), max(p, key=lambda z: (z[1], -z[0]))
    mx = round(m[0]) + 1 if k.get('puxa') else x + topo[0]
    for a in (topo, pe):
        for z in range(41):
            f = z / 40
            q.rgb(x + a[0] + (mx - x - a[0]) * f, y + a[1] - a[1] * f, hexa('4fd0d8'))
    for (a, b), c in p.items():
        q.rgb(x + a, y + b, c)
    if k.get('puxa'):
        flecha(q, mx, y, 'e8c98a')


def flecha(q, x, y, haste, n=9):
    for i in range(n):
        q.bloco([(0, 0, 'ffffff' if i == n - 1 else 'd83028' if i < 2 else haste)], x + 2 * i, y)


def besta(q, it, k, X, Y):
    """deitada: o arco da besta fica de lado, quase sem altura"""
    mapa = {(a, b): c for a, b, c in it['P']}
    madeira = next((mapa[p] for p in ((-1, 1), (-1, 2), (0, 1)) if p in mapa), it['cores'][2])
    sombra = '%02x%02x%02x' % tuple(round(v * .62) for v in hexa(madeira))
    l = [(8, -2, '6a6a6e'), (9, -1, '8e8e92'), (6, -3, '6a6a6e'), (7, -3, '6a6a6e')]
    for i in range(-4, 10):
        l.append((i, 0, 'e4e4e4' if i == 9 else madeira))
        if -4 < i < 7:
            l.append((i, 1, sombra))
    l += [(-4, 1, madeira), (-4, 2, sombra), (-3, 2, sombra), (1, 2, sombra)]
    q.bloco(l, X, Y)
    x, y = round(X), round(Y)
    linha(q, [(x + 8, y + 10), (x + 2, y) if k.get('puxa') else (x + 10, y + 2)], 'e0cfa8', 'e0cfa8')
    q.bloco([(9, 1, 'ffffff'), (8, 1, 'e4e4e4'), (8, 2, 'ffffff'), (7, 2, 'cccccc'), (7, 3, 'ffffff'), (6, 3, 'b0b0b4'), (6, 4, 'e4e4e4'), (5, 4, 'b0b0b4'),
             (5, 5, 'cccccc'), (4, 5, '8e8e92')], X, Y)
    if k.get('puxa'):
        flecha(q, x + 2, y - 2, 'c8ccd4')


def estilingue(q, it, k, t, m):
    x, y = round(t[0]), round(t[1])
    c = it['cores']
    a, b = c[len(c) >> 1], c[-3] if len(c) > 2 else c[len(c) >> 1]
    if k.get('puxa'):
        for dx in (-2, 6):
            linha(q, [(x + dx, y - 12), (m[0] + 2, m[1])], 'e0cfa8', 'e0cfa8')
        q.bloco([(0, -1, 'c8c8c8'), (1, -1, '9a9a9a'), (1, 0, '6a6a6a')], m[0] + 2, m[1])
    q.bloco([(0, 1, b), (1, 1, b), (0, 0, a), (1, 0, b), (0, -1, a), (1, -1, b), (0, -2, a), (1, -2, b), (-1, -3, a), (0, -3, b), (2, -3, b), (1, -3, b),
             (-2, -4, a), (-1, -4, b), (2, -4, a), (3, -4, b), (-2, -5, a), (3, -5, a), (-2, -6, a), (3, -6, a)], x, y)


def escudo(q, it, t):
    """escudo menor, preso no braço"""
    P = {(a, b): c for a, b, c in it['P']}
    xs, ys = [p[0] for p in P], [p[1] for p in P]
    w, h = max(xs) - min(xs) + 1, max(ys) - min(ys) + 1
    HH = 11 if it['id'] == 'greatshield' else 9
    W = max(4, round(w * HH / h * .7))
    l = []
    for y in range(HH):
        for x in range(W):
            c = P.get((min(xs) + int((x + .5) * w / W), min(ys) + int((y + .5) * h / HH)))
            if c:
                l.append((x - 1, y - (HH >> 1), c))
    q.bloco(l, *t)


def golpe(it, k):
    """as três camadas de um passo do golpe"""
    q = Camadas()
    est = it['estilo']
    est = 'escudada' if est == 'muralha' else 'arremesso' if est.startswith('joga') else est
    v, c, L = k['v'], agacha(k), inclina(k)
    soco, troca = est in SOCO, est in ('arco', 'estilingue', 'escudada')
    cor = hexa(it['cor'])
    on, of = OMB[v]
    on, of = (on[0] + (L if v != 2 else 0) * .5, on[1] + c), (of[0], of[1] + c)
    ang = (round((k.get('a') or 0) / 45) * 45 + 180) % 360 - 180
    ang = 180 if ang == -180 else ang
    ca, sa = math.cos(math.radians(ang)), -math.sin(math.radians(ang))
    quer = pos(k['m'])
    m = limita(on, quer)
    duas = bool(it.get('d')) and not k.get('t')
    quer_t = (m[0] - ca * it['d'] * 1.6, m[1] - sa * it['d'] * 1.6) if duas else pos(k['t'] if k.get('t') else [2, 10] if v >= 1 else [13, 9])
    t = limita(of, quer_t)
    cm, ct = pos(k['cm']) if k.get('cm') else None, pos(k['ct']) if k.get('ct') else None
    alc = 0 if soco or est == 'arco' else 2 * it['alc']
    sai = [tuple(p) for p in it['r'][str(k.get('sa', 180))]] if it.get('base') == 'sai' else None
    duas_armas = est == 'duas' and k.get('a') is not None

    def perto():
        braco(q, on, m, True, it, cm, sai)

    def longe():
        braco(q, of, t, False, it, ct, sai or (it['r'][str(ang)] if duas_armas else None))

    trilha = k.get('r') and not soco and est != 'chicote'
    alcr = alc + (10 if est == 'mangual' else 0)
    q.onde = q.a
    if trilha:
        rastro(q, k, quer, alcr, cor, False, c, L)
    chute = len(k['pe'][0]) > 2 or k['pe'][0][1] > 2
    if k.get('tr') and chute:
        curva(q, k, 0, 0)

    def arma():
        if soco or troca or est == 'besta':
            return
        if est == 'mangual':
            x, y = cabo(q, m, ca, sa, 8)
            b = math.radians(k['b'] if k.get('b') is not None else (k.get('a') or 0) + (10 if k.get('acerta') else 40 if k.get('r') else -70))
            for i in range(1, 11):
                q.rgb(x + math.cos(b) * i, y - math.sin(b) * i, hexa('dcdcdc' if i // 2 % 2 else '8a8a8a'))
            q.bloco(BOLA, x + math.cos(b) * 12, y - math.sin(b) * 12)
        elif est == 'chicote':
            x, y = cabo(q, m, ca, sa, 5)
            a = k.get('a') or 0
            jeito = k.get('b') or ('reto' if k.get('acerta') else 'atras' if a >= 135 else 'alto' if a == 90 else 'cai' if a < 0 else 'fim')
            pts = [(x, y)] + [(x + 2 * a, y + 2 * b) for a, b in CHICOTE[jeito]]
            linha(q, pts, '8a5a20', '5c3a12')
            linha(q, [(a, b + 1) for a, b in pts], '8a5a20', '5c3a12')
            if k.get('acerta'):
                q.bloco([(1, -1, 'ffffff'), (2, -2, 'ffffff'), (1, 1, 'ffffff'), (2, 2, 'ffffff'), (2, 0, 'ffe27a')], *pts[-1])
        elif k.get('a') is not None:
            q.bloco(it['miudo'] if it.get('solto') else it['r'][str(ang)], *m)

    atras = ang == 90 and k.get('a') is not None or v == 3
    if atras:
        arma()
    na_frente = (duas or est == 'besta') and v <= 1
    guarda = (soco or duas_armas) and v <= 0
    if not na_frente and not guarda and not troca:
        longe()
    q.onde = q.m
    if not atras:
        arma()
    sobe = m[1] < 9 and m[0] < 14 and est != 'besta'
    if sobe:
        if na_frente:
            longe()
        perto()
    q.onde = q.f
    if k.get('tr') and not chute:
        curva(q, k, m[0] - quer[0] if k['m'][0] >= (k.get('t') or [0])[0] else t[0] - quer_t[0], 0)
    if est == 'besta':
        besta(q, it, k, *m)
    if na_frente and not sobe or troca or guarda:
        longe()
    if est == 'arco':
        arco(q, it, k, t, m)
    elif est == 'estilingue':
        estilingue(q, it, k, t, m)
    elif est == 'escudada':
        escudo(q, it, t)
    if trilha:
        rastro(q, k, quer, alcr, cor, True, c, L)
    if k.get('risco'):
        p = t if k['risco'] < 0 else m
        x = p[0] + alc + (4 if soco else 0)
        for d, n in ((-3, 14), (3, 18), (0, 8)):
            for z in range(n):
                q.rgb(x - z - (2 if d else -n), p[1] + d, (235, 248, 255), int(230 * (1 - z / n)))
    if not sobe:
        perto()
    cx, chao = m[0] + ca * alc * .7, 28 - 2 * k.get('oy', 0)
    fogo = it['id'] == 'james_seismic_hammer'
    if k.get('po'):
        n = k['po']
        for z in range(9):
            w, alto = (z - 4) * (2 + n * 1.6), (4 - abs(z - 4)) * n * .5
            for x in (0, 1, 2):
                for y in (0, 1):
                    q.rgb(cx + w + x, chao - alto + y, ((255, 154, 60) if fogo else (196, 186, 168)) if (z + x) % 2 else (150, 140, 124), max(60, 255 - 60 * n))
    if k.get('racha'):
        n = 4 + k['racha'] * 4
        for dx, dy in ((-1, .34), (1, .34), (.7, .8), (-.6, .75)):
            for i in range(1, n + 1):
                x, y = round(cx + dx * i), round(chao + 2 + dy * i + (1 if i % 5 < 2 else 0))
                q.rgb(x, y, hexa('ff9a3c' if fogo and i % 7 > 4 else '1c1a18'), 255 if fogo and i % 7 > 4 else 220)
    return q


# ---------------------------------------------------------------- junta tudo (prévias e folhas; no jogo quem junta é james/Strike)
def mistura(o, x, y, c, a=255):
    u = o.get((x, y))
    if a < 255 and u:
        c = tuple((c[i] * a + u[i] * (255 - a)) // 255 for i in range(3))
        a = max(a, u[3])
    o[x, y] = tuple(c) + (a,)


def quadro(h, it, k, t=1, n=0, forma=None, troca=None):
    """(x, y) -> cor, no quadro de 32x30 do herói (pode passar da borda)"""
    o, g, b, s = {}, golpe(it, k), corpo(h, k, n), cores_dos_bracos(h)
    dx, dy, nuca = onde_cabeca(k)
    cb = cabeca(h, nuca)
    pinta = troca or (lambda c8, t: c8[t])

    def camada(l):
        for x, y, c, a in l:
            if c[0] == 'S':
                c = s[c[1]]
                if c is None:
                    continue
                c = hexa(pinta(c, t))
            mistura(o, x + C.X0, y, c, a)
    camada(g.a)
    for p, c in b.p.items():
        mistura(o, *p, hexa(pinta(c, t)))
    camada(g.m)
    for (x, y), c in cb.p.items():
        mistura(o, x + dx, y + dy, hexa(pinta(c, t)))
    camada(g.f)
    return o
