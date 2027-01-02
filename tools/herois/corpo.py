"""Heróis detalhados (James, 1 e 2/1/2027): corpo em 3/4, parado e andando. Quadro de 32x30 pontos no mesmo tamanho de 16x15 no mundo.
dados.json = letras e cores de cada herói. Toda cor é uma lista de 8 (uma por armadura); por isso um desenho só serve para as oito."""
import json
import math
import os

AQUI = os.path.dirname(os.path.abspath(__file__)) + '/'
DADOS = json.load(open(AQUI + 'dados.json', encoding='utf-8'))
H = DADOS['herois']
E = H['spectral']
X0 = 3                                        # o boneco (24 de largura) entra em x=3 do quadro
ORDEM = ['warrior', 'mage', 'rogue', 'huntress', 'duelist', 'cleric', 'fighter', 'archer', 'spectral', 'summoner', 'druid', 'alchemist']
FORMAS = ['fogo', 'gelo', 'ar', 'grama']      # formas da Druida Elemental: mesmo desenho, outras cores


def oito(c):
    return tuple(c) if isinstance(c, list) else (c,) * 8


class Tela:
    """pontos (x, y) do quadro -> cor nas 8 armaduras"""

    def __init__(s, h):
        s.h, s.p = h, {}
        d = H[h]
        s.d = d
        if h == 'spectral':
            s.pal = {k: oito(v) for k, v in d['pal'].items()}
            s.pc = s.pal
        else:
            s.pc = {k: oito(v) for k, v in d['pc'].items()}
            s.pal = {**s.pc, **{k: oito(v) for k, v in d['pp'].items()}}

    def px(s, x, y, c, pal=None):
        if c in '. ':
            return
        x, y = round(x), round(y)
        v = (pal or s.pal)[c]
        if s.h == 'spectral' and c == 'r':     # malha e escamas do Espectral: trama de dois tons
            m = s.pal['m']
            v = tuple(m[t] if t in (3, 4) and (x + X0 + y * (1 if t == 3 else 2)) % 2 == 0 else v[t] for t in range(8))
        s.p[x + X0, y] = v

    def art(s, l, x, y, pal=None):
        for j, r in enumerate(l):
            for i, c in enumerate(r):
                s.px(x + i, y + j, c, pal)


# ---------- andar: o pé no chão recua sempre na mesma velocidade; o outro levanta e passa. (deslocamento, altura, ponta)
PASSO = [(4, 0, 1), (2, 0, 0), (0, 0, 0), (-2, 0, 0), (-4, 0, -1), (-3, 2, -1), (0, 2, 0), (3, 1, 1)]
CORPO = [1, 1, 0, 0] * 2
BAL = [-1, -.7, 0, .7, 1, .7, 0, -.7]         # braço de perto, contrário à perna de perto
TORCE = [-1, -1, 0, 1, 1, 1, 0, -1]           # o ombro vai com o braço
ABRE = [0, 1, 1, 2, 2, 1, 1, 0]               # barra da roupa e capa


def perna_anda(q, hx, i, cor):
    fx, fy, ponta = PASSO[i % 8]
    l, m, d, P1, P2 = cor
    fim = 28 - fy
    joelho = 1.3 if fy else (.6 if fx > 0 else 0)
    for y in range(24, fim + 1):
        k = (y - 24) / (fim - 24)
        x = round(hx + fx * k + joelho * math.sin(math.pi * k))
        bota = y >= 27 - (fy > 0)
        s = (l + m + m + d) if bota else P1 * 3 + P2
        if bota and y == 27 - (fy > 0):
            s = l + l + m + d
        q.art([s], x, y)
    x = round(hx + fx)
    if ponta == 1:
        q.art([m + d], x + 3, fim)
        q.art([l + m + m], x, fim + 1)
    elif ponta == 0:
        q.art([l + m + m + d + d], x, fim + 1)
    else:
        q.art([m + d + d], x + 2, fim + 1)


def pernas_paradas(q, n, f):
    for hx, (l, m, d, P1, P2) in ((13, f), (7, n)):
        q.art([P1 * 3 + P2, P1 * 3 + P2, l + m + m + d, l + m + m + d, l + m + m + m + d], hx, 25)


