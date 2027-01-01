#!/usr/bin/env python3
"""Folha do Lutador em meio-termo: escolhe as poses do Gemini, redesenha as pernas e junta o que faltava para o jogo.
Uso: python3 tools/visualizador/grande/completa.py meio_gemini.png SAIDA.png (30 poses, 6 por linha; nomes em grande.js).
Ficaram de fora, a pedido do James (1/1): mão no chão, caído deitado, voadora e pulo. Quem morre vira a caveirinha."""
import sys

from PIL import Image

T = 40
C = {k: tuple(int(v[i:i + 2], 16) for i in (0, 2, 4)) + (255,) for k, v in dict(
    K='2e1426', W='c8bcb8', g='a89490', m='88747a', M='6c505a', B='42203c', b='6c505a', S='ffb98c', d='d07850', e='a44c3c',
    w='f0d8b8', v='d8c0a8', P='f4e6c0', p='d8c094', l='8a6a48', O='f4f0ec', o='c4bcc0', q='948a94', R='c82c30', r='8c1c2c').items()}

# pernas desenhadas a partir da coluna 9; as de pé e as de luta começam na linha 28, as da corrida na 27
LUTA = ['.....KWWWgKKKKKgWWWK....', '....KWWWWgK...KgWWWWK...', '...KWWWWgK.....KgWWWWK..', '...KWWWgmK......KgWWWK..', '...KgWWmK.......KgWWWK..',
        '...KgWgmK........KgWgK..', '...KKggKK........KKggK..', '...KbBBBK.........KbBBK.', '...KBBBBBK........KBBBBK']
AVANCO = ['.....KWWWgKKKKgWWWK.....', '....KWWWWgK..KgWWWWK....', '...KgWWWgK....KgWWWWK...', '..KgWWWgK......KgWWWK...', '.KmgWWgK.......KgWWgK...',
          '.KmgggK........KgWWgK...', 'KKmmKK.........KKggKK...', 'KbBBBK.........KbBBBK...', 'KBBBBBK........KBBBBBK..']
DE_PE = ['......KWWWgKKgWWK.......', '......KWWWgKKgWWWK......', '......KWWgK..KgWWK......', '.....KWWWgK..KgWWK......', '.....KWWgmK..KgWWK......',
         '.....KgWgK...KgWgK......', '.....KgggK...KgggK......', '.....KbBBBK..KbBBBK.....', '.....KBBBBBK.KBBBBBK....']
PASSA_A = ['......KgWWWgKmmK........', '......KWWWWgKmmmKK......', '......KWWWWgKmmmmmK.....', '......KWWWgKKKmmmmK.....', '......KgWWgK.KMmmK......',
           '......KgWWK..KMmK.......', '.....KgWWgK.KMmK........', '.....KKggKK.KBbBK.......', '.....KbBBBK..KKKK.......', '.....KBBBBBK............']
PASSA_B = ['......KmmKgWWWgK........', '......KmmKWWWWWgK.......', '......KmmMKWWWWWgK......', '......KmmMKKgWWWWK......', '......KMmmK.KgWWgK......',
           '......KMmmK.KgWgK.......', '.....KMmmK.KgWgK........', '.....KKmMK.KBbBBK.......', '.....KbBBBK.KKKK........', '.....KBBBBBK............']
CANELA = ['KgWWgK', 'KgWgK.', '.KggK.', '.KggK.', '.KbBBK', '.KBBBK']
APOIO = ['KWWWgK', 'KWWWgK', 'KWWWgK', 'KWWgK.', 'KWWgK.', 'KgWgK.', 'KgggK.', 'KbBBBK', 'KBBBBBK']
AGACHADO = ['..KKWWWgKK.KKWWWgK', '.KWWWWWWgKKgWWWWWgK', '.KWWWWWgK..KKgWWWWK', 'KKgWWWgK.....KgWWWK', 'KBKggggK.....KgWWgK', 'KbBKKKKK.....KbBBBK', 'KBBBK........KBBBBBK']
# coluna da perna de apoio nas poses com a outra no ar
COLUNA = {10: 13, 12: 14, 13: 14, 14: 14, 15: 17, 20: 18}
BRACO = ['.KKKK....', 'KSSSde...', 'KSSSSe...', 'KdSSSe...', 'KdSSSdeeK', '.KdSSSwwwK', '..KddSwwvK', '....KKKKK.']
CAVEIRA = ['....KKKKKKKK....', '..KKOOOOOOOoKK..', '.KOOOOOOOOOOooK.', 'KRRRRRRRRRRRRRrK', 'KRRRRRRRRRRRrrrK', 'KoOOOOOOOOOOOOoK', 'KoOOOKKKOOOKKKoK',
           'KqoOOKKKOOOKKKoK', 'KqoOOOKKOKOOKKqK', '.KqoOOOOKKOOOoK.', '..KKqoOOOOOOqK..', '...KOKOKOKOKqK..', '...KoKoKoKoKK...', '....KKKKKKKK....']
