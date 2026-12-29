#!/usr/bin/env python3
"""Recorta a folha grande que o James trouxe do Gemini (6x4 poses, fundo rosa) numa folha limpa de quadros 112x104.
Cada pixel do desenho tem 2x2 pontos na imagem. Uso: python3 tools/visualizador/grande/recorta.py IMAGEM.jpg SAIDA.png"""
import sys

import numpy as np
from PIL import Image

W, H, CHAO = 112, 104, 102          # quadro e a linha do chão nele
COL, LIN = 6, 4
# meio do quadril de cada pose na imagem original (é o ponto que fica no meio do quadro) e o chão de cada linha
QUADRIL = [102, 312, 517, 728, 932, 1136, 103, 301, 505, 718, 934, 1134, 101, 314, 508, 722, 912, 1130, 98, 306, 518, 738, 935, 1146]
PISO = [204, 410, 619, 828]


def main(ent, sai):
    a = np.asarray(Image.open(ent).convert('RGB')).astype(int)
    cw, ch = a.shape[1] / COL, a.shape[0] / LIN
    quadros = []
    for i in range(24):
        l = i // COL
        piso = PISO[l]
        melhor = None
        for fx in (0, 1):
            for fy in (0, 1):
                x0, y0 = QUADRIL[i] - W + fx, piso - 2 * CHAO + fy
                q = np.zeros((H * 2, W * 2, 3), int) + (255, 0, 255)
                ys, xs = np.mgrid[y0:y0 + H * 2, x0:x0 + W * 2]
                # só a casa desta pose: o resto é vizinho
                ok = (ys >= 0) & (ys < a.shape[0]) & (xs >= 0) & (xs < a.shape[1]) & (xs >= LIM[i][0]) & (xs < LIM[i][1]) & (ys >= l * ch - 2) & (ys < l * ch + ch)
                q[ok] = a[ys[ok], xs[ok]]
                b = q.reshape(H, 2, W, 2, 3).transpose(0, 2, 1, 3, 4).reshape(H, W, 4, 3)
                v = b.var(axis=2).sum()
                if melhor is None or v < melhor[0]:
                    melhor = (v, b)
        b = melhor[1]
        rosa = (np.minimum(b[..., 0], b[..., 2]) - b[..., 1] > 95)
        cheio = rosa.sum(2) < 2.5
        # média só dos pontos que não são fundo
        p = (~rosa)[..., None]
        c = (b * p).sum(2) / np.maximum(1, p.sum(2))
        # contorno contaminado de rosa: fica escuro neutro
        sujo = np.minimum(c[..., 0], c[..., 2]) - c[..., 1]
        s = (sujo > 28) & (c.max(2) > 60)
        borda = np.zeros_like(cheio)
        for dy, dx in ((0, 1), (0, -1), (1, 0), (-1, 0)):
            borda |= ~np.roll(cheio, (dy, dx), (0, 1))
        c[s & borda] = (42, 20, 32)
        quadros.append(np.dstack([c, cheio * 255]).astype('uint8'))
    f = np.zeros((H * LIN, W * COL, 4), 'uint8')
    for i, q in enumerate(quadros):
        f[i // COL * H:i // COL * H + H, i % COL * W:i % COL * W + W] = q
    # poucas cores, iguais em todas as poses
    im = Image.fromarray(f[..., :3]).quantize(48, Image.MEDIANCUT, dither=0)
    p = np.asarray(im.convert('RGB')).copy()
    p[f[..., 3] == 0] = 0
    Image.fromarray(np.dstack([p, f[..., 3]])).save(sai, optimize=True)


# de onde até onde vai cada pose na imagem (os golpes compridos passam da casa)
LIM = [(0, 205), (205, 410), (410, 625), (625, 830), (830, 1040), (1040, 1248), (0, 205), (205, 415), (415, 630), (630, 835), (835, 1030), (1030, 1248),
       (0, 205), (205, 400), (400, 620), (620, 827), (827, 1040), (1040, 1248), (0, 205), (205, 410), (410, 625), (625, 815), (815, 1055), (1055, 1248)]
if __name__ == '__main__':
    main(*sys.argv[1:3])