def braco_anda(q, l, x, y, s, pal):
    """gira no ombro e dobra no cotovelo. s de -1 (atrás) a 1 (à frente); l = as 7 linhas do braço parado"""
    a1 = math.radians((30 if s > 0 else 36) * s)
    a2 = a1 + math.radians(20 * max(0, s) + (8 if s < 0 else 0))
    r, X, Y, vis = [], 0., 0., {}
    for j, t in enumerate(l):
        r.append((t, round(X), round(Y)))
        a = a1 if j < 3 else a2
        X += math.sin(a) * 1.08
        Y += math.cos(a)
    for t, dx, dy in r[:5]:
        for e in (1, 0):
            for i, c in enumerate(t):
                if c not in '. ':
                    vis[x + dx + i, y + dy + e] = c
    for e in (0, 1):
        for i, c in enumerate(l[5 + e]):
            if c not in '. ':
                vis[x + r[5][1] + i, y + r[5][2] + e] = c
    for (a, b), c in vis.items():
        q.px(a, b, c, pal)


def sem_soltos(q):
    """tira ponto solto, sem nenhum vizinho de lado, em cima ou embaixo"""
    for (x, y) in [p for p in q.p if p[1] >= 12 and not any((p[0] + a, p[1] + b) in q.p for a, b in ((1, 0), (-1, 0), (0, 1), (0, -1)))]:
        del q.p[x, y]


def pele(q):
    return q.pal if q.h == 'fighter' else {**q.pal, **q.pc}


