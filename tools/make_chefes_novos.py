"""Chefes novos da região 5, feitos de figuras do próprio jogo recoloridas:
Rasgador Ancestral (ripper.png, azul do abismo), Olho do Vazio (eye.png, violeta) e
Protótipo DM-X (dm200.png, linha do DM-201, aço claro com luzes ciano)."""
import colorsys
from PIL import Image

D = 'core/src/main/assets/sprites/chars/'


def recolor(path, out, fn, box=None):
    im = Image.open(D + path).convert('RGBA')
    if box:
        im = im.crop(box)
    px = im.load()
    for y in range(im.height):
        for x in range(im.width):
            r, g, b, a = px[x, y]
            if a == 0:
                continue
            h, l, s = colorsys.rgb_to_hls(r / 255, g / 255, b / 255)
            px[x, y] = tuple(int(v * 255) for v in colorsys.hls_to_rgb(*fn(h, l, s))) + (a,)
    im.save(D + out)


def abyss(h, l, s):
    if s > 0.25:  # vermelhos -> azul profundo
        return ((h + 0.6) % 1.0, l * 0.9, s)
    return (h, l * 0.85, s)


def void(h, l, s):
    if s > 0.2:
        return ((h + 0.75) % 1.0, l, s * 0.9)
    return (0.78, l * 0.9, max(s, 0.15))


def steel(h, l, s):
    if s > 0.35 and l > 0.45:  # luzes -> ciano
        return (0.5, l, s)
    return (0.6, min(1, l * 1.15), s * 0.3)


recolor('ripper.png', 'james_boss_rasgador.png', abyss)
recolor('eye.png', 'james_boss_olho.png', void)
recolor('dm200.png', 'james_boss_prototipo.png', steel, (0, 18, 256, 36))
