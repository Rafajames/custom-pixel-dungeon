#!/usr/bin/env python3
"""Monta os personagens novos a partir das imagens em art/ (geradas pelo James).
Rodar na raiz do repositório. O Clérigo usa os arquivos do jogo oficial e não passa por aqui."""
import numpy as np
from PIL import Image, ImageDraw
from scipy import ndimage

D = 'core/src/main/assets/'
FW, FH = 66, 48          # quadro em alta resolução (no jogo vale 22 x 16)
SCALE = 0.29
BG = np.array([58, 67, 72])

# recortes na folha: (x0, y0, x1, y1)
BOX = {
    'f_front': (21, 34, 122, 177), 'f_side': (142, 33, 230, 177),
    'f_hit1': (22, 183, 139, 325), 'f_hit2': (136, 187, 255, 325),
    'a_front': (384, 37, 457, 176), 'a_side': (480, 37, 551, 177),
    'a_aim': (489, 182, 603, 328), 'a_aim2': (376, 183, 489, 328), 'a_sit': (155, 492, 221, 590),
    's_stand': (805, 35, 883, 175), 's_idle': (25, 338, 130, 484),
    's_run1': (379, 336, 466, 474), 's_run2': (467, 336, 586, 473),
    's_hit1': (601, 336, 763, 473), 's_hit2': (758, 339, 964, 473),
    'm_idle': (391, 477, 470, 594), 'm_cast': (505, 477, 607, 594), 'm_idle2': (639, 477, 741, 594),
    'm_ghost': (770, 478, 859, 594), 'm_sit': (32, 493, 96, 589),
    'e_front': (18, 618, 116, 761), 'e_side': (161, 618, 224, 762),
    'e_run1': (419, 604, 589, 761), 'e_run2': (588, 597, 724, 759),
    'e_hit1': (736, 595, 871, 762), 'e_hit2': (880, 595, 1017, 762),
}

# quais recortes viram cada animação
PLAN = {
    'fighter':   dict(idle=['f_side', 'f_front'], run=['f_side'], attack=['f_side', 'f_hit1', 'f_hit2'],
                      operate=['f_front', 'f_side'], read=['f_front', 'f_front']),
    'archer':    dict(idle=['a_side', 'a_front'], run=['a_side'], attack=['a_side', 'a_aim2', 'a_aim'],
                      operate=['a_front', 'a_side'], read=['a_sit', 'a_sit']),
    'spectral':  dict(idle=['s_idle', 's_idle'], run=['s_run1', 's_run2'], attack=['s_idle', 's_hit1', 's_hit2'],
                      operate=['s_stand', 's_idle'], read=['s_stand', 's_stand']),
    'summoner':  dict(idle=['m_idle', 'm_idle2'], run=['m_idle2'], attack=['m_idle', 'm_cast', 'm_ghost'],
                      operate=['m_cast', 'm_idle'], read=['m_sit', 'm_sit']),
    'elemental': dict(idle=['e_side', 'e_front'], run=['e_run1', 'e_run2'], attack=['e_run2', 'e_hit1', 'e_hit2'],
                      operate=['e_front', 'e_side'], read=['e_front', 'e_front']),
}

sheet_src = Image.open('art/folha_personagens.jpg').convert('RGB')
pixels = np.array(sheet_src).astype(int)

def cut(name):
    """recorte sem o fundo, já reduzido"""
    x0, y0, x1, y1 = BOX[name]
    part = pixels[y0:y1, x0:x1]
    mask = np.abs(part - BG).sum(2) > 34
    mask = ndimage.binary_closing(np.pad(mask, 3), iterations=2)[3:-3, 3:-3]
    mask = ndimage.binary_fill_holes(mask)
    lab, n = ndimage.label(mask, structure=np.ones((3, 3)))
    for i in range(1, n + 1):          # sujeira solta
        piece = lab == i
        edge = piece[0].any() or piece[-1].any() or piece[:, 0].any() or piece[:, -1].any()
        if piece.sum() < 40 or (edge and piece.sum() < 600):
            mask[piece] = False
    rgb = part.astype(float) * mask[..., None]          # cor pré-multiplicada
    size = (max(1, round((x1 - x0) * SCALE)), max(1, round((y1 - y0) * SCALE)))
    small = np.stack([np.array(Image.fromarray(rgb[..., c].astype(np.float32), 'F').resize(size, Image.LANCZOS))
                      for c in range(3)], 2)
    alpha = np.array(Image.fromarray((mask * 255.0).astype(np.float32), 'F').resize(size, Image.BOX))
    solid = alpha > 110
    color = np.clip(small / np.maximum(alpha, 1)[..., None] * 255, 0, 255)
    out = np.dstack([color, solid * 255]).astype(np.uint8)
    out[~solid] = 0
    img = Image.fromarray(out, 'RGBA')
    return img.crop(img.getbbox())

