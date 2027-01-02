#!/usr/bin/env python3
"""Gera no jogo os heróis detalhados: python3 tools/herois/gera.py (na raiz; precisa de node e Pillow).
Saída em core/src/main/assets/: sprites/chars/detalhe/*.png (32 quadros de 32x30 por armadura, 8 armaduras) e
strikes/detalhe/*.bin (corpo de cada herói sem os braços, e um arquivo por arma). Quem lê: james/HeroArt, james/HD e james/Strike.
Os desenhos antigos (16x15) não são tocados: HeroArt.FINE = false volta a eles."""
import json
import os
import subprocess
import tempfile

from PIL import Image

import corpo as C
import golpes as G

RAIZ = os.path.join(C.AQUI, '../../')
A = RAIZ + 'core/src/main/assets/'
FOLHAS, GOLPES = A + 'sprites/chars/detalhe/', A + 'strikes/detalhe/'
NOMES = C.ORDEM + ['druid_' + f for f in C.FORMAS]


def armas():
    """os itens (pontos rrggbbaa de cada ícone) passam por fonte.js, que devolve golpes e ângulos"""
    with tempfile.TemporaryDirectory() as d:
        ids = subprocess.run(['node', C.AQUI + 'fonte.js'], capture_output=True, text=True, check=True)
        ic = {}
        for i in ids.stdout.split():
            im = Image.open(A + f'sprites/items/{i}.png').convert('RGBA')
            px = im.load()
            ic[i] = {'w': im.width, 'h': im.height, 'g': ['%02x%02x%02x%02x' % px[x, y] if px[x, y][3] else None for y in range(im.height) for x in range(im.width)]}
        json.dump(ic, open(d + '/i.json', 'w'))
        subprocess.run(['node', C.AQUI + 'fonte.js', d + '/i.json', d + '/o.json'], check=True)
        return json.load(open(d + '/o.json'))


def troca(nome):
    """a forma da Druida só muda as cores"""
    if not nome.startswith('druid_'):
        return lambda c8: c8
    f = C.DADOS['formas'][nome[6:]]
    return lambda c8: tuple(f[t].get(c, c) for t, c in enumerate(c8))


FIRME, AVANCO, AR = [[2, 0], [8, 0]], [[-1, 0], [10, 0]], [[2, 2], [8, 1]]
# quadros que não são de golpe de arma. CAST_UP e CAST_OUT: a mão da frente fica onde MageCast põe o cajado
SOLTOS = {
    17: dict(v=-1, m=[0, 7], t=[12, 9], pe=[[2, 0], [8, 0]]),
    18: dict(v=-1, m=[2, 3], t=[13, 8], pe=[[1, 0], [8, 0]]),
    19: dict(v=0, m=[3, 4], t=[13.7, 9], pe=[[1, 0], [9, 0]]),
    20: dict(v=1, m=[10, 10], t=[14.75, 8.5], pe=AVANCO, dy=1),
    21: dict(v=1, m=[13, 10], t=[11, 11], pe=AVANCO, dy=1),
    22: dict(v=0, m=[4, 11], t=[11, 10], pe=FIRME),
    23: dict(v=0, m=[7, 10], t=[9.5, 10], pe=FIRME),
    24: dict(v=0, m=[8, 11], t=[10.5, 11], pe=FIRME, dy=1),
    25: dict(v=0, m=[7, 11], t=[10.5, 10], pe=FIRME),
    26: dict(v=0, m=[8, 10], t=[9.5, 11], pe=FIRME, dy=1),
    27: dict(v=0, m=[0, 7], t=[14, 7], pe=AR, ox=2),
    28: dict(v=0, m=[0, 6], t=[14, 6], pe=[[3, 2], [7, 1]], ox=2),
    29: dict(v=0, m=[6, 10], t=[10.5, 10], pe=FIRME, papel=1),
    30: dict(v=0, m=[6, 10], t=[10.5, 10], pe=FIRME, papel=2),
    31: dict(v=0, m=[6, 9], t=[10.5, 9], pe=FIRME, papel=3),
}
PAPEL = {1: ['lffffffl', 'ljjjjjjl'], 2: ['lFFFFFFl', 'FFjjjjFF', 'lffffffl'], 3: ['lFFFFFFl', 'FjjFjjjF', 'FFFFFFFF', 'FjjjFjjF', 'lffffffl']}
COR_PAPEL = {'l': '9a8452', 'f': 'cdb47c', 'F': 'f2e4b8', 'j': '7d6238'}


