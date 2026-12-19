#!/usr/bin/env python3
"""Ícones do Besteiro (subclasses Sentinela e Artífice): ícones do Shattered com o fundo recolorido
(verde = Sentinela, bronze = Artífice), como os outros talentos do jogo. Rodar na raiz do repositório."""
from PIL import Image
A = 'core/src/main/assets/'
T, H, I = A + 'interfaces/talent_icons/', A + 'interfaces/hero_icons/', A + 'sprites/items/'
h = lambda s: tuple(int(s[i:i+2], 16) for i in (0, 2, 4))
lum = lambda c: .3*c[0] + .59*c[1] + .11*c[2]
VERDE = [h('12301a'), h('1f4a26'), h('2c6a34'), h('3e8a44')]
BRONZE = [h('3c2410'), h('5a3818'), h('7a5020'), h('9a6a2a')]

def bg_colors(im):
    px = im.load(); w, hh = im.size; ring = set()
    for x in range(w):
        for y in (1, hh - 2):
            ring.add(px[x, y][:3])
    for y in range(hh):
        for x in (1, w - 2):
            ring.add(px[x, y][:3])
    return {c for c in ring if lum(c) > 20}

def recolor_bg(src, ramp, extra=None):
    im = Image.open(src).convert('RGBA'); px = im.load()
    bg = sorted(bg_colors(im), key=lum)
    for y in range(im.height):
        for x in range(im.width):
            p = px[x, y]
            if not p[3]: continue
            if p[:3] in bg:
                k = bg.index(p[:3]) * len(ramp) // max(1, len(bg))
                px[x, y] = ramp[min(len(ramp) - 1, k)] + (p[3],)
            elif extra and p[:3] in extra:
                px[x, y] = extra[p[:3]] + (p[3],)
    return im

def strip_bg(src):
    im = Image.open(src).convert('RGBA'); px = im.load(); bg = bg_colors(im)
    for y in range(im.height):
        for x in range(im.width):
            p = px[x, y]
            if p[3] and (p[:3] in bg or lum(p[:3]) < 20): px[x, y] = (0, 0, 0, 0)
    return im

def on_square(item, ramp):
    """desenho de item sobre um quadrado de fundo com borda escura, como os ícones de subclasse"""
    out = Image.new('RGBA', (16, 16), (0, 0, 0, 0)); px = out.load()
    for y in range(16):
        for x in range(16):
            edge = x in (0, 15) or y in (0, 15)
            px[x, y] = (h('0a0a0a') if edge else ramp[1 if (x + y) % 7 else 2]) + (255,)
    it = Image.open(item).convert('RGBA')
    out.alpha_composite(it.crop((0, 0, 16, 16)), (0, 0))
    return out

def swap(src, m):
    """troca cores exatas (hex -> hex; None = transparente)"""
    im = Image.open(src).convert('RGBA'); px = im.load()
    for y in range(im.height):
        for x in range(im.width):
            p = px[x, y]; k = '%02x%02x%02x' % p[:3]
            if p[3] and k in m:
                px[x, y] = (0, 0, 0, 0) if m[k] is None else h(m[k]) + (p[3],)
    return im

if __name__ == '__main__':
    S = T
    # subclasses: Sentinela = mira do Shattered em verde; Artifice = a besta sobre fundo de bronze
    swap(H + 'sniper.png', {'ff3333': '3e8a44'}).save(H + 'james_sentinela.png')
    on_square(I + 'james_crossbow.png', BRONZE).save(H + 'james_artifice.png')
    # talentos do Sentinela (verde)
    swap(S + 'eagle_eye.png', {'26058c': '1f4a26'}).save(T + 'james_bs_vigia.png')
    swap(S + 'followup_strike.png', {'ff3333': '3e8a44'}).save(T + 'james_bs_paciente.png')
    swap(S + 'heightened_senses.png', {'b862b8': '2c6a34', 'ef93ce': 'ffc4e5'}).save(T + 'james_bs_falcao.png')
    # talentos do Artifice (bronze)
    swap(S + 'durable_projectiles.png', {'00b300': '7a5020', '005826': '3c2410'}).save(T + 'james_bs_reaproveitar.png')
    swap(S + 'deadly_followup.png', {'cc33ff': 'c08a3c'}).save(T + 'james_bs_repeticao.png')
    swap(S + 'iron_will.png', {'ffffff': '5a3818', '999999': 'e0b060'}).save(T + 'james_bs_placas.png')
    # poderes (sem fundo): Vigilia = o falcao do Shattered; Torre = a besta sobre um pedestal de pedra
    swap(H + 'spirit_hawk.png', {'26058c': None}).save(I + 'james_power_47.png')
    tower = Image.new('RGBA', (16, 16), (0, 0, 0, 0))
    tower.alpha_composite(Image.open(I + 'james_crossbow.png').convert('RGBA'), (0, -3))
    tp = tower.load()
    for y, c in ((12, '0a0a0a'), (13, '7d7d7d'), (14, '535353'), (15, '0a0a0a')):
        for x in range(3, 13): tp[x, y] = h(c) + (255,)
    for y in (12, 13, 14, 15):
        tp[2, y] = tp[13, y] = h('0a0a0a') + (255,)
    tower.save(I + 'james_power_48.png')
    print('ok')
