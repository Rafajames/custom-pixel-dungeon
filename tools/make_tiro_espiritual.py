#!/usr/bin/env python3
"""Recorta a flecha, o impacto e a explosão da arte do Gemini que o James trouxe (23/12) e monta
sprites/james_tiro_espiritual.png: 6 quadros lado a lado, 2 pontos da imagem para cada pixel do jogo.
Uso: python3 tools/make_tiro_espiritual.py <imagem do Gemini 1344x756>"""
import sys
from PIL import Image

W, H, ZOOM = 64, 48, 3.5
# (x0, y0, x1, y1, x que vira a ponta da flecha ou o centro do estouro, y do meio)
FRAMES = [
    (58, 430, 198, 478, 189, 453),      # flecha base
    (268, 430, 426, 478, 417, 453),     # voo inicial
    (460, 412, 664, 494, 655, 453),     # velocidade máxima
    (708, 396, 864, 510, 813, 453),     # impacto
    (918, 384, 1080, 515, 999, 453),    # explosão espiritual
    (1150, 392, 1280, 512, 1215, 453),  # dissipação
]
TIP = 60  # coluna da ponta nos três primeiros quadros; os outros ficam no centro


def unblend(im):
    """tira o fundo escuro: quanto mais claro que o fundo, mais opaco"""
    out = Image.new('RGBA', im.size)
    w, h = im.size
    edge = sorted(im.getpixel((x, y)) for x in range(0, w, 3) for y in (0, 1, h - 2, h - 1))
    bg = edge[len(edge) // 2]
    for y in range(h):
        for x in range(w):
            p = im.getpixel((x, y))
            a = max(max(0, p[i] - bg[i]) / (255 - bg[i]) for i in range(3))
            if a < 0.09:
                continue
            a = min(1, a * 1.15)
            out.putpixel((x, y), tuple(max(0, min(255, round((p[i] - bg[i] * (1 - a)) / a))) for i in range(3)) + (round(a * 255),))
    return out


def main(src, dst):
    g = Image.open(src).convert('RGB')
    sheet = Image.new('RGBA', (W * len(FRAMES), H))
    for k, (x0, y0, x1, y1, ax, ay) in enumerate(FRAMES):
        cut = unblend(g.crop((x0, y0, x1, y1)))
        # média com a transparência junto (senão a borda escurece)
        small = cut.convert('RGBa').resize((round(cut.width / ZOOM), round(cut.height / ZOOM)), Image.BOX).convert('RGBA')
        px = (TIP if k < 3 else W // 2) - round((ax - x0) / ZOOM)
        sheet.alpha_composite(small, (k * W + max(0, px), H // 2 - round((ay - y0) / ZOOM)))
    sheet.save(dst)
    icons()


def icons():
    """ícones do poder: a flecha em diagonal, 16x16 (botão e janela) e 7x7 (barra de efeitos)"""
    base = 'core/src/main/assets/interfaces/'
    keys = {'W': (244, 255, 253, 255), 'P': (180, 255, 246, 255), 'C': (98, 234, 226, 255), 'S': (53, 180, 184, 255), 'D': (21, 85, 96, 255)}
    big = ['................', '..........DDDDD.', '.........DPPWWD.', '..........DPWWD.', '.........DWWWPD.', '........DWWDPPD.',
           '.......DWWD.DPD.', '......DPPD...D..', '..D..DPPD.......', '.DCDDPPD........', '.DCCPPD.........', '.DSCCCDD........',
           '..DSCCCCD.......', '.DSDSSSD........', '..D.DDD.........', '................']
    small = ['...CPWW', '....PWW', '...PWPP', 'C.PW..C', 'CCW....', 'SCC....', '.SSC...']
    for name, rows in (('large_buffs/', big), ('hero_icons/', big), ('buffs/', small)):
        im = Image.new('RGBA', (len(rows[0]), len(rows)))
        for y, r in enumerate(rows):
            for x, c in enumerate(r):
                if c in keys:
                    im.putpixel((x, y), keys[c])
        im.save(base + name + 'james_spirit_shot.png')


if __name__ == '__main__':
    main(sys.argv[1], sys.argv[2] if len(sys.argv) > 2 else 'core/src/main/assets/sprites/james_tiro_espiritual.png')