def body_center(img):
    """meio dos pés, para armas e efeitos não deslocarem o corpo"""
    a = np.array(img)[..., 3]
    xs = np.nonzero(a[int(img.height * 0.88):])[1]
    return int(round((xs.min() + xs.max()) / 2)) if len(xs) else img.width // 2

def frame(img, dx=0, dy=0):
    f = Image.new('RGBA', (FW, FH), (0, 0, 0, 0))
    f.paste(img, (FW // 2 - body_center(img) + dx, FH - img.height + dy), img)
    return f

def fallen(img, step):
    angle = [0, 20, 45, 70, 90][step]
    turned = img.rotate(angle, expand=True, resample=Image.NEAREST)
    turned = turned.crop(turned.getbbox())
    if turned.height > FH or turned.width > FW:
        turned.thumbnail((FW, FH), Image.NEAREST)
    f = Image.new('RGBA', (FW, FH), (0, 0, 0, 0))
    f.paste(turned, ((FW - turned.width) // 2, FH - turned.height), turned)
    return f

def walk(img, phase):
    """passada a partir de uma pose parada: cada perna balança a partir do quadril"""
    a = np.array(img)
    h, w = a.shape[:2]
    hip = int(h * 0.74)
    c = body_center(img)
    # (balanço, altura do pé) da perna da frente e da de trás
    front, back = [((4, 0), (-4, 0)), ((2, 0), (-1, 2)), ((-1, 0), (1, 3)),
                   ((-4, 0), (4, 0)), ((-1, 2), (2, 0)), ((1, 3), (-1, 0))][phase]
    pad = 6
    out = np.zeros((h, w + 2 * pad, 4), np.uint8)
    out[:hip, pad:pad + w] = a[:hip]
    for (swing, lift), x0, x1, shade in ((back, 0, c, 0.78), (front, c, w, 1.0)):
        for y in range(hip, h):
            t = (y - hip) / max(1, h - 1 - hip)
            dx = int(round(swing * t))
            dy = int(round(lift * t))
            row_px = a[y, x0:x1].copy()
            row_px[..., :3] = (row_px[..., :3] * shade).astype(np.uint8)
            view = out[y - dy, pad + x0 + dx:pad + x1 + dx]
            m = row_px[..., 3] > 0
            view[m] = row_px[m]
    res = Image.fromarray(out, 'RGBA')
    return res.crop(res.getbbox())

def row(kind):
    p = {k: [cut(n) for n in v] for k, v in PLAN[kind].items()}
    a, b = p['idle']
    run = p['run']
    frames = [frame(a), frame(b if b is not a else a, dy=0)]                                # 0-1
    for i in range(6):                                                                       # 2-7
        if len(run) > 1:
            frames.append(frame(run[(i // 3) % len(run)], dy=(0, -1, -2, 0, -1, -2)[i]))
        else:
            frames.append(frame(walk(run[0], i), dy=(0, -1, -1, 0, -1, -1)[i]))
    frames += [fallen(a, i) for i in range(5)]                                               # 8-12
    frames += [frame(i) for i in p['attack']]                                                # 13-15
    frames += [frame(i) for i in p['operate']]                                               # 16-17
    frames.append(frame(run[0], dy=-2))                                                      # 18
    frames += [frame(i) for i in p['read']]                                                  # 19-20
    return frames

def splash(kind):
    im = Image.open(f'art/{kind}.jpg').convert('RGB')
    k = max(800 / im.width, 450 / im.height)
    im = im.resize((round(im.width * k), round(im.height * k)), Image.LANCZOS)
    x, y = (im.width - 800) // 2, (im.height - 450) // 2
    im.crop((x, y, x + 800, y + 450)).save(D + f'splashes/james_{kind}.jpg', quality=93)

if __name__ == '__main__':
    preview = Image.new('RGBA', (FW * 8 * 4, FH * 5 * 4), (70, 72, 82, 255))
    for n, kind in enumerate(PLAN):
        frames = row(kind)
        sheet = Image.new('RGBA', (2048, 512), (0, 0, 0, 0))
        for tier in range(7):
            for i, f in enumerate(frames):
                sheet.paste(f, (i * FW, tier * FH))
        sheet.save(D + f'sprites/chars/james_{kind}.png')
        for col, i in enumerate((0, 1, 2, 5, 13, 14, 15, 12)):
            big = frames[i].resize((FW * 4, FH * 4), Image.NEAREST)
            preview.alpha_composite(big, (col * FW * 4, n * FH * 4))
        splash(kind)
    preview.save('/home/claude/previa_hd.png')
    walks = Image.new('RGBA', (FW * 6 * 4, FH * 3 * 4), (70, 72, 82, 255))
    for n, kind in enumerate(('fighter', 'archer', 'summoner')):
        for i, f in enumerate(row(kind)[2:8]):
            walks.alpha_composite(f.resize((FW * 4, FH * 4), Image.NEAREST), (i * FW * 4, n * FH * 4))
    walks.save('/home/claude/previa_walk.png')
    print('ok')
