"""Vento da Druida: recorta a folha que o James mandou (tools/sprites/vento_james.png, 23/12) no pixel original dela.

Cada quadrado da folha tem 5,78 pontos; vira 1 pixel do jogo, sem redesenhar nada. Saem 15 quadros de 48x52:
0 a 6 = o redemoinho crescendo até estourar; 7 a 14 = a onda se desfazendo. O pé do desenho fica na linha 48.
"""
from PIL import Image
import numpy as np

G = 5.78
W, H, FOOT = 48, 52, 48
UP = [(23, 193), (209, 375), (394, 598), (618, 820), (839, 1053), (1071, 1277), (1297, 1513)]
OUT = [(20, 200), (212, 372), (386, 575), (596, 792), (808, 975), (1005, 1125), (1195, 1315), (1380, 1480)]
src = np.asarray(Image.open('tools/sprites/vento_james.png').convert('RGB')).astype(int)


def phase(part, axis):
    d = (np.abs(np.diff(part, axis=axis)).sum(2) > 60).sum(1 - axis)
    n = np.arange(len(d)) + 1
    return (np.angle(np.exp(2j * np.pi * n / G) @ d) / (2 * np.pi) * G) % G


def frame(x0, x1, y0, y1, foot):
    part = src[y0:y1, x0:x1]
    px, py = phase(part, 1), phase(part, 0)
    cols, rows = int((x1 - x0 - px) / G), int((y1 - y0 - py) / G)
    cell = np.zeros((H, W, 4), np.uint8)
    mid = cols / 2
    base = round((foot - y0 - py) / G)
    for r in range(rows):
        for c in range(cols):
            cy, cx = int(py + (r + .5) * G), int(px + (c + .5) * G)
            v = np.median(part[max(0, cy - 1):cy + 2, max(0, cx - 1):cx + 2].reshape(-1, 3), axis=0)
            #só o azul do vento: a parede e o chão da folha são cinza e marrom
            if v[2] < 115 or v[2] - v[0] < 40 and v.min() < 185:
                continue
            y, x = r - base + FOOT, int(c - mid + W / 2)
            if 0 <= y < H and 0 <= x < W:
                cell[y, x] = (*v.astype(int), 255)
    return cell


cells = [frame(a, b, 425, 712, 686) for a, b in UP] + [frame(a, b, 785, 960, 942) for a, b in OUT]
sheet = np.concatenate(cells, axis=1)
#junta as variações miúdas de cor da folha em 8 tons
solid = sheet[..., 3] > 0
q = Image.fromarray(sheet[solid][None, :, :3]).quantize(8, method=Image.Quantize.MEDIANCUT, dither=0).convert('RGB')
flat = np.asarray(q)[0]
#James (23/12): azul parecia água ou gelo. Do mais escuro ao mais claro, viram os cinzas e brancos da forma de ar da Druida
AIR = [108, 132, 158, 182, 204, 227, 240, 254]
tones = sorted({tuple(int(v) for v in c) for c in flat}, key=sum)
assert len(tones) == len(AIR)
lut = {tone: grey for tone, grey in zip(tones, AIR)}
sheet[solid, :3] = [[lut[tuple(int(v) for v in c)]] * 3 for c in flat]
Image.fromarray(sheet).save('core/src/main/assets/effects/james_druid_wind.png')
print(sheet.shape, solid.sum(), sorted({'%02X%02X%02X' % tuple(c) for c in sheet[solid, :3]}))
