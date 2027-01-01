#!/usr/bin/env python3
"""Completa a folha do Lutador em meio-termo: aos 24 quadros do Gemini junta os que faltavam para o jogo (linhas 5 e 6),
desenhados aqui com os pedaços e as cores dela. Uso: python3 tools/visualizador/grande/completa.py ENTRADA.png SAIDA.png
24-29 corrida (apoio, impulso, cada perna) e respirar; 30-35 ler, mexer, cair, caído de costas, pular. Ver grande.js."""
import sys

import numpy as np
from PIL import Image

T = 40
C = {k: tuple(int(v[i:i + 2], 16) for i in (0, 2, 4)) + (255,) for k, v in dict(
    K='2e1426', W='c8bcb8', g='a89490', G='88747a', m='98787f', M='6c505a', s='42203c', S='ffb98c', d='d07850', e='a44c3c',
    w='f0d8b8', v='d8c0a8', P='f4e6c0', p='d8c094', l='8a6a48').items()}


def sobre(im, linhas, x0, y0):
    for y, l in enumerate(linhas):
        for x, c in enumerate(l):
            if c == '_':
                im.putpixel((x0 + x, y0 + y), (0, 0, 0, 0))
            elif c != '.':
                im.putpixel((x0 + x, y0 + y), C[c])


def limpa(im, x0, y0, x1, y1):
    im.paste((0, 0, 0, 0), (x0, y0, x1, y1))


PERNAS = {
    'apoioA': ['.........KgWWWgK', '........KMGWWWWgK', '....KKKKMMGWWWWgK', '...KmmmmmMKGWWWgK', '..KmmMMMKK.KGWWgK', '.KKmMKKK....KgWWK',
               '.KKKK.......KgWWK', '.KKK.......KGWWK', '...........KssssKK', '...........KsssssK'],
    'impulsoA': ['........KgWWMmmK', '........KgWWGMmmmKK', '.......KgWWgKMmmmmmK', '.......KgWWK.KMmmmmK', '......KgWWK...KKMmmK', '.....KgWWK......KmmK',
                 '....KGWgK.......KmMK', '...KGWgK.......KssssK', '...KssK.........KKKK', '..KssK'],
    'apoioB': ['.........KgWWmmK', '........KgWWWGmmK', '....KKKKgWWWgGmmK', '...KgWWWWWWgKMmmK', '..KgWWWggKK.KMmmK', '.KKgWKKK....KMmmK',
               '.KKKK.......KMmmK', '.KKK.......KMmmK', '...........KssssKK', '...........KsssssK'],
    'impulsoB': ['........KMmWWWgK', '........KMmGWWWWKK', '.......KMmMKGWWWWWK', '.......KMmK.KGWWWWK', '......KMmK...KKGWWK', '.....KMmK......KWWK',
                 '....KMmK.......KWgK', '...KMmK.......KssssK', '...KssK........KKKK', '..KssK'],
    'pulo': ['........KMmWWWgK', '.......KMmGWWWWWKK', '......KMmmKGWWWWWWK', '......KMmK.KKgWWWWK', '.....KMmmK...KgWWK', '.....KMmK...KgWWK',
             '....KssK....KssK', '....KsK.....KsssK', '............KKKK', ''],
}


def main(ent, sai):
    f = Image.open(ent).convert('RGBA')
    q = lambda i: f.crop((i % 6 * T, i // 6 * T, i % 6 * T + T, i // 6 * T + T))
    novos = []

    def corre(tronco, pernas, sobe, meio=False):
        t = q(tronco)
        limpa(t, 0, 27, T, T)
        if meio:
            # braços no meio do balanço: dobrados junto do corpo
            limpa(t, 28, 17, T, 27)
            limpa(t, 0, 16, 17, 25)
            sobre(t, ['.KKKK....', 'KSSSde...', 'KSSSSe...', 'KdSSSe...', 'KdSSSdeeK', '.KdSSSwwwK', '..KddSwwvK', '....KKKKK.'], 17, 17)
        o = Image.new('RGBA', (T, T))
        o.alpha_composite(t.crop((0, 0, T, T - 1)) if sobe > 0 else t, (0, max(0, sobe)))
        if sobe < 0:
            o = Image.new('RGBA', (T, T))
            o.paste(t.crop((0, 1, T, T)), (0, 0))
        if sobe < 0:
            sobre(o, PERNAS[pernas][:1], 8, 26)                  # o quadril acompanha o corpo que subiu
        sobre(o, PERNAS[pernas], 8, 27)
        return o
    novos += [corre(18, 'apoioA', 1, True), corre(19, 'impulsoA', -1), corre(18, 'apoioB', 1, True), corre(18, 'impulsoB', -1)]
    # respirar: o peito e a cabeça descem um ponto; depois as pontas da faixa balançam
    g = q(0)
    a = g.copy()
    a.paste(g.crop((0, 0, T, 24)), (0, 1))
    b = g.copy()
    fita = g.crop((0, 9, 15, 17))
    limpa(b, 0, 9, 15, 17)
    b.alpha_composite(fita, (0, 8))
    novos += [a, b]
    # ler: de pé, pergaminho nas duas mãos
    for aberto in (0, 1):
        r = q(2)
        limpa(r, 0, 18, 16, 30)
        limpa(r, 25, 18, T, 29)
        sobre(r, ['KGK'], 14, 29)
        cab = r.crop((0, 0, T, 17))
        limpa(r, 0, 0, T, 17)
        r.alpha_composite(cab, (0, 1))
        sobre(r, ['.KSSK', 'KSSSK', 'KSSdK', 'KSSK.', 'KdSSKKKK', '.KSSSwwSSK', '..KdSwvdSK', '...KKKKKK'], 12, 17)
        sobre(r, ['KKKKKKKKK', 'KPPPPPPpK', 'KPllPllpK', 'KPPPPPPpK', 'KPlllPlpK', 'KPPPPPPpK', 'KKKKKKKKK'] if aberto else ['KKKK', 'KPpK', 'KPpK', 'KPpK', 'KPpK', 'KPpK', 'KKKK'], 21, 18 if aberto else 18)
        sobre(r, ['KSSK', 'KdSK'], 19, 22)
        novos.append(r)
    # mexer no chão: ajoelhado, o corpo desce e a mão da frente vai ao chão
    k = q(21)
    n = k.copy()
    n.paste(k.crop((0, 0, T, 29)), (0, 1))
    novos.append(n)
    # cair: o corpo do golpe levado vai para trás
    h = q(20).rotate(38, Image.NEAREST, center=(20, 30), translate=(4, 1))
    a = np.array(h)
    novos.append(Image.fromarray(a))
    # caído de costas: cabeça para trás, do lado em que ele cai
    novos.append(q(22).transpose(Image.FLIP_LEFT_RIGHT))
    novos.append(corre(18, 'pulo', -1, True))
    o = Image.new('RGBA', (6 * T, 6 * T))
    o.paste(f, (0, 0))
    for i, im in enumerate(novos):
        o.paste(im, (i % 6 * T, (4 + i // 6) * T))
    o.save(sai)


if __name__ == '__main__':
    main(*sys.argv[1:3])
