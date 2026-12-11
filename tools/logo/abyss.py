import numpy as np, random
from PIL import Image, ImageDraw, ImageFont
from lib import Canvas, lerp, shade
FONT='Bevan.ttf'

def word_mask(txt, size, spacing=1):
    fn=ImageFont.truetype(FONT,size)
    parts=[]
    for ch in txt:
        im=Image.new('L',(size*2,size*2),0); d=ImageDraw.Draw(im); d.fontmode='1'
        d.text((2,0),ch,font=fn,fill=255)
        parts.append(np.array(im)>0)
    # alinhar pela mesma faixa vertical
    rows=np.any(np.any(np.stack(parts),0),1); r0,r1=np.where(rows)[0][[0,-1]]
    cols=[]
    for p in parts:
        p=p[r0:r1+1]; c=np.where(np.any(p,0))[0]
        cols.append(p[:,c[0]:c[-1]+1]); cols.append(np.zeros((p.shape[0],spacing),bool))
    return np.concatenate(cols[:-1],1)

def stamp(cv, m, ox, oy, top, bot, speck, depth=3, edge=(16,10,24), seed=1):
    h,w=m.shape; rnd=random.Random(seed)
    P=np.pad(m,1)
    inside=lambda y,x: 0<=y<h and 0<=x<w and m[y,x]
    # extrusão (profundidade 3D para baixo)
    for d in range(depth,0,-1):
        for y in range(h):
            for x in range(w):
                if m[y,x]: cv.put(ox+x,oy+y+d,shade(bot,0.45-0.05*d))
    # contorno escuro
    for y in range(-1,h+depth+1):
        for x in range(-1,w+1):
            if inside(y,x): continue
            near=any(inside(y+dy,x+dx) for dy in (-1,0,1) for dx in (-1,0,1)) or any(inside(y-d+dy,x+dx) for d in range(1,depth+1) for dy in (-1,0,1) for dx in (-1,0,1))
            if near and not any(inside(y-d,x) for d in range(1,depth+1)): cv.put(ox+x,oy+y,edge)
    # face
    for y in range(h):
        for x in range(w):
            if not m[y,x]: continue
            t=y/(h-1); c=lerp(top,bot,t)
            if not inside(y-1,x): c=lerp(c,(255,255,255),0.45)
            elif not inside(y,x-1): c=lerp(c,(255,255,255),0.18)
            elif not inside(y+1,x): c=shade(c,0.7)
            elif not inside(y,x+1): c=shade(c,0.82)
            r=rnd.random()
            if r<0.07: c=shade(c,0.75)          # rachadinhas
            elif r<0.13: c=lerp(c,speck,0.6)    # pontos de cristal / limo
            cv.put(ox+x,oy+y,c)

def glow(cv, col, strength=70, rad=5):
    a=cv.a[...,3]>0
    h,w=a.shape
    acc=np.zeros((h,w))
    for dy in range(-rad,rad+1):
        for dx in range(-rad,rad+1):
            dd=abs(dx)+abs(dy)
            if dd>rad: continue
            P=np.pad(a,rad); acc=np.maximum(acc,P[rad+dy:rad+dy+h,rad+dx:rad+dx+w]*(1-dd/(rad+1)))
    g=Canvas(w,h)
    for y in range(h):
        for x in range(w):
            if acc[y,x]>0 and not a[y,x]: g.put(x,y,col,int(strength*acc[y,x]))
    g.a[a]=cv.a[a]
    return g

def logo(lines, W=150, H=110, gap=3, under=None, glowc=None, seed=3):
    cv=Canvas(W,H); y=7; last=None
    for k,(txt,size,top,bot,speck) in enumerate(lines):
        m=word_mask(txt,size); h,w=m.shape
        x=(W-w)//2
        stamp(cv,m,x,y,top,bot,speck,seed=seed+k)
        last=(x,y,w,h,top,bot); y+=h+3+gap
    if under:
        x,yy,w,h,top,bot=last; uy=yy+h+6
        for xx in range(x+8,x+w-8):
            cv.put(xx,uy-1,(16,10,24)); cv.put(xx,uy,lerp(under,(255,255,255),0.3)); cv.put(xx,uy+1,shade(under,0.6)); cv.put(xx,uy+2,(16,10,24))
        cv.put(x+7,uy,(16,10,24)); cv.put(x+7,uy+1,(16,10,24)); cv.put(x+w-8,uy,(16,10,24)); cv.put(x+w-8,uy+1,(16,10,24))
    if glowc: cv=glow(cv,glowc)
    # recorta sobra
    a=cv.a; ys=np.where(a[...,3].any(1))[0]; cv.a=a[:ys[-1]+3]; cv.h=cv.a.shape[0]
    return cv

STONE_V=((205,185,255),(95,60,165),(120,240,255))   # roxo do abismo com cristais azuis
DEEP=((175,230,255),(40,85,170),(200,255,240))      # azul profundo
EMBER=((255,215,130),(185,65,25),(255,250,190))     # brasa
MOSSB=((190,225,215),(55,105,110),(140,230,120))    # pedra azul-esverdeada com limo
def v(p): return p
VARS={
 'A':[("ABYSS",19,*STONE_V),("PIXEL",19,*STONE_V),("DUNGEON",25,*STONE_V)],
 'B':[("ABYSS",19,*DEEP),("PIXEL",19,*DEEP),("DUNGEON",25,*DEEP)],
 'C':[("ABYSS",19,*EMBER),("PIXEL",19,*EMBER),("DUNGEON",25,*EMBER)],
 'D':[("ABYSS",19,*STONE_V),("PIXEL",19,*DEEP),("DUNGEON",25,*MOSSB)],
}
GLOW={'A':(150,110,255),'B':(90,170,255),'C':(255,140,50),'D':(130,150,255)}
UNDER={'A':(170,140,240),'B':(120,190,255),'C':(255,180,90),'D':(150,210,200)}
def make(k): return logo(VARS[k],under=UNDER[k],glowc=GLOW[k])
