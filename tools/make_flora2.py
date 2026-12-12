#!/usr/bin/env python3
"""Grama pisada com cogumelos/flores, versão 2 (James 12/12: "mais natural, as flores estavam achatadas").
Usa as plantas EM PÉ do Shattered (folha REFERENCE, espaços 165/169 = grama alta elevada, 166/170 = pisada elevada)
no lugar das vistas de cima (103/104), com as pontinhas de cima do próprio Shattered (243/246/244/247).
Pisada: a grama curta da região (espalhada pelo quadrado inteiro) com as cores da planta, e não mais uma faixa amassada.
Seca: as mesmas formas em tons de palha. Pontinhas da seca no espaço novo 245.
Espaços elevados 166/170/173/174/175 (167/168/171/172 são da camada de cima da grama alta: não usar).
Pode rodar de novo: só lê as folhas REFERENCE e o chão."""
import os
import numpy as np
from PIL import Image
from scipy.ndimage import label

E = 'core/src/main/assets/environment/'


def t(R, i):
    return R.crop(((i % 16) * 16, (i // 16) * 16, (i % 16) * 16 + 16, (i // 16) * 16 + 16))


def obj(tile, fl):
    """só o que não é chão (fundo transparente)"""
    a = np.array(tile.convert('RGBA')).astype(float)
    f = np.array(fl.convert('RGBA')).astype(float)
    m = np.abs(a[..., :3] - f[..., :3]).sum(-1) > 30
    a[..., 3] = np.where(m, 255, 0)
    return a


def flowers(a):
    """flores brancas do Shattered em cores variadas (como na versão 1, de que James gostou)"""
    a = a.copy()
    pet = (a[..., :3].min(-1) > 190) & (a[..., 3] > 0)
    lab, n = label(pet)
    cols = [(240, 120, 160), (250, 220, 90), (190, 150, 240), (250, 250, 250), (255, 160, 90)]
    for k in range(1, n + 1):
        m = lab == k
        l = a[..., :3][m].mean(-1) / 235
        a[m, :3] = np.outer(l, cols[(k - 1) % 5])
    return a


def dry(a):
    """palha: mesma luz, tons de capim seco"""
    a = a.copy()
    c = a[..., :3]
    #só a planta: a sombra escura em volta (chão do Shattered) fica como está
    m = (a[..., 3] > 0) & ((c.max(-1) - c.min(-1) > 25) | (c.mean(-1) > 90))
    l = np.minimum(a[..., :3].mean(-1), 150)  #flor branca murcha não vira mancha clara
    l = np.where(l > 70, 40 + l * 0.75, l * 0.9)  #sombra continua sombra
    a[..., :3] = np.where(m[..., None], np.stack([l * 1.0, l * 0.78, l * 0.48], -1), a[..., :3])
    return a


def palette(src, dst, top=0.85):
    """pinta dst com as cores de src, pela claridade (escuro com escuro, claro com claro)"""
    sm = src[..., 3] > 0
    cols = src[..., :3][sm]
    cols = cols[np.argsort(cols.mean(-1))]
    out = dst.copy()
    dm = dst[..., 3] > 0
    if not dm.any() or len(cols) == 0:
        return out
    l = dst[..., :3][dm].mean(-1)
    q = np.argsort(np.argsort(l)) / max(1, len(l) - 1)
    #sem os 15% mais claros da planta (as flores e o brilho ficam para os pontinhos)
    idx = (q * (len(cols) - 1) * top).astype(int)
    out[dm, :3] = cols[idx]
    return out


def petals(trod, plant, n=3):
    """alguns pedacinhos coloridos da planta caídos na grama pisada"""
    out = trod.copy()
    bright = plant[..., 3] > 0
    c = plant[..., :3][bright]
    if len(c) == 0:
        return out
    sat = c.max(-1) - c.min(-1) + c.mean(-1) * 0.3
    pick = c[np.argsort(sat)[-max(1, len(c) // 6):]]
    ys, xs = np.where(trod[..., 3] > 0)
    if len(ys) == 0:
        return out
    order = np.argsort((ys * 7 + xs * 13) % 17)
    for k, i in enumerate(order[:n * 3:3]):
        out[ys[i], xs[i], :3] = pick[(k * 5) % len(pick)]
    return out


def on(fl, a):
    """cola no chão; a sombra escura da planta (era o chão do Shattered) vira o próprio chão escurecido"""
    a = a.copy()
    f = np.array(fl.convert('RGBA')).astype(float)
    c = a[..., :3]
    sh = (a[..., 3] > 0) & (c.max(-1) - c.min(-1) <= 25) & (c.mean(-1) <= 90)
    a[sh, :3] = f[sh, :3] * 0.62
    b = fl.convert('RGBA').copy()
    b.alpha_composite(Image.fromarray(a.clip(0, 255).astype('uint8')))
    return b


def img(a):
    return Image.fromarray(a.clip(0, 255).astype('uint8'))


def kind(r):
    """planta normal, alternativa, pontinhas (normal, alternativa) e grama curta, tudo com fundo transparente"""
    R = Image.open(f'{E}REFERENCE_tiles_{r}.png').convert('RGBA')
    fl = t(R, 0)
    if r in ('sewers', 'prison'):
        #esgoto e prisão: a grama pisada cinza do próprio Shattered, em pé
        A, B = obj(t(R, 166), fl), obj(t(R, 170), fl)
        oA, oB = np.array(t(R, 244)).astype(float), np.array(t(R, 247)).astype(float)
    else:
        A, B = obj(t(R, 165), fl), obj(t(R, 169), fl)
        oA, oB = np.array(t(R, 243)).astype(float), np.array(t(R, 246)).astype(float)
        if r == 'city':
            A, B = flowers(A), flowers(B)
            oA, oB = flowers(oA), flowers(oB)
    G = obj(t(R, 2), fl)
    trod = palette(A, G, 1.0 if r in ('sewers', 'prison') else 0.85)
    if r != 'sewers' and r != 'prison':
        trod = petals(trod, A)
    return dict(n=A, alt=B, oN=oA, oB=oB, trod=trod)


def write_region(r, K):
    d = f'{E}{r}/'
    fl = Image.open(d + 'floor.png')
    v = {'grass': on(fl, K['n']), 'alt': on(fl, K['alt']), 'dry': on(fl, dry(K['n'])),
         'trod': on(fl, K['trod']), 'trod_dry': on(fl, dry(K['trod']))}
    for k, im in v.items():
        for p in ('flat', 'raised'):
            im.save(d + f'{p}_furrowed_{k}.png')
    img(K['oN']).save(d + 'furrowed_overhang.png')
    img(K['oB']).save(d + 'furrowed_overhang_alt.png')
    img(dry(K['oN'])).save(d + 'furrowed_overhang_dry.png')


KS = {r: kind(r) for r in ['sewers', 'prison', 'caves', 'city', 'halls']}
for r, K in KS.items():
    write_region(r, K)

W = {'caves': ['crystal_caves', 'jade_caves', 'ruby_caves', 'sapphire_caves', 'turquoise_caves', 'magic_caves', 'gnoll_mines', 'spider_nest'],
     'city': ['meadow', 'forest', 'deep_forest', 'jungle', 'wilds', 'water_garden', 'village', 'garden'],
     'halls': ['dead_lands', 'necropolis', 'old_crypt', 'halloween', 'ghost_manor', 'gothichalls', 'torture_prison', 'fortress']}
SL = {'grass': (102, 166), 'alt': (105, 170), 'trod': (103, 173), 'dry': (106, 174), 'trod_dry': (107, 175)}
for k, names in W.items():
    K = KS[k]
    for n in names:
        p = f'{E}worlds/tiles_{n}.png'
        if not os.path.exists(p):
            continue
        S = Image.open(p).convert('RGBA')
        fl = t(S, 0)
        v = {'grass': on(fl, K['n']), 'alt': on(fl, K['alt']), 'dry': on(fl, dry(K['n'])),
             'trod': on(fl, K['trod']), 'trod_dry': on(fl, dry(K['trod']))}
        for key, (f1, f2) in SL.items():
            for s in (f1, f2):
                S.paste(v[key], ((s % 16) * 16, (s // 16) * 16))
        for s, a in ((244, K['oN']), (247, K['oB']), (245, dry(K['oN']))):
            S.paste(Image.new('RGBA', (16, 16)), ((s % 16) * 16, (s // 16) * 16))
            S.paste(img(a), ((s % 16) * 16, (s // 16) * 16))
        S.save(p)
print('ok')
