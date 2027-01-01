#!/usr/bin/env python3
"""Veste o Lutador em meio-termo com as 8 armaduras do jogo, nas 30 poses.
Uso: python3 tools/visualizador/grande/armaduras.py lutador_meio.png SAIDA.png (240x1600: um bloco de 30 poses por armadura, na ordem do jogo).
Cada pose diz onde ficam o peito e os ombros; o resto sai das cores do desenho: túnica, faixas das mãos, calça e botas."""
import sys
from math import hypot

from PIL import Image

T = 40
NOMES = ['Sem armadura', 'Tecido', 'Couro', 'Malha', 'Escamas', 'Placas', 'Do herói', 'Dourada']
h = lambda c: tuple(int(c[i:i + 2], 16) for i in (0, 2, 4)) + (255,)
K = h('2e1426')
# luz, claro, médio, sombra, escuro
CORES = [[h(c) for c in l.split()] for l in (
    'fff8ec ece2d0 cbbda6 a08f7c 6c5e54', 'ff9c50 f0742e d05a30 b0342c 6c2030', 'd09a60 a8723c 80522c 5c3820 3a2214', 'e4eaf0 b0bac6 8490a0 5c6878 3a4250',
    'f0eca0 c0c46a 909848 667038 404626', 'ffffff d4dee8 a0b0c0 6c7c90 465064', 'ff7a58 e03030 b02028 821820 500e1a', 'fff6b0 fcd048 dc9c28 a86a1c 683a14')]
OURO = [h(c) for c in 'fff0a0 f8c840 c88424'.split()]
# peito: x0, y0, x1, y1; ombro de trás; ombro da frente; quanto a cabeça passa do peito para a frente
POSES = [((15, 16, 23, 23), (13, 17), (25, 17), 1), ((15, 17, 24, 23), (13, 18), (26, 18), 0), ((16, 16, 24, 23), (14, 17), (26, 17), 1), ((15, 17, 23, 23), (13, 18), (25, 18), 1),
         ((15, 17, 23, 23), (13, 18), (25, 19), 1), ((15, 17, 23, 24), (14, 18), None, 1), ((15, 17, 23, 24), (13, 18), (25, 18), 1), ((15, 17, 24, 24), (13, 18), (26, 18), 1),
         ((15, 17, 23, 24), None, (24, 18), 3), ((16, 18, 24, 24), (16, 17), (26, 17), 1), ((15, 17, 23, 23), (13, 18), (25, 17), 1), ((14, 20, 23, 27), (14, 21), (25, 23), 2),
         ((15, 16, 24, 22), (13, 17), (26, 18), 0), ((14, 16, 22, 23), (12, 17), (24, 18), 1), ((14, 16, 22, 23), (12, 17), (24, 18), 1), ((14, 15, 21, 24), (12, 18), None, 0),
         ((16, 19, 24, 25), (14, 20), (26, 20), 1), ((19, 17, 25, 24), (17, 18), (27, 20), 4), ((17, 17, 27, 24), (19, 18), None, 2), ((18, 17, 23, 24), (16, 18), (22, 18), 6),
         ((17, 17, 27, 24), (19, 18), None, 2), ((14, 16, 22, 23), (12, 18), (24, 18), 0), ((15, 17, 23, 23), (13, 18), (25, 17), 1), ((15, 17, 23, 24), (13, 18), (25, 18), 1),
         ((15, 18, 23, 25), (13, 19), (25, 19), 1), ((16, 17, 20, 23), (14, 18), None, 4), ((16, 17, 20, 23), (14, 18), None, 4), ((15, 18, 24, 24), (13, 19), (26, 19), 0), None, None]

# ombreiras: níveis de cor, 'o' ouro claro, 'O' ouro, 'x' contorno
OMBRO = {2: ['.xxxx.', 'x0011x', 'x1o12x', 'x3333x', '.xxxx.'], 3: ['.xxxx.', 'x0210x', 'x2121x', 'x1212x', 'x2323x', '.x.x..'], 4: ['.xxxxx.', 'x00112x', 'x11223x', 'x02132x', 'x23233x', '.x.x.x.'],
         5: ['..xxxx..', '.x00011x', 'x0001122x', 'xoooOOOx', 'x1122233x', '.xxxxxx.'], 6: ['.xxxxx.', 'xooOOOx', 'x01112x', 'xo1o1Ox', 'x22233x', '.xxxxx.'],
         7: ['.x......', 'x0xxxx..', 'x000011x', '.x001122x', 'x3333333x', 'x0011223x', '.xxxxxxx.']}


