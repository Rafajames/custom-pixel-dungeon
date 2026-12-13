"""Rainha Aranha: a folha da aranha do jogo (sprites/chars/spinner.png) recolorida em roxo escuro,
mais dois quadros de casulo (a aranha encolhida, em branco de seda)."""
import colorsys
from PIL import Image

src = Image.open('core/src/main/assets/sprites/chars/spinner.png').convert('RGBA')
out = Image.new('RGBA', (16 * 12, 16), (0, 0, 0, 0))


def recolor(im, fn):
    im = im.copy()
    px = im.load()
    for y in range(im.height):
        for x in range(im.width):
            r, g, b, a = px[x, y]
            if a == 0:
                continue
            px[x, y] = fn(r, g, b) + (a,)
    return im


def queen(r, g, b, web=False):
    h, l, s = colorsys.rgb_to_hls(r / 255, g / 255, b / 255)
    if web and l > 0.6 and s < 0.45:  # teia: fica branca
        return tuple(int(v * 255) for v in colorsys.hls_to_rgb(0.12, 0.85, 0.1))
    h = (h + 0.47) % 1.0  # verde -> roxo
    l = l * 0.75
    s = s * 0.65
    return tuple(int(v * 255) for v in colorsys.hls_to_rgb(h, l, s))


def silk(r, g, b):
    h, l, s = colorsys.rgb_to_hls(r / 255, g / 255, b / 255)
    v = 0.55 + 0.45 * l
    return tuple(int(c * 255) for c in colorsys.hls_to_rgb(0.12, v, 0.1))


for i in range(10):
    fn = (lambda r, g, b: queen(r, g, b, True)) if i >= 8 else queen
    out.paste(recolor(src.crop((i * 16, 0, i * 16 + 16, 16)), fn), (i * 16, 0))
for j, f in enumerate((7, 6)):
    out.paste(recolor(src.crop((f * 16, 0, f * 16 + 16, 16)), silk), ((10 + j) * 16, 0))
out.save('core/src/main/assets/sprites/chars/james_boss_aranha.png')
