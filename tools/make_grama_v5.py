#!/usr/bin/env python3
"""Grama variação 5 (James, 09/12): grama baixa e pisada da folha de referência de cada região,
grama alta atual escurecida. Roda UMA vez (o escurecimento não é idempotente; use git checkout para refazer)."""
import numpy as np
from PIL import Image
E = 'core/src/main/assets/environment/'
MUL = np.array([.72, .78, .62])
def tile(ref, i): return ref.crop(((i % 16) * 16, (i // 16) * 16, (i % 16) * 16 + 16, (i // 16) * 16 + 16))
def darken(img, floor=None):
    a = np.array(img.convert('RGBA')).astype(float)
    if floor is not None:
        m = np.abs(a[..., :3] - np.array(floor.convert('RGBA')).astype(float)[..., :3]).sum(-1) > 30
    else:
        m = a[..., 3] > 0
    a[..., :3] = np.where(m[..., None], a[..., :3] * MUL, a[..., :3])
    return Image.fromarray(a.clip(0, 255).astype('uint8'))
for r in ['sewers', 'prison', 'caves', 'city', 'halls']:
    ref = Image.open(f'{E}REFERENCE_tiles_{r}.png').convert('RGBA')
    d = f'{E}{r}/'
    floor = Image.open(d + 'floor.png')
    for f in ['grass', 'grass_alt']: tile(ref, 2).save(d + f + '.png')
    tile(ref, 6 * 16 + 6).save(d + 'flat_furrowed_grass.png')
    for f in ['flat_high_grass', 'flat_high_grass_alt']:
        darken(Image.open(d + f + '.png'), floor).save(d + f + '.png')
    for f in ['raised_high_grass', 'raised_high_grass_alt', 'high_grass_overhang', 'high_grass_overhang_alt']:
        darken(Image.open(d + f + '.png')).save(d + f + '.png')
print('ok')
