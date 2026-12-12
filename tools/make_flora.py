#!/usr/bin/env python3
"""Grama pisada com cogumelos/flores (James 09/12): normal, alternativo, pisado, seco e pisado+seco,
nas 5 regiões e em 24 cenários de worlds/. Slots: plano 102/105/103/106/107, elevado 166/170/173/174/175 (167/168/171/172 são da camada de cima da grama alta, não usar)."""
import numpy as np
from PIL import Image
from scipy.ndimage import label
E='core/src/main/assets/environment/'
t=lambda R,i:R.crop(((i%16)*16,(i//16)*16,(i%16)*16+16,(i//16)*16+16))
def obj(tile,fl):
    a=np.array(tile.convert('RGBA')).astype(float); f=np.array(fl.convert('RGBA')).astype(float)
    m=np.abs(a[...,:3]-f[...,:3]).sum(-1)>30; a[...,3]=np.where(m,255,0); return a
def flowers(a):
    pet=((a[...,0]>170)&(a[...,0]>a[...,1]+5)|(a[...,:3].min(-1)>190))&(a[...,3]>0)
    lab,n=label(pet); cols=[(240,120,160),(250,220,90),(190,150,240),(250,250,250),(255,160,90)]
    for k in range(1,n+1):
        m=lab==k; l=a[...,:3][m].mean(-1)/235; a[m,:3]=np.outer(l,cols[(k-1)%5])
    return a
def squash(a):
    out=np.zeros_like(a); lab,n=label(a[...,3]>0)
    for k in range(1,n+1):
        ys,xs=np.where(lab==k); y0,y1=ys.min(),ys.max(); h=y1-y0+1; nh=max(1,round(h*0.35)); x0,x1=xs.min(),xs.max()
        for yy in range(nh):
            sy=y0+int(yy*h/nh)
            for x in range(x0-1,x1+2):
                sx=min(max(x,x0),x1)
                if lab[sy,sx]==k and 0<=x<16: out[y1-nh+1+yy,x]=a[sy,sx]*[.78,.78,.78,1]
    return out
def dry(a):
    a=a.copy(); l=a[...,:3].mean(-1); m=a[...,3]>0
    a[...,:3]=np.where(m[...,None],np.stack([l*.85,l*.62,l*.38],-1),a[...,:3]); return a
def on(fl,a):
    b=fl.convert('RGBA').copy(); b.alpha_composite(Image.fromarray(a.clip(0,255).astype('uint8'))); return b
def kinds():
    K={}
    for r in ['caves','city','halls']:
        R=Image.open(f'{E}REFERENCE_tiles_{r}.png').convert('RGBA'); fl=Image.open(f'{E}{r}/floor.png')
        A,B=obj(t(R,103),t(R,0)) if False else obj(on(fl,obj(t(R,103),fl)),fl),obj(on(fl,obj(t(R,104),fl)),fl)
        if r=='city': A,B=flowers(A),flowers(B)
        K[r]=(A,B)
    for r in ['sewers','prison']:
        fl=Image.open(f'{E}{r}/floor.png'); R=Image.open(f'{E}REFERENCE_tiles_{r}.png').convert('RGBA')
        A=obj(on(fl,obj(t(R,102),t(R,0))),fl); K[r]=(A,A)
    return K
def variants(fl,A,B):
    return {'n':on(fl,A),'alt':on(fl,B),'trod':on(fl,squash(A)),'dry':on(fl,dry(A)),'trod_dry':on(fl,dry(squash(A)))}
K=kinds()
for r,(A,B) in K.items():
    fl=Image.open(f'{E}{r}/floor.png'); v=variants(fl,A,B); d=f'{E}{r}/'
    v['n'].save(d+'flat_furrowed_grass.png'); v['n'].save(d+'raised_furrowed_grass.png')
    if r in ('caves','city','halls'):
        v['alt'].save(d+'flat_furrowed_alt.png'); v['alt'].save(d+'raised_furrowed_alt.png')
    for k in ('trod','dry','trod_dry'):
        v[k].save(d+f'flat_furrowed_{k}.png'); v[k].save(d+f'raised_furrowed_{k}.png')
W={'caves':['crystal_caves','jade_caves','ruby_caves','sapphire_caves','turquoise_caves','magic_caves','gnoll_mines','spider_nest'],
   'city':['meadow','forest','deep_forest','jungle','wilds','water_garden','village','garden'],
   'halls':['dead_lands','necropolis','old_crypt','halloween','ghost_manor','gothichalls','torture_prison','fortress']}
SL={'n':(102,166),'alt':(105,170),'trod':(103,173),'dry':(106,174),'trod_dry':(107,175)}
import os
for kind,names in W.items():
    A,B=K[kind]
    for n in names:
        p=f'{E}worlds/tiles_{n}.png'
        if not os.path.exists(p): continue
        S=Image.open(p).convert('RGBA'); v=variants(t(S,0),A,B)
        for k,(f1,f2) in SL.items():
            for s in (f1,f2): S.paste(v[k],((s%16)*16,(s//16)*16))
        S.save(p)
print('ok')
