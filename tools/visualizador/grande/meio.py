#!/usr/bin/env python3
"""Limpa a folha do meio-termo que voltou do Gemini (6x4 quadros de 40x40, pixel de 5,2 pontos, fundo rosa).
Uso: python3 tools/visualizador/grande/meio.py IMAGEM.jpg SAIDA.png"""
import sys

import numpy as np
from PIL import Image

W, H = 240, 160


def main(ent, sai):
    a = np.asarray(Image.open(ent).convert('RGB')).astype(int)
    px, py = a.shape[1] / W, a.shape[0] / H
    f = np.zeros((H, W, 4), int)
    for y in range(H):
        for x in range(W):
            # só o miolo do pixel: a borda vem misturada com o vizinho
            b = a[int(y * py + 1.4):int((y + 1) * py - .6), int(x * px + 1.4):int((x + 1) * px - .6)].reshape(-1, 3)
            c = np.median(b, axis=0)
            if min(c[0], c[2]) - c[1] > 90:
                continue
            f[y, x] = (*c, 255)
    # contorno manchado de rosa vira contorno escuro
    s = (f[..., 3] > 0) & (np.minimum(f[..., 0], f[..., 2]) - f[..., 1] > 30)
    fita = s & (f[..., 0] - f[..., 2] > 45) & (f[..., 0] > 140)                       # pontas da faixa: vermelho, não contorno
    sapato = s & ~fita & (f[..., :3].max(2) < 125) & (np.arange(H)[:, None] % 40 > 33)               # o roxo escuro do sapato fica
    f[s & ~sapato, :3] = (46, 20, 38)
    f[fita, :3] = (184, 48, 56)
    im = Image.fromarray(f[..., :3].astype('uint8'))
    v = np.asarray(im)[f[..., 3] > 0][None]                       # paleta só com as cores do boneco
    pal = Image.fromarray(v).quantize(28, Image.MEDIANCUT, dither=0)
    p = np.asarray(im.quantize(palette=pal, dither=0).convert('RGB')).copy()
    p[f[..., 3] == 0] = 0
    Image.fromarray(np.dstack([p, f[..., 3]]).astype('uint8')).save(sai)


if __name__ == '__main__':
    main(*sys.argv[1:3])
