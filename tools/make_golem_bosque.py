"""Guardião do Bosque: recorta TODOS os quadros do vídeo do James (desenho dele), ponto por ponto, e só troca as cores.

Uso: make_golem_bosque.py <video.mp4> <pasta de saída>
O vídeo tem cinco golens, 20 quadros por segundo, cada ponto do desenho com 3x3 pontos de tela. Cada movimento se repete;
a média das repetições tira a sujeira da compressão. A queda não existe no vídeo: é feita com os quadros dele.
"""
import os, subprocess, sys, tempfile
import numpy as np
from PIL import Image

# nome: caixa no vídeo (canto no começo de um ponto), tamanho da repetição em quadros
PANELS = dict(parado=(6 + 1, 6 + 1, 252, 225, 60), andando=(262 + 2, 6 + 1, 508, 225, 24), dano=(518, 6 + 1, 764, 225, 40),
              esmagar=(6, 264 + 2, 378, 480, 40), raio=(390 + 1, 264 + 2, 762, 480, 60))
# quadros usados de cada movimento (o resto da repetição é o golem parado, imóvel)
USE = dict(parado=range(0, 60), andando=range(0, 24), dano=range(19, 35), esmagar=range(1, 40), raio=range(0, 41))
W, H, COLS = 98, 64, 20
BG = np.array([23, 33, 41])
STONE = [(0, (10, 9, 14)), (24, (14, 13, 20)), (45, (25, 25, 35)), (75, (39, 40, 53)), (105, (56, 59, 75)), (140, (78, 82, 101)),
         (175, (104, 110, 131)), (210, (166, 170, 184)), (245, (242, 234, 218))]
LEAF = [(0, (24, 5, 12)), (40, (48, 8, 18)), (85, (92, 14, 26)), (125, (140, 22, 32)), (165, (186, 38, 42)), (205, (226, 84, 66)), (245, (246, 220, 200))]
ROOT = [(0, (20, 10, 17)), (40, (42, 17, 28)), (75, (72, 27, 38)), (110, (106, 40, 48)), (150, (140, 60, 60)), (190, (172, 94, 82)), (245, (246, 226, 206))]
EMBER = [(0, (30, 5, 8)), (50, (84, 14, 14)), (95, (150, 28, 18)), (140, (214, 52, 24)), (185, (255, 92, 40)), (225, (255, 168, 90)), (250, (255, 236, 190))]


def ramp(stops, v):
    x = [s[0] for s in stops]
    return np.stack([np.interp(v, x, [s[1][c] for s in stops]) for c in range(3)], -1)


def frames(video):
    d = tempfile.mkdtemp()
    subprocess.run(['ffmpeg', '-v', 'error', '-i', video, d + '/%03d.png'], check=True)
    return np.array([np.array(Image.open(f'{d}/{f}').convert('RGB')) for f in sorted(os.listdir(d))]).astype(float)


def grid(film, name):
    """um valor por ponto do desenho, média das repetições: (quadros, altura, largura, 3)"""
    x0, y0, x1, y1, loop = PANELS[name]
    w, h = (x1 - x0) // 3, (y1 - y0) // 3
    r = film[:, y0:y0 + h * 3, x0:x0 + w * 3].reshape(len(film), h, 3, w, 3, 3)
    g = r[:, :, 1, :, 1] * .6 + np.median(r.transpose(0, 1, 3, 2, 4, 5).reshape(len(film), h, w, 9, 3), axis=3) * .4
    return np.array([g[i::loop].mean(0) for i in range(loop)])


def near(m):
    o = m.copy()
    o[1:] |= m[:-1]; o[:-1] |= m[1:]; o[:, 1:] |= m[:, :-1]; o[:, :-1] |= m[:, 1:]
    return o


def region(mask):
    """tamanho da mancha de cada ponto da máscara"""
    size = np.zeros(mask.shape, int); seen = ~mask
    for y, x in zip(*np.where(mask)):
        if seen[y, x]: continue
        st, got = [(y, x)], []
        seen[y, x] = True
        while st:
            a, b = st.pop(); got.append((a, b))
            for c, d in ((a + 1, b), (a - 1, b), (a, b + 1), (a, b - 1)):
                if 0 <= c < mask.shape[0] and 0 <= d < mask.shape[1] and not seen[c, d]: seen[c, d] = True; st.append((c, d))
        for p in got: size[p] = len(got)
    return size