def tipo(p):
    r, g, b, a = map(int, p)
    if not a:
        return ''
    if max(r, g, b) - min(r, g, b) < 36 and r > 90:
        return 'calca'
    if r > 205 and g > 185 and b > 150 or (abs(r - 192) < 14 and abs(g - 152) < 16 and b > 120):
        return 'faixa'
    if r > 190 and 75 < g < 140 and b < 75:
        return 'tunica'
    if r > 130 and g < 100 and b < 75:
        return 'tunica'
    if r > 190 and g > 100:
        return 'pele'
    if r > 80 and g < 62 and b < 75:
        return 'vinco'
    return 'bota' if (r, g, b) in ((66, 32, 60), (108, 80, 90)) else 'escuro'


def tecido(n, i, j, larg, base):
    """cor de um ponto do peito ou da saia: i, j contam do canto; a luz vem de trás, pela esquerda"""
    c = CORES[n]
    luz = 0 if i == 1 else 1 if i < larg * .55 else 2 if i < larg - 1 else 3
    if base == 4:
        return c[4]
    if n == 2:
        if j % 4 == 3:
            return c[3]
        return c[min(4, luz + (1 if (i + 2 * j) % 7 == 0 else 0))]
    if n == 3:
        return c[min(4, luz + (0 if (i + j) % 2 else 2 if luz else 1))]
    if n == 4:
        return c[min(4, luz + (2 if j % 2 else (i + j // 2) % 2))]
    if n in (5, 7):
        return c[min(4, luz + (2 if j % 3 == 2 else 0))]
    return c[base]


def veste(im, n, pose):
    o = im.copy()
    if pose is None:
        return o
    (x0, y0, x1, y1), tras, frente, cab = pose
    c, larg = CORES[n], x1 - x0 + 1
    meio = (x0 + x1 + 1) // 2
    G = [[tipo(im.getpixel((x, y))) for x in range(T)] for y in range(T)]
    dura = n in (2, 3, 4, 5, 7)
    hx, hy = meio, y1 + 2
    lendo, chute = x1 - x0 == 4, im.getpixel((min(x1 + 3, 39), 20))[3] and pose in POSES[12:16]
    testa = next((y for y in range(4, y0) if sum(G[y][x] in ('tunica', 'vinco') for x in range(x0, x1 + cab + 1)) >= 4), 0)
    for y in range(T):
        for x in range(T):
            t = G[y][x]
            if not t:
                continue
            p = im.getpixel((x, y))
            cabeca = y < y0 and x <= x1 + cab
            cor = None
            if t in ('tunica', 'vinco') and x0 - 2 <= x <= x1 + 2 and y >= y0 and y <= y1 + 5:
                soma = sum(p[:3])
                base = 4 if t == 'vinco' else 1 if soma > 370 else 2 if soma > 315 else 3
                if base == 1 and x <= x0 + 2 and y < y1:
                    base = 0
                if x0 <= x <= x1 or y > y1:
                    cor = tecido(n, x - x0, y - y0, larg, base)
            elif t == 'pele' and dura and y0 < y <= y1 and x0 < x < x1:
                ao_lado = lambda d: any(G[y][x + d * k] in ('tunica', 'vinco') for k in (1, 2, 3))
                if ao_lado(1) and ao_lado(-1):
                    cor = tecido(n, x - x0, y - y0, larg, 1)
            elif t in ('pele', 'escuro') and p[0] > 100 and n != 1 and y1 + 1 < y < y1 + 6 and x0 < x <= x1:
                cor = tecido(n, x - x0, y - y0, larg, 2)
            elif t == 'faixa' and n >= 2 and not cabeca and not (lendo and x > 20) and (x < x0 + 4 or x > x1 or cab in (2, 6)):
                claro = sum(p[:3]) > 540
                cor = c[(0 if (x + y) % 3 == 0 else 1) if claro else 3]
                if n == 6:
                    cor = OURO[1 if claro else 2] if (x + y) % 3 == 0 else c[1 if claro else 3]
            elif t in ('calca', 'bota') and (y > y1 or t == 'calca' and x > x1 + 1 and chute):
                d, tom = hypot(x - hx, (y - hy) * 1.1), {200: 0, 168: 1, 136: 2, 108: 3}.get(p[0], 1)
                if t == 'bota':
                    if n >= 2:
                        cor = c[2 if p[0] > 90 else 4] if n not in (5, 7) else c[1 if p[0] > 90 else 3]
                elif dura and n != 2 and d < 5.6:
                    cor = tecido(n, x - x0 + 1, y - y0, larg + 2, min(3, tom + 1))
                elif n == 2 and 6.2 < d < 8.2:
                    cor = c[min(4, tom + 1)]
                elif n in (5, 7, 6) and d >= 6.4:
                    if n != 6:
                        brilho = tom == 0 and G[y][x - 1] == 'calca' and im.getpixel((x - 1, y)) != p
                        cor = OURO[min(2, tom)] if d < 7.4 and n == 5 else c[min(4, tom + (2 if d < 7.4 else 0 if brilho else 1))]
                    elif d > 9:
                        cor = OURO[1] if d < 10 else c[min(4, tom + 1)]
                elif n in (3, 4) and d >= 8.6:
                    cor = c[min(4, tom + 1)] if d > 9.6 else c[4]
                elif n == 0:
                    cor = None
            elif t in ('tunica', 'vinco') and n in (4, 5, 6, 7) and cabeca and testa <= y <= testa + 1 and x > x0 + (cab if cab > 1 else 0) + 2:
                cor = (OURO if n == 6 else c)[0 if x < x1 - 2 else 1]
            if cor:
                o.putpixel((x, y), cor)
    # cinto e fivela
    for y in range(y1 + 1, y1 + 4):
        for x in range(x0, x1 + 1):
            if G[y][x] == 'escuro' and n in (2, 7):
                o.putpixel((x, y), h('4a2c1a' if n == 2 else '8a1c2c') if y < y1 + 3 else o.getpixel((x, y)))
    if n >= 2 and G[y1 + 2][meio]:
        for dx, dy, k in ((0, 1, 0), (1, 1, 1), (0, 2, 1), (1, 2, 2)):
            o.putpixel((meio + dx, y1 + dy), OURO[k])
    # frente da armadura: cadarço do couro, friso do herói, pedra das placas
    livre = lambda x, y: G[y][x] in ('tunica', 'pele') and o.getpixel((x, y)) != im.getpixel((x, y))
    if n == 2:
        for y in range(y0 + 1, y1):
            for x in (meio - 1, meio + 1):
                if livre(x, y) and (y - y0) % 2:
                    o.putpixel((x, y), h('f0dcae'))
            if livre(meio, y):
                o.putpixel((meio, y), c[4])
    if n == 6:
        for y in range(y0, y1 + 1):
            for x in (x0 + 1, x1 - 1):
                if livre(x, y):
                    o.putpixel((x, y), OURO[1 if x < meio else 2])
    if n in (5, 7) and livre(meio, y0 + 3):
        for dx, dy, k in ((0, 2, '7ad0ff'), (0, 3, '3078d0'), (1, 2, '3078d0'), (1, 3, '20489c')):
            if livre(meio + dx, y0 + dy):
                o.putpixel((meio + dx, y0 + dy), h(k if n == 5 else {'7ad0ff': 'ff9a7a', '3078d0': 'd82c38', '20489c': '8a1424'}[k]))
    # ombreiras por cima de tudo, menos do rosto
    if n in OMBRO:
        for q, lado in ((frente, 1), (tras, 0)):
            if not q:
                continue
            m = OMBRO[n]
            larg_m = max(map(len, m))
            for j, l in enumerate(m):
                l = l.ljust(larg_m, '.')
                for i, k in enumerate(l[::-1] if lado else l):
                    x, y = q[0] - larg_m // 2 + i, q[1] - len(m) // 2 + j
                    if k == '.' or not 0 <= x < T or (y < y0 - 1 and x0 <= x <= x1 + cab) or (y < y0 + 2 and x0 + 2 <= x <= x1 - 2 + (cab > 1) * 3 and G[y][x] == 'pele' and cab != 6):
                        continue
                    o.putpixel((x, y), K if k == 'x' else OURO[0 if k == 'o' else 1 + lado] if k in 'oO' else c[min(4, int(k) + lado)])
    return o


def main(ent, sai):
    f = Image.open(ent).convert('RGBA')
    o = Image.new('RGBA', (6 * T, 5 * T * len(NOMES)))
    for n in range(len(NOMES)):
        for i in range(30):
            x, y = i % 6 * T, i // 6 * T
            o.paste(veste(f.crop((x, y, x + T, y + T)), n, POSES[i]), (x, y + n * 5 * T))
    o.save(sai)


if __name__ == '__main__':
    main(*sys.argv[1:3])