def capa(q, abre, dy, costas=False, dx=0):
    a, b, c = q.d['capa']
    for y in range(17 + dy, 28):
        if costas:
            for x in range(5, 17):
                q.px(x - round(abre * max(0, y - 19) / 8), y, a if x == 5 else c if x % 4 == 0 else b)
        else:
            s = round(abre * max(0, y - 19) / 8) + (1 if y > 22 else 0)
            for x in range(4 - s, 8):
                q.px(x + dx, y, a if x == 4 - s else c if (x + y // 4) % 4 == 0 else b)


def gola(q, x, y):
    if q.h == 'huntress':
        q.art(['..rmd...mrm'], x, y)
    else:
        t = q.d['tronco'][0]
        q.art(['.' + t[1:4] + '54445' + t[-3]], x, y, {**q.pal, **q.pc})


def cabeca(q, dx, dy, nuca=False, pisca=False, gx=0):
    """gola e cabeça; nuca = de costas"""
    if q.h == 'spectral':
        q.art([E['GOLA']], dx, 15 + dy)
        c = E['CAB'] if not nuca else E['CAB'][:9] + E['NUCA']
        q.art(c, dx, dy)
        if pisca:
            q.art(E['PISCA'], dx, 10 + dy)
        return
    gola(q, 5 + dx + gx, 15 + dy)
    c = {(x, y): v for x, y, v in q.d['cabeca']}
    if nuca:
        c = de_costas(q.h, c)
    if pisca:                                  # olho fechado: pele em cima, risco embaixo
        c = {(x, y): v if v != 'k' else '4' if c.get((x, y - 1)) == 'k' else '3' for (x, y), v in c.items()}
    for (x, y), v in sorted(c.items()):
        z = q.d['capuz'].get(v, v)
        q.px(x + dx - 1, y + 1 + dy, z, None if z != v else q.pc)


def de_costas(h, c):
    """o cabelo ou capuz do alto da cabeça desce até o pescoço"""
    xs, y0 = [x for x, _ in c], min(y for _, y in c)
    m, liso = (min(xs) + max(xs)) // 2, h in ('huntress', 'summoner', 'alchemist')
    o = {}
    for (x, y), v in c.items():
        alt = [c.get((max(m - 3, min(m + 3, x)), y0 + a)) for a in ((1, 2) if liso else (2, 3))]
        alt = [a for a in alt if a]
        fica = h == 'summoner' and abs(x - m) > 5 and y < y0 + 5 or y < y0 + (7 if h == 'fighter' else 2 if liso else 5)
        o[x, y] = v if fica or not alt else alt[(x + y // 2) % 5 == 0 and len(alt) - 1]
    return o


def bracos(d):
    m, pu, mao, p = d['manga'], d['pulso'], d['mao'], d['punho']
    n, f = [m[0]] * 4 + [pu[0], mao[0], mao[1]], [m[1]] * 4 + [pu[1], mao[1], mao[2]]
    if p:
        n[4], f[4] = p[0] * 2 + p[1], p[0] + p[1] * 2
    return n, f


def barra(q, abre, dy, dx=0):
    for j, r in enumerate(q.d['barra']):
        y = 26 + j + dy
        if y > 28:
            continue
        s = round(abre * (j + 1) / 3)
        for x, c in enumerate(r):
            q.px(5 + dx + x - (s if x < 6 else 0), y, c)
        if s and r[5] != '.':
            for x in range(11 - s, 11):
                q.px(x + dx, y, r[5])


def parado(h, dy=0, pisca=False):
    q = Tela(h)
    if h == 'spectral':
        q.art(E['CAUDA'][dy], 0, 16 + dy)
        q.art([r.replace('D', '.') for r in E['BL']], 16, 18 + dy)
        pernas_paradas(q, E['PERTO'], E['LONGE'])
        tronco = E['T34']
        for y, r in tronco.items():
            q.art([r], 0, int(y) + dy)
        q.art(E['BARRA'][0][dy:], 4, 26 + dy)
        q.art(['r.', 'D.'], 17, 26 + dy)
        n, p = [r.replace('D', '.') for r in E['BN']], None
    else:
        p = pele(q)
        n, f = bracos(q.d)
        if q.d['capa']:
            capa_parada(q, dy)
        if 'costas' in q.d:
            q.art(q.d['costas'], 1, 8 + dy)
        q.art(f, 16, 18 + dy, p)
        pernas_paradas(q, *q.d['pernas'])
        corpo34(q, 0, dy)
        barra(q, 0, dy)
    cabeca(q, 0, dy, pisca=pisca, gx=1)
    for j in range(1, 5):
        q.px(9, 18 + j + dy, 'D')
    q.art(n, 6, 18 + dy, p)
    return q


def capa_parada(q, dy, abre=0):
    a, b, c = q.d['capa']
    for y in range(17, 28):
        s = round(abre * max(0, y - 19) / 8) + (1 if y > 22 else 0)
        for x in range(4 - s, 8):
            q.px(x, y + dy, a if x == 4 - s else c if (x + y // 4) % 4 == 0 else b)


def corpo34(q, tw, dy):
    for j, r in enumerate(q.d['tronco']):
        if j == 0:
            r = '.' + r[1:-1] + '.'
        if 16 + j + dy <= 26:
            q.art([r], 5 + (tw if j < 4 else 0), 16 + j + dy)


def andando(h, i):
    q, dy, longe, tw, s = Tela(h), CORPO[i], (i + 4) % 8, TORCE[i], BAL[i]
    if h == 'spectral':
        q.art(E['CAU'][(i // 2) % 4], -2, 16 + dy)
        braco_anda(q, [r.replace('D', '.') for r in E['BL']], 16 - tw, 18 + dy, -s, None)
        perna_anda(q, 11, longe, E['LONGE'])
        perna_anda(q, 10, i, E['PERTO'])
        for y, r in E['T34'].items():
            q.art([r], tw if int(y) < 20 else 0, int(y) + dy)
        q.art(E['BARRA'][ABRE[i]][dy:], 4 - ABRE[i], 26 + dy)
        q.art(['r.', 'D.'] if max(PASSO[i][0], PASSO[longe][0]) < 3 else ['rr', '.D'], 17, 26 + dy)
        n, p = [r.replace('D', '.') for r in E['BN']], None
    else:
        p = pele(q)
        n, f = bracos(q.d)
        if q.d['capa']:
            capa_parada(q, dy, ABRE[i])
        if 'costas' in q.d:
            q.art(q.d['costas'], 1, 8 + dy)
        braco_anda(q, f, 16 - tw, 18 + dy, -s, p)
        perna_anda(q, 11, longe, q.d['pernas'][1])
        perna_anda(q, 10, i, q.d['pernas'][0])
        corpo34(q, tw, dy)
        barra(q, ABRE[i], dy)
    cabeca(q, 1, dy)
    if abs(s) <= .1:
        for j in range(1, 5):
            q.px(9 + tw, 18 + j + dy, 'D')
    braco_anda(q, n, 6 + tw, 18 + dy, s, p)
    sem_soltos(q)
    return q