def quadros(nome, punho):
    """32 quadros: cada um é {(x, y): cores das 8 armaduras}"""
    h = nome.split('_')[0]
    r = [C.parado(h).p, C.parado(h, pisca=True).p, C.parado(h, 1).p, C.parado(h, 1, pisca=True).p]
    r += [C.andando(h, i).p for i in range(8)] + [None] * 5
    braco = G.cores_dos_bracos(h)
    for n in range(17, 32):
        k = SOLTOS[n]
        g, b, o = G.golpe(punho, k), G.corpo(h, k, n), {}
        dx, dy, nuca = G.onde_cabeca(k)
        camada = lambda l: [o.__setitem__((x + C.X0, y), braco[c[1]]) for x, y, c, a in l if braco[c[1]]]
        camada(g.a)
        o.update(b.p)
        camada(g.m)
        o.update({(x + dx, y + dy): c for (x, y), c in G.cabeca(h, nuca).p.items()})
        if 'papel' in k:
            l = PAPEL[k['papel']]
            for j, s in enumerate(l):
                for i, c in enumerate(s):
                    o[C.X0 + 11 + i, 22 - len(l) // 2 + j] = C.oito(COR_PAPEL[c])
        camada(g.f)
        r.append(o)
    return r


def copia(punho):
    """cópia do Pacto: o Invocador de olhos vermelhos"""
    d = C.H['summoner']['pc']
    antes = d['k'], d['0']
    d['k'], d['0'] = 'c01818', 'ff3030'
    im = folha('summoner', punho)
    d['k'], d['0'] = antes
    return im


def folha(nome, punho):
    im, pinta = Image.new('RGBA', (1024, 256)), troca(nome)
    px = im.load()
    for i, q in enumerate(quadros(nome, punho)):
        for (x, y), c in (q or {}).items():
            if 0 <= x < 32 and 0 <= y < 30:
                for t, v in enumerate(pinta(c)):
                    px[i * 32 + x, t * 30 + y] = G.hexa(v) + (255,)
    cav = Image.open(C.AQUI + 'caveiras.png').convert('RGBA').crop((0, NOMES.index(nome) * 30, 160, NOMES.index(nome) * 30 + 30))
    for t in range(8):
        im.paste(cav, (384, t * 30))
    return im


def s8(v):
    v = int(v)
    if not -128 <= v <= 127:
        raise ValueError('longe demais: %d' % v)
    return v & 255


def u16(v):
    return [v >> 8, v & 255]


def grade(p, ind):
    """desenho num retângulo: x, y, largura, altura e um número de cor por ponto (0 = vazio)"""
    xs, ys = [x for x, _ in p], [y for _, y in p]
    x0, y0, w, h = min(xs), min(ys), max(xs) - min(xs) + 1, max(ys) - min(ys) + 1
    return [s8(x0), s8(y0), w, h] + [ind(p[x, y]) if (x, y) in p else 0 for y in range(y0, y0 + h) for x in range(x0, x0 + w)]


def heroi(nome, poses):
    h, pinta, pal = nome.split('_')[0], troca(nome), {}

    def ind(c8):
        return pal.setdefault(pinta(c8), len(pal) + 1)
    corpo = []
    for n, k in enumerate(poses):
        corpo += grade(G.corpo(h, k, n).p, ind)
    for nuca in (False, True):
        corpo += grade(G.cabeca(h, nuca).p, ind)
    if len(pal) > 255:
        raise ValueError('cores demais em ' + nome)
    b = [1, len(pal)]
    for t in range(8):
        for c in pal:
            b += G.hexa(c[t])
    br = [pinta(c) if c else None for c in G.cores_dos_bracos(h)]
    for t in range(8):
        for c in br:
            b += list(G.hexa(c[t])) + [255] if c else [0, 0, 0, 0]
    return bytes(b + u16(len(poses)) + corpo)


def arma(it, poses, chaves):
    pal, b = {}, [2, len(it['partes'])]

    def cor(c, a):
        if c[0] == 'S':
            return c[1]
        a = 255 if a > 247 else a // 17 * 17
        return pal.setdefault((*c, a), len(pal) + 36)

    for p in it['partes']:
        b.append(len(p))
        for k in p:
            c = G.chave(k)
            if c not in chaves:
                chaves[c] = len(poses)
                poses.append(k)
            dx, dy, nuca = G.onde_cabeca(k)
            b += u16(chaves[c]) + [k['dura'], s8(2 * k.get('ox', 0)), s8(2 * k.get('oy', 0)),
                                   bool(k.get('acerta')) | bool(k.get('treme')) << 1 | bool(k.get('voa')) << 2 | nuca << 3, s8(dx), s8(dy)]
            g = G.golpe(it, k)
            for l in (g.a, g.m, g.f):
                fila = []                      # x, y, quantos pontos seguidos, cor
                for x, y, c, a in l:
                    x, c = x + C.X0, cor(c, a)
                    u = fila[-1] if fila else None
                    if u and u[1] == y and u[3] == c and u[0] + u[2] == x and u[2] < 255:
                        u[2] += 1
                    else:
                        fila.append([x, y, 1, c])
                b += u16(len(fila))
                for x, y, n, c in fila:
                    b += [s8(x), s8(y), n, c]
    if len(pal) > 219:
        raise ValueError('cores demais em ' + it['id'])
    b.append(len(pal))
    for c in pal:
        b += c
    return bytes(b)


def main():
    os.makedirs(FOLHAS, exist_ok=True)
    os.makedirs(GOLPES, exist_ok=True)
    itens, poses, chaves, total = armas(), [], {}, 0
    for i, it in itens.items():
        it['id'] = it.get('id', i)
        d = arma(it, poses, chaves)
        open(GOLPES + i + '.bin', 'wb').write(d)
        total += len(d)
    for n in NOMES:
        folha(n, itens['punho']).save(FOLHAS + n + '.png', optimize=True)
        d = heroi(n, poses)
        open(GOLPES + 'heroi_' + n + '.bin', 'wb').write(d)
        total += len(d)
    copia(itens['punho']).save(FOLHAS + 'summoner_olhos.png', optimize=True)
    print(len(itens), 'armas,', len(NOMES), 'heróis,', len(poses), 'poses,', total >> 10, 'KB')


if __name__ == '__main__':
    main()