def masks(p):
    r, g, b = p[..., 0], p[..., 1], p[..., 2]
    lum = r * .3 + g * .59 + b * .11
    empty = np.abs(p - BG).max(-1) <= 10
    empty &= region(empty) >= 3
    dark = ~empty & (lum < 30) & (p.max(-1) < 48)
    body = ~empty & ~dark
    body &= region(body) >= 1
    floor = np.zeros_like(dark); floor[57:] = True
    shadow = dark & floor & ~near(body)
    return lum, empty, dark, shadow


def paint(p):
    """cores sombrias: pedra carvão, folhas vermelhas, raízes vinho, olhos e raio em brasa"""
    lum, empty, dark, shadow = masks(p)
    r, g, b = p[..., 0], p[..., 1], p[..., 2]
    lv = np.round(lum / 11) * 11                       # poucos tons, como no Shattered
    sat = (p.max(-1) - p.min(-1)) / np.maximum(p.max(-1), 1)
    warm = np.clip((sat - .36) / .16, 0, 1) * (r > b)
    leaf = np.clip((g / np.maximum(r, 1) - .68) / .1, 0, 1)
    glow = np.clip((np.minimum(g, b) - r - 6) / 60, 0, 1) * ~dark
    q = lambda t: (np.round(t * 4) / 4)[..., None]
    tint = ramp(ROOT, lv) * (1 - q(leaf)) + ramp(LEAF, lv) * q(leaf)
    c = ramp(STONE, lv) * (1 - q(warm)) + tint * q(warm)
    c = c * (1 - q(glow)) + ramp(EMBER, lv) * q(glow)
    c[dark] = (12, 11, 17)
    a = np.full(lum.shape, 255.); a[empty] = 0
    c[shadow] = 0; a[shadow] = 110
    return np.dstack([c, a]).round().astype('uint8')


def original(p):
    """as cores do James, só sem o fundo (para comparar)"""
    lum, empty, dark, shadow = masks(p)
    a = np.where(empty, 0, 255); a[shadow] = 110
    return np.dstack([p, a]).round().clip(0, 255).astype('uint8')


def cut(film, fn):
    out = {}
    for n in PANELS:
        g = grid(film, n)
        sh = np.where(masks(g[0])[3])                  # a sombra no chão diz onde é o meio
        cx = int(round((sh[1].min() + sh[1].max()) / 2)); bottom = sh[0].max() + 1
        fr = []
        for i in USE[n]:
            im = Image.new('RGBA', (W, H)); im.paste(Image.fromarray(fn(g[i]), 'RGBA'), (W // 2 - cx, H - bottom))
            fr.append(im)
        out[n] = fr
        print(n, 'meio', cx, 'base', bottom, 'quadros', len(fr))
    return out


def fall(im):
    """a queda: o quadro agachado afunda e se solta aos poucos, com os olhos apagados"""
    a0 = np.array(im); rnd = np.random.RandomState(7).rand(H, W); out = []
    hot = (a0[..., 0] > 200) & (a0[..., 2] < 100)
    hot[:18] = False
    a0[hot] = (12, 11, 17, 255)
    for k in range(8):
        a = np.zeros_like(a0); down = [0, 1, 3, 7, 13, 21, 30, 38][k]
        body = a0[:H - 4 - down].copy(); body[rnd[:len(body)] < [0, 0, .04, .1, .18, .28, .4, .55][k]] = 0
        a[H - 4:] = a0[H - 4:]; a[down:H - 4] = body
        out.append(Image.fromarray(a, 'RGBA'))
    return out


def main(video, out):
    film = frames(video); os.makedirs(out, exist_ok=True)
    anim = cut(film, paint); anim['queda'] = fall(anim['esmagar'][23])
    allf = [f for n in anim for f in anim[n]]; k = 0
    for n in anim: print(n, k, k + len(anim[n]) - 1); k += len(anim[n])
    sheet = Image.new('RGBA', (COLS * W, -(-len(allf) // COLS) * H))
    # no jogo todo desenho olha para a direita; o do vídeo olha para a esquerda
    for i, f in enumerate(allf): sheet.paste(f.transpose(Image.FLIP_LEFT_RIGHT), (i % COLS * W, i // COLS * H))
    sheet.save(out + '/james_golem_bosque.png'); print(sheet.size)
    return anim


if __name__ == '__main__': main(sys.argv[1], sys.argv[2])