RABO = (['.KK..', 'KRRKK', '.KRRR', 'KRKKr', 'KK...'], ['..KK.', '.KRRK', 'KRKRR', 'KRKKr', '.K...'])

# quadro do Gemini, pernas
POSES = [(0, LUTA), (1, DE_PE), (2, DE_PE), (3, AVANCO), (4, LUTA), (5, LUTA), (6, LUTA), (7, AVANCO), (8, AVANCO), (9, AVANCO), (10, CANELA), (11, None),
         (12, CANELA), (13, CANELA), (14, None), (15, None), (17, AVANCO), (18, None), (18, PASSA_A), (19, None), (18, PASSA_B), (20, None), (23, DE_PE)]


def sobre(im, linhas, x0, y0):
    for y, l in enumerate(linhas):
        for x, c in enumerate(l):
            if c != '.':
                im.putpixel((x0 + x, y0 + y), C[c])


def limpa(im, x0, y0, x1, y1):
    im.paste((0, 0, 0, 0), (x0, y0, x1, y1))


def assenta(im):
    """calça em três tons e botas lisas, sem as manchas da imagem do Gemini"""
    for y in range(24, T):
        for x in range(T):
            r, g, b, a = im.getpixel((x, y))
            if not a:
                continue
            if max(r, g, b) - min(r, g, b) < 36 and r > 90:
                im.putpixel((x, y), C['W' if r > 180 else 'g' if r > 142 else 'm'])
            elif y > 32 and r < 125 and g < 90:
                im.putpixel((x, y), C['b' if r > 95 else 'B' if r > 55 else 'K'])


def main(ent, sai):
    f = Image.open(ent).convert('RGBA')
    q = lambda i: f.crop((i % 6 * T, i // 6 * T, i % 6 * T + T, i // 6 * T + T))

    def pose(i, pernas, desce=0):
        t = q(i)
        if pernas in (PASSA_A, PASSA_B):
            limpa(t, 0, 27, T, T)
            limpa(t, 28, 17, T, 27)
            limpa(t, 0, 16, 17, 25)
            sobre(t, BRACO, 17, 17)
            sobre(t, pernas, 9, 27)
            return t
        if pernas not in (None, CANELA):
            o = Image.new('RGBA', (T, T))
            sobre(o, pernas, 9, 28)
            limpa(t, 0, 28, T, T)
            o.alpha_composite(t.crop((0, 0, T, T - desce)), (0, desce))
            return o
        if pernas is CANELA:
            x, y = {10: (21, 30), 12: (23, 27), 13: (22, 27)}[i]
            limpa(t, x, y + 1, T, T)
            sobre(t, pernas, x, y)
        if i in COLUNA:
            x = COLUNA[i]
            limpa(t, 0, 28, x + 7, T)
            sobre(t, APOIO, x, 28)
        if i == 11:
            limpa(t, 0, 31, T, T)
            sobre(t, AGACHADO, 9, 30)
        assenta(t)
        return t

    def ler(aberto):
        r = q(2)
        limpa(r, 0, 18, 16, 30)
        limpa(r, 25, 18, T, 29)
        cab = r.crop((0, 0, T, 17))
        limpa(r, 0, 0, T, 17)
        limpa(r, 0, 28, T, T)
        r.alpha_composite(cab, (0, 1))
        sobre(r, ['.KSSK', 'KSSSK', 'KSSdK', 'KSSK.', 'KdSSKKKK', '.KSSSwwSSK', '..KdSwvdSK', '...KKKKKK'], 12, 17)
        sobre(r, ['KKKKKKKKK', 'KPPPPPPpK', 'KPllPllpK', 'KPPPPPPpK', 'KPlllPlpK', 'KPPPPPPpK', 'KKKKKKKKK'] if aberto else ['KKKK'] + ['KPpK'] * 5 + ['KKKK'], 21, 18)
        sobre(r, ['KSSK', 'KdSK'], 19, 22)
        o = Image.new('RGBA', (T, T))
        sobre(o, DE_PE, 9, 28)
        o.alpha_composite(r)
        return o

    def caveira(n):
        o = Image.new('RGBA', (T, T))
        sobre(o, RABO[n], 8, 25)
        sobre(o, CAVEIRA, 12, 23)
        return o
    todas = [pose(i, p) for i, p in POSES] + [pose(0, LUTA, 1), pose(0, LUTA, 2), ler(0), ler(1), pose(1, DE_PE, 1), caveira(1), caveira(0)]
    o = Image.new('RGBA', (6 * T, 5 * T))
    for i, im in enumerate(todas):
        o.paste(im, (i % 6 * T, i // 6 * T))
    o.save(sai)


if __name__ == '__main__':
    main(*sys.argv[1:3])
