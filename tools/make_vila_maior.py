#!/usr/bin/env python3
"""Vila inicial grande (31/12), montada com peças da vila antiga (dungeon/Town_tiles.png e Town_walls.png).
Rodar na raiz do repositório:  python3 -W ignore tools/make_vila_maior.py

Escreve em core/src/main/assets/dungeon/: Vila_tiles.png (chão), Vila_walls.png (o que passa por cima do herói),
Vila_telhados.png (casas vistas de fora), Vila_mapa.txt (uma letra por casa do mapa, lida por james/Vila.java)
e a "Town" do dungeon.json. No fim imprime a tabela de casas que está em james/Vila.java."""
import sys, math, random
from PIL import Image, ImageDraw, ImageFilter, ImageEnhance
A='core/src/main/assets/'; T=16; W,H=54,49
random.seed(7)
tiles=Image.open(A+'dungeon/Town_tiles.png').convert('RGBA'); walls=Image.open(A+'dungeon/Town_walls.png').convert('RGBA')
comp=tiles.copy(); comp.alpha_composite(walls)
def cut(x,y,w=1,h=1,im=None): return (im or comp).crop((int(x*T),int(y*T),int((x+w)*T),int((y+h)*T)))
def snowy(p): return p[0]>150 and p[2]>200 and p[2]>p[0]
def dirty(p): return p[3]>0 and 40<p[0]<135 and p[0]>p[2]
SN,DI=[],[]
for y in range(32):
    for x in range(32):
        px=list(cut(x,y,im=tiles).getdata())
        if all(snowy(p) for p in px): SN.append(cut(x,y,im=tiles))
        elif all(dirty(p) for p in px) and ((17<=y<=23 and 11<=x<=14) or (14<=y<=15 and 16<=x<=29)): DI.append(cut(x,y,im=tiles))
SN.sort(key=lambda t:sum(p[0] for p in t.getdata())); SN=SN[len(SN)//4:]
def quilt(L):
    im=Image.new('RGBA',(W*T,H*T))
    for y in range(H):
        for x in range(W): im.paste(random.choice(L),(x*T,y*T))
    return im
snow,dirt=quilt(SN),quilt(DI)
img=snow.copy()
# ruído suave para as bordas
def noise(s,seed):
    r=random.Random(seed); n=Image.new('L',(W*T//s+2,H*T//s+2)); n.putdata([r.randrange(256) for _ in range(n.width*n.height)])
    return n.resize((W*T,H*T),Image.BICUBIC)
N1,N2=noise(9,1).load(),noise(26,2).load()
def blob(draw,grow=0):
    """draw(d): desenha a forma numa máscara; devolve a máscara com borda irregular"""
    m=Image.new('L',(W*T,H*T),0); draw(ImageDraw.Draw(m)); m=m.filter(ImageFilter.GaussianBlur(9)); p=m.load()
    o=Image.new('1',m.size); q=o.load()
    for y in range(H*T):
        for x in range(W*T):
            q[x,y]= p[x,y]+(N1[x,y]-128)*.35+(N2[x,y]-128)*.35>120
    return o
def lay(mask,tex,edge,edge2=None):
    m=mask.load(); t=tex.load(); i=img.load()
    for y in range(1,H*T-1):
        for x in range(1,W*T-1):
            if m[x,y]:
                i[x,y]=t[x,y]
                if not(m[x-1,y] and m[x+1,y] and m[x,y-1] and m[x,y+1]): i[x,y]=edge
                elif edge2 and not m[x,max(0,y-3)]: i[x,y]=edge2
# --- construções: x,y,largura,altura (casas), com parede
B=dict(alq=(8,6,6,8),forja=(15,7,6,5),taverna=(23,5,9,8),padaria=(40,12,6,6),pescador=(10,18,6,5),runista=(6,29,7,6),
       templo=(19,29,8,8),familia=(28,31,6,6),loja=(35,21,8,7),fazenda=(41,30,5,5))
def door(k): x,y,w,h=B[k]; return (x+w//2, y+h)
C=(24,21)
def paths(d):
    d.ellipse([15.5*T,15*T,33*T,27*T],fill=255)
    def go(*p,w=2.3):
        p=[(a*T,b*T) for a,b in p]; d.line(p,fill=255,width=int(w*T),joint='curve')
        for a,b in p: d.ellipse([a-w*T/2,b-w*T/2,a+w*T/2,b+w*T/2],fill=255)
    go(C,(17,16),(11.5,15)); go((18,18),(18.5,13)); go(C,(27.7,14.2)); go((30,19),(34,14),(36.7,10.5),w=2.6)
    go((34,18.7),(41,18.8)); go(C,(17,24.5),(13.3,23.9)); go(C,(17,27),(15,36),(9.8,35.8)); go((15.5,35),(17,38.2),(23.3,37.8))
    go((29,24),(28,30),(28,37.8),(23,38)); go((28,37.6),(32.3,37.8)); go((31,23),(33,29),(39.5,28.8)); go((38,29),(40.4,30),(40.6,35.6),(43.6,35.8),w=1.6)
    go((26,37.5),(26,50),w=2.5); go((41,18.8),(45,19),(55,19),w=2.5)  # estradas dos portões do sul e do leste
lay(blob(paths),dirt,(56,43,29,255))
def pond(d): d.ellipse([3.2*T,17.5*T,9.7*T,27.2*T],fill=255)
ice0=Image.open(A+'environment/custom_tiles/james_ice.png').convert('RGBA').crop((0,0,16,16)); ice=Image.new('RGBA',img.size)
ice0=ImageEnhance.Color(ice0).enhance(.6); base=ice0.getpixel((8,2))
for y in range(H):
    for x in range(W): ice.paste(ice0 if (x*7+y*3)%4==0 else base,(x*T,y*T,x*T+T,y*T+T))
lay(blob(pond),ice,(74,104,128,255),(205,232,244,255))
# buraco no gelo
d=ImageDraw.Draw(img); hx,hy=8*T-2,int(24.2*T)
d.ellipse([hx-9,hy-5,hx+9,hy+5],fill=(214,238,248)); d.ellipse([hx-7,hy-3,hx+7,hy+4],fill=(24,48,68)); d.line([hx-4,hy+1,hx+2,hy+1],fill=(60,96,120))
# --- ruínas da masmorra
r=cut(20,0,12,9.1); 
ImageDraw.floodfill(r,(0,0),(255,0,255,255)); ImageDraw.floodfill(r,(r.width-1,0),(255,0,255,255))
rp=r.load()
for y in range(r.height):
    for x in range(r.width):
        if rp[x,y][:3]==(255,0,255) or (x<18 and rp[x,y][0]>90 and rp[x,y][0]-rp[x,y][2]>40) or rp[x,y][3]==0: rp[x,y]=(0,0,0,0)
RX=34
img.alpha_composite(r,(RX*T,T))
# --- paliçada
path=set()
def line(x0,y0,x1,y1):
    for x in range(min(x0,x1),max(x0,x1)+1):
        for y in range(min(y0,y1),max(y0,y1)+1): path.add((x,y))
pts=[(2,9),(6,9),(6,3),(34,3),(34,10),(47,10),(47,36),(43,36),(43,42),(6,42),(6,38),(2,38),(2,9)]
for a,b in zip(pts,pts[1:]): line(*a,*b)
GATES=((36,10),(37,10),(25,42),(26,42),(47,18),(47,19))
for g in GATES: path.discard(g)
V=cut(0,20); S=cut(10,0.5,1,.5); F=cut(9,1)
Fp=F.load()
for y in range(12,16):
    for x in range(16):
        if snowy(Fp[x,y]): Fp[x,y]=(0,0,0,0)
def fence():
    for x,y in sorted(path,key=lambda c:c[1]):
        n,s=(x,y-1) in path,(x,y+1) in path
        img.alpha_composite(V if s else F,(x*T,y*T))
        if not n:
            st=S.copy(); q=st.load()
            if (x-1,y) not in path:
                for j in range(8): q[0,j]=(0,0,0,0); 
            if (x+1,y) not in path:
                for j in range(8): q[15,j]=(0,0,0,0)
            img.alpha_composite(st,(x*T,y*T-8))
# --- árvores
def tree(x,y):
    im=cut(x,y,im=tiles); p=im.load()
    for j in range(16):
        for i in range(16):
            c=p[i,j]
            if not((c[1]>c[0]+8 and c[1]>c[2]+8) or (c[0]>c[2]+15 and c[0]<140)): p[i,j]=(0,0,0,0)
    # neve nos galhos de cima
    for i in range(16):
        for j in range(16):
            if p[i,j][3]:
                for k in range(1+(i*5%3==0)):
                    if j+k<13: p[i,j+k]=(236,246,252,255)
                break
    return im
TR=[tree(12,2),tree(13,2),tree(11,4),tree(5,10)]
shadow=Image.new('RGBA',(16,16)); ImageDraw.Draw(shadow).ellipse([2,11,14,15],fill=(110,140,165,110))
TREES=set()
def plant(x,y):
    TREES.add((int(x+.5),int(y+.5)))
    img.alpha_composite(shadow,(int(x*T),int(y*T))); img.alpha_composite(random.choice(TR),(int(x*T),int(y*T)))
def inside(x,y):
    if y>42 and 24<=x<=27 or x>47 and 17<=y<=20: return True  # estradas
    if y<=3 or x<2 or x>47 or y>42: return False
    if y<=10 and (x<6 or x>=34): return False
    if y>=38 and x<6 or y>=36 and x>43: return False
    return True
for y in range(H):
    for x in range(W):
        if inside(x,y) or (x,y) in path or (x,y+1) in path: continue
        if RX-1<=x<=RX+11 and 1<=y<=10: continue
        if random.random()<.93: plant(max(0,min(W-1,x+random.uniform(-.3,.3))),y)
for x,y in [(7,5),(7.2,7),(3,11),(4.2,11.6),(3,13),(5,14),(3.4,29),(3,31),(3,35.5),(4.3,36.4),(3.2,33),(33,6),(32.4,8),(33,11.4),(46,12.4),(46,14),(45.5,22),(8,40.6),(10,41-.4),(12.5,40.2),(20,40.6),(31,40.7),(33,40.3),(37,40.6),(39,40.2),(41,40.5),(41.7,39),(16,31),(17,29.4),(33,29.6),(21.6,5),(14.2,5.2),(45.8,26),(44.6,25)]: plant(x,y)
# --- casas
def shade(c,k): return tuple(max(0,min(255,int(v*k))) for v in c[:3])+(255,)
def shadow_under(x,y,w,h):
    s=Image.new('RGBA',img.size); ImageDraw.Draw(s).rectangle([x-1,y+h-3,x+w+3,y+h+2],fill=(70,95,120,90)); img.alpha_composite(s)
shop=cut(18,17.5,7,7.5)   # 112x120: parede de trás a partir de y=8, frente em y=104
floorW,floorS,floorR=cut(20,20),cut(9,9),cut(4,23)
wallface=cut(5,21); wallface.paste(wallface.crop((0,0,4,16)).resize((16,16),0),(0,0)); logs=cut(19,24)
lp=logs.load()
for j in range(16):
    for i in range(16):
        if min(lp[i,j][:3])>95: lp[i,j]=(83,61,27,255)

def interior(w,h,floor):
    """casa aberta: mesma parede da loja, em outro tamanho"""
    im=Image.new('RGBA',(w*T,h*T+8)); 
    for y in range(h):
        for x in range(w): im.paste(floor,(x*T,y*T+8))
    im.paste(shop.crop((0,8,16,24)).resize((16,(h-1)*T),0),(0,8))
    im.paste(shop.crop((96,8,112,24)).resize((16,(h-1)*T),0),((w-1)*T,8))
    for x in range(1,w-1):
        im.paste(shop.crop((32,0,48,8)),(x*T,0)); im.paste(cut(5,21) if x%2 else wallface,(x*T,8))
    im.paste(shop.crop((0,0,16,16)),(0,0)); im.paste(shop.crop((96,0,112,16)),((w-1)*T,0))
    y=h*T-T+8-9
    mid=shop.crop((16,95,32,120)); dc=w//2
    for x in range(1,w-1): im.paste(mid,(x*T,y))
    im.paste(shop.crop((0,95,16,120)),(0,y)); im.paste(shop.crop((96,95,112,120)),((w-1)*T,y))
    im.paste(shop.crop((46,95,66,120)),(dc*T-2,y))
    return im
SNOW=quilt(SN)
def dark(c,k): return shade(c,k)
def window(d,x,y,w=8,h=8):
    d.rectangle([x-1,y-1,x+w,y+h],fill=(44,28,14)); d.rectangle([x,y,x+w-1,y+h-1],fill=(242,164,58)); d.rectangle([x+1,y+1,x+w-2,y+h//2-1],fill=(255,214,112))
    d.line([x+w//2-1,y,x+w//2-1,y+h-1],fill=(84,52,24)); d.line([x,y+h//2,x+w-1,y+h//2],fill=(84,52,24)); d.line([x-1,y+h+1,x+w,y+h+1],fill=(232,244,250))
def chimney(d,x,y):
    d.rectangle([x,y,x+9,y+15],fill=(112,112,118),outline=(52,52,58)); d.rectangle([x-1,y,x+10,y+3],fill=(228,240,248),outline=(130,150,165)); d.rectangle([x+3,y+1,x+6,y+2],fill=(30,30,34))
    for j in range(5,15,4): d.line([x+1,y+j,x+8,y+j],fill=(80,80,86)); d.point([(x+3+j%3,y+j+1),(x+3+j%3,y+j+2)],fill=(80,80,86))
def smoke(d,x,y):
    pass
def wall_front(im,w,h,fh,style):
    """fachada de fh pixels na base"""
    d=ImageDraw.Draw(im); y0=im.height-fh; WW=w*T
    if style=='pedra':
        for yy in range(y0,im.height,6):
            for k,xx in enumerate(range(-4 if (yy//6)%2 else 0,WW,10)):
                c=random.choice([(122,122,128),(110,110,117),(134,134,139)]); d.rectangle([xx,yy,xx+9,yy+5],fill=c); d.line([xx,yy+5,xx+9,yy+5],fill=(74,74,80)); d.line([xx+9,yy,xx+9,yy+5],fill=(74,74,80))
    elif style=='taipa':
        d.rectangle([0,y0,WW,im.height],fill=(196,172,132))
        for i in range(260): d.point((random.randrange(WW),random.randrange(y0,im.height)),fill=random.choice([(184,160,120),(206,184,146)]))
        for x in list(range(0,WW,T))+[WW-3]: d.rectangle([x,y0,x+2,im.height],fill=(92,60,28)); d.line([x,y0,x,im.height],fill=(120,80,38))
        d.rectangle([0,y0+fh//2-1,WW,y0+fh//2],fill=(92,60,28)); d.rectangle([0,im.height-4,WW,im.height],fill=(104,104,110)); d.line([0,im.height-4,WW,im.height-4],fill=(140,140,146))
    else:
        L=logs.crop((0,2,16,14))
        for yy in range(im.height-12,y0-12,-12):
            for x in range(w): im.paste(L,(x*T,yy))
        im.paste((0,0,0,0),(0,0,WW,y0))
        d.rectangle([0,y0,3,im.height],fill=(110,72,30)); d.rectangle([WW-4,y0,WW,im.height],fill=(110,72,30)); d.line([3,y0,3,im.height],fill=(58,36,14)); d.line([WW-4,y0,WW-4,im.height],fill=(58,36,14))
    d.line([0,y0,0,im.height],fill=(40,26,12)); d.line([WW-1,y0,WW-1,im.height],fill=(40,26,12)); d.line([0,im.height-1,WW,im.height-1],fill=(40,26,12))
def doorway(d,cx,y1,big=False):
    w=8 if not big else 11
    d.rectangle([cx-w,y1-20,cx+w-1,y1],fill=(44,28,14)); d.rectangle([cx-w+2,y1-18,cx+w-3,y1],fill=(126,78,34))
    for x in range(cx-w+4,cx+w-3,4): d.line([x,y1-18,x,y1],fill=(92,54,22))
    d.rectangle([cx+w-6,y1-9,cx+w-5,y1-8],fill=(232,196,84)); d.rectangle([cx-w+2,y1-1,cx+w-3,y1],fill=(150,150,156))
def slope(im,poly,k,shingle,lines='h'):
    m=Image.new('L',im.size,0); ImageDraw.Draw(m).polygon(poly,fill=255)
    tx=SNOW.crop((37,51,37+im.width,51+im.height)).copy(); tx=ImageEnhance.Brightness(tx).enhance(k); im.paste(tx,(0,0),m)
    d=ImageDraw.Draw(im); mp=m.load(); xs=[p[0] for p in poly]; ys=[p[1] for p in poly]; rr=random.Random(int(sum(xs)+sum(ys)))
    a=(max(xs)-min(xs))*(max(ys)-min(ys))
    def ok(x,y): return 0<=x<im.width and 0<=y<im.height and mp[x,y]
    for _ in range(int(a/170)):
        x,y,n=rr.randint(int(min(xs)),int(max(xs))),rr.randint(int(min(ys)),int(max(ys))),rr.randint(4,11)
        for q in range(n):
            yy=y+(1 if q in(0,n-1) else 2)
            if ok(x+q,yy) and ok(x+q,yy-1): d.point((x+q,yy),fill=(176,200,216)); d.point((x+q,yy-1),fill=(246,251,255))
    if shingle:
        for _ in range(max(1,int(a/3200))):
            w,h=rr.randint(9,17),rr.randint(6,9); x0,x1,y0,y1=int(min(xs))+6,int(max(xs))-w-6,int(min(ys))+8,int(max(ys))-h-14
            x,y=rr.randint(x0,max(x0,x1)),rr.randint(y0,max(y0,y1))
            for j in range(h):
                c=int(abs(j-h/2)*.9)+rr.randint(0,1)
                for q in range(c,w-c):
                    if ok(x+q,y+j) and ok(x+q,min(im.height-1,y+j+3)): d.point((x+q,y+j),fill=(126,152,172) if j==0 or q==c else (shingle[0] if j%4==3 or (q+(j//4%2)*3)%6==0 else shingle[1]))
def eave(im,x0,x1,yf,shingle):
    """beirada: neve ondulada, uma faixa de telhas e a sombra"""
    d=ImageDraw.Draw(im); r=random.Random(int(x0+x1))
    D,L=shingle; off=0; n=0
    for x in range(int(x0),int(x1)+1):
        if n<=0: n=r.randrange(4,10); off=r.randrange(0,5)
        n-=1
        y=int(yf(x) if callable(yf) else yf)
        for j in range(8-off): 
            yy=y-7+off+j; d.point((x,yy),fill=D if (yy-y)%4==3 or ((x+((yy-y)//4%2)*3)%6==0) else L)
        d.point((x,y-8+off),fill=(150,178,198)); d.point((x,y-9+off),fill=(250,253,255))
        d.point((x,y+1),fill=(52,32,14)); d.point((x,y+2),fill=(30,18,8,190)); d.point((x,y+3),fill=(20,12,6,110))
RED=((104,34,16),(150,54,26)); BRW=((78,50,26),(118,78,42)); GRY=((66,68,80),(96,100,114)); PUR=((70,38,96),(104,62,138)); STR=((150,116,48),(206,170,84)); BLU=((40,62,96),(62,92,132))
def exterior(w,h,kind='h',style='logs',sh=RED,chim=(.75,.1),ndorm=0,wins=None,fh=30,big=False,porch=None):
    ov=4; WW,HH=w*T,h*T+8; im=Image.new('RGBA',(WW+ov*2,HH+14)); face=Image.new('RGBA',(WW,HH)); 
    dc=(w//2)*T+8
    if kind=='v':
        gh=int(WW*.36); wall_front(face,w,h,fh+gh,style)
        fb=Image.new('RGBA',im.size); fb.paste(face,(ov,14)); 
        yb=HH+14-fh; rx=WW//2+ov
        yf=lambda x: yb-gh+ abs(x-rx)*gh/(WW/2+ov)
        # corta a parede acima da empena
        p=fb.load()
        for x in range(im.width):
            for y in range(0,int(yf(x))): p[x,y]=(0,0,0,0)
        im=fb; top=14-10
        slope(im,[(0,top+gh*.6),(rx,top),(rx,yb-gh),(0,yb)],1.0,sh); slope(im,[(rx+1,top),(im.width,top+gh*.6),(im.width,yb),(rx+1,yb-gh)],.86,sh)
        d=ImageDraw.Draw(im)
        d.line([(rx,top),(rx,yb-gh-6)],fill=(255,255,255),width=2); d.line([rx+2,top+2,rx+2,yb-gh-6],fill=(168,192,210))
        d.line([(0,top+gh*.6),(rx,top),(im.width-1,top+gh*.6)],fill=(120,146,168)); d.line([0,top+gh*.6,0,yb],fill=(120,146,168)); d.line([im.width-1,top+gh*.6,im.width-1,yb],fill=(96,120,142))
        eave(im,0,im.width-1,yf,sh); d=ImageDraw.Draw(im)
        window(d,rx-4,yb-gh//2-2)
    else:
        wall_front(face,w,h,fh,style); im.paste(face,(ov,14)); yb=HH+14-fh; ry=4+int((yb-4)*.34)
        slope(im,[(5,4),(im.width-6,4),(im.width-1,ry),(0,ry)],.88,sh); slope(im,[(0,ry),(im.width,ry),(im.width,yb),(0,yb)],1.0,sh)
        d=ImageDraw.Draw(im)
        d.line([5,4,im.width-6,4],fill=(120,146,168)); d.line([5,4,0,ry],fill=(120,146,168)); d.line([im.width-6,4,im.width-1,ry],fill=(120,146,168))
        d.line([0,ry,im.width,ry],fill=(255,255,255),width=2); d.line([1,ry+2,im.width-2,ry+2],fill=(176,200,216))
        d.line([0,ry,0,yb],fill=(120,146,168)); d.line([im.width-1,ry,im.width-1,yb],fill=(96,120,142))
        eave(im,0,im.width-1,yb,sh); d=ImageDraw.Draw(im)
        for k in range(ndorm):
            cx=int(im.width*(k+1)/(ndorm+1)); y=ry+int((yb-ry)*.42)
            d.rectangle([cx-9,y,cx+8,y+16],fill=(92,60,28),outline=(44,28,14)); window(d,cx-4,y+5)
            d.polygon([(cx-13,y+3),(cx,y-9),(cx+12,y+3)],fill=(236,246,252),outline=(120,146,168)); d.line([cx-12,y+4,cx+11,y+4],fill=sh[1]); d.line([cx-12,y+5,cx+11,y+5],fill=sh[0])
    # manchas onde a neve escorregou
    d=ImageDraw.Draw(im); base=im.height
    cx=dc+ov; doorway(d,cx,base-1,big)
    n=(w-1)//2
    xs=wins if wins is not None else [ov+T*i+4+ (0) for i in range(w) if abs(ov+T*i+8-cx)>18 and (i+w//2)%2==0]
    for x in xs: window(d,int(x),base-19 if fh<34 else base-20)
    if chim: chimney(d,int(chim[0]*im.width),int(chim[1]*im.height))
    return im
def put(im,k,dy=0): 
    x,y,w,h=B[k]; img.alpha_composite(im,(x*T-(im.width-w*T)//2,(y+h)*T-im.height+dy))
base=img.copy()
EX={}
EX['alq']=exterior(6,8,'v','taipa',GRY,(.12,.2)); EX['taverna']=exterior(9,8,'h','taipa',RED,(.78,.02),ndorm=2,fh=34,big=True)
EX['padaria']=exterior(6,6,'h','taipa',RED,(.72,.02)); EX['pescador']=exterior(6,5,'h','logs',BLU,(.15,.02),fh=26)
EX['runista']=exterior(7,6,'h','logs',PUR,(.12,.02)); EX['familia']=exterior(6,6,'v','logs',BRW,(.75,.3),fh=26)
EX['loja']=exterior(8,7,'v','taipa',RED,(.8,.25),fh=30,big=True); EX['fazenda']=exterior(5,5,'h','logs',STR,(.7,.02),fh=26)
def items(n): return Image.open(A+'sprites/items/'+n+'.png').convert('RGBA')
# detalhes das fachadas
def sign(im,x,y,icon,s=None):
    d=ImageDraw.Draw(im); d.rectangle([x,y,x+15,y+12],fill=(126,82,38),outline=(44,28,14)); 
    ic=items(icon); ic=ic.resize((12,int(12*ic.height/ic.width)),0) ; im.alpha_composite(ic,(x+2,y+6-ic.height//2))
h=EX['runista']; d=ImageDraw.Draw(h)
for x in (10,h.width-16): d.polygon([(x,h.height-26),(x+6,h.height-26),(x+6,h.height-10),(x+3,h.height-13),(x,h.height-10)],fill=(108,52,150),outline=(58,24,86)); d.point([(x+3,h.height-20),(x+3,h.height-19)],fill=(120,220,250))
# templo por fora
def temple(w,h):
    WW,HH=w*T,h*T+8; im=Image.new('RGBA',(WW+8,HH+14)); d=ImageDraw.Draw(im); cx=im.width//2; fh=40; gh=24; yb=im.height-fh
    ST=(200,196,212);DK=(140,136,156);LT=(232,230,240);OL=(70,66,86)
    d.rectangle([4,yb,WW+3,im.height-1],fill=(150,146,166))
    d.rectangle([14,yb+3,WW-7,im.height-8],fill=(112,108,130))
    yf=lambda x: yb-gh+abs(x-cx)*gh/cx
    slope(im,[(0,4+gh*.6),(cx,4),(cx,yb-gh),(0,yb)],1.0,None); slope(im,[(cx+1,4),(im.width,4+gh*.6),(im.width,yb),(cx+1,yb-gh)],.86,None)
    d=ImageDraw.Draw(im); d.line([0,4+gh*.6,0,yb],fill=(120,146,168)); d.line([im.width-1,4+gh*.6,im.width-1,yb],fill=(96,120,142)); d.line([(0,4+gh*.6),(cx,4),(im.width-1,4+gh*.6)],fill=(120,146,168)); d.line([cx,4,cx,yb-gh],fill=(255,255,255),width=2)
    d.polygon([(0,yb),(cx,yb-gh),(im.width-1,yb)],fill=LT,outline=OL); d.polygon([(14,yb-3),(cx,yb-gh+6),(im.width-15,yb-3)],fill=ST,outline=DK)
    d.line([(0,yb-1),(cx,yb-gh-1),(im.width-1,yb-1)],fill=(222,178,64)); d.ellipse([cx-5,yb-13,cx+4,yb-4],fill=(222,178,64),outline=(120,86,20)); d.rectangle([cx-2,yb-10,cx+1,yb-7],fill=(120,226,250))
    d.rectangle([0,yb,im.width-1,yb+5],fill=LT,outline=OL); d.line([1,yb+4,im.width-2,yb+4],fill=(222,178,64))
    # porta aberta com o cristal
    d.rectangle([cx-13,yb+9,cx+12,im.height-7],fill=(36,30,52),outline=(222,178,64)); d.rectangle([cx-9,yb+14,cx+8,im.height-7],fill=(74,52,72)); d.polygon([(cx,yb+13),(cx+4,yb+19),(cx,yb+25),(cx-4,yb+19)],fill=(110,220,250),outline=(230,250,255))
    for x in (cx-34,cx+27): window(d,x,yb+13,7,12)
    for x in (5,23,im.width-31,im.width-13):
        d.rectangle([x,yb+6,x+7,im.height-7],fill=LT,outline=OL); d.line([x+5,yb+7,x+5,im.height-8],fill=DK); d.rectangle([x-1,yb+6,x+8,yb+8],fill=(222,178,64),outline=OL); d.rectangle([x-1,im.height-9,x+8,im.height-7],fill=ST,outline=OL)
    for j in range(3): d.rectangle([2-j,im.height-7+j*2,im.width-3+j,im.height-5+j*2],fill=shade(LT,1-.08*j)); d.line([2-j,im.height-5+j*2,im.width-3+j,im.height-5+j*2],fill=DK)
    d.rectangle([cx-9,im.height-7,cx+8,im.height-1],fill=(150,38,48)); d.line([cx-9,im.height-7,cx-9,im.height],fill=(222,178,64)); d.line([cx+8,im.height-7,cx+8,im.height],fill=(222,178,64))
    return im
EX['templo']=temple(8,8)
# forja: telhado atrás, frente aberta com o forno
def forge(w,h):
    WW,HH=w*T,h*T; im=Image.new('RGBA',(WW+8,HH+14)); fl=cut(12,9,4,2)
    for x in range(w): im.paste(cut(12.3,9.1),(4+x*T,HH+14-T)); im.paste(cut(12.3,9.1),(4+x*T,HH+14-2*T))
    d=ImageDraw.Draw(im); y0=HH+14-2*T-20
    wf=Image.new('RGBA',(WW,40)); wall_front(wf,w,2,22,'pedra'); im.paste(wf.crop((0,18,WW,40)),(4,y0))
    fo=tiles.crop((208,102,227,125)); im.paste(fo,(4+WW//2-9,y0-2)); 
    yb=y0+1; ry=22
    slope(im,[(5,4),(im.width-6,4),(im.width-1,ry),(0,ry)],.88,None); slope(im,[(0,ry),(im.width,ry),(im.width,yb),(0,yb)],1.0,None)
    d=ImageDraw.Draw(im); d.line([5,4,im.width-6,4],fill=(120,146,168)); d.line([5,4,0,ry],fill=(120,146,168)); d.line([im.width-6,4,im.width-1,ry],fill=(120,146,168)); d.line([0,ry,im.width,ry],fill=(255,255,255),width=2); d.line([0,ry,0,yb],fill=(120,146,168)); d.line([im.width-1,ry,im.width-1,yb],fill=(96,120,142))
    eave(im,0,im.width-1,yb,GRY); d=ImageDraw.Draw(im)
    for x in (4,im.width-9): d.rectangle([x,yb+2,x+4,im.height-1],fill=(110,72,30),outline=(44,28,14))
    chimney(d,WW//2,0)
    # ferramentas na parede
    for x in (16,22,28): d.line([x,y0+9,x,y0+17],fill=(120,80,38)); d.rectangle([x-1,y0+7,x+1,y0+9],fill=(170,176,186))
    an=tiles.crop((224,130,241,144)); ap=an.load(); 
    for j in range(an.height):
        for i in range(an.width):
            c=ap[i,j]
            if c[0]>c[2]+8 and c[0]<125 and c[0]-c[2]<35: ap[i,j]=(0,0,0,0)
    im.alpha_composite(an,(68,im.height-18))
    return im
EX['forja']=forge(6,5)
order=sorted(B,key=lambda k:B[k][1]+B[k][3])
def stall(x,y):
    """banca do Avaliador"""
    im=Image.new('RGBA',(48,42)); d=ImageDraw.Draw(im)
    d.rectangle([2,14,4,40],fill=(110,72,30)); d.rectangle([43,14,45,40],fill=(110,72,30)); d.rectangle([3,16,44,27],fill=(62,40,20))
    for i in range(6): d.polygon([(i*8,4),(i*8+7,4),(i*8+7,17),(i*8+4,20),(i*8,17)],fill=(158,44,40) if i%2 else (224,214,190))
    d.rectangle([0,1,47,6],fill=(236,246,252)); d.line([0,7,47,7],fill=(150,178,198))
    d.rectangle([1,28,46,40],fill=(126,82,38),outline=(44,28,14)); d.rectangle([1,28,46,31],fill=(166,112,56),outline=(44,28,14)); 
    for i in range(9,46,8): d.line([i,32,i,39],fill=(88,54,24))
    for i,c in ((6,(110,220,250)),(12,(230,70,80)),(33,(240,200,80)),(39,(120,220,110))): d.rectangle([i,26,i+2,28],fill=c); d.point((i,26),fill=(255,255,255))
    img.alpha_composite(im,(x,y))
# --- horta
def garden():
    X,Y,w,h=35,31,5,6; d=ImageDraw.Draw(img)
    for r in range(5):
        y=Y*T+4+r*17; d.rounded_rectangle([X*T+4,y,(X+w)*T-6,y+10],3,fill=(66,48,30),outline=(44,30,18))
        for x in range(X*T+8,(X+w)*T-10,9):
            d.line([x+2,y+3,x+2,y+7],fill=(40,104,44)); d.line([x,y+4,x+4,y+4],fill=(70,152,62)); d.point([(x,y+3),(x+4,y+3)],fill=(110,190,90)); 
            if (x+r)%3==0: d.rectangle([x+1,y+6,x+3,y+8],fill=(214,110,40))
            if (x*r)%4==1: d.point([(x+1,y+3),(x+3,y+2),(x+2,y+2)],fill=(240,248,252))
    def post(x,y): d.rectangle([x,y,x+2,y+9],fill=(126,82,38),outline=(66,40,18)); d.line([x,y-1,x+2,y-1],fill=(244,250,254))
    x0,x1,y0,y1=X*T-5,(X+w)*T-1,Y*T-7,(Y+h)*T-1
    for y in (y0,y1):
        for yy in (y+3,y+6): d.line([x0,yy,x1,yy],fill=(104,66,30))
        for x in range(x0,x1+1,11): post(x,y)
    for x in (x0,x1):
        for y in range(y0,y1,11):
            if x==x1 and Y*T+30<y<Y*T+62: continue
            post(x,y)
# --- peças soltas
def rawcut(box,keep):
    im=tiles.crop(box); p=im.load()
    for j in range(im.height):
        for i in range(im.width):
            if not keep(p[i,j]): p[i,j]=(0,0,0,0)
    return im
wood=lambda c:c[0]>c[2]+18 and c[0]<190
benchL=rawcut((230,179,241,205),wood); benchR=rawcut((287,179,300,205),wood)
def campfire(x,y):
    d=ImageDraw.Draw(img); img.alpha_composite(benchL,(x-30,y-12)); img.alpha_composite(benchR,(x+18,y-12))
    for a in range(0,360,40):
        px,py=x+10*math.cos(math.radians(a)),y+6*math.sin(math.radians(a)); d.rectangle([px-2,py-2,px+2,py+1],fill=(112,114,120),outline=(62,64,70))
    d.line([x-6,y+2,x+6,y-1],fill=(92,58,26),width=2); d.line([x-6,y-1,x+6,y+2],fill=(116,74,34),width=2)
    d.polygon([(x-5,y+1),(x-4,y-6),(x-1,y-3),(x,y-12),(x+3,y-5),(x+5,y-7),(x+5,y+1)],fill=(232,96,28)); d.polygon([(x-3,y+1),(x-1,y-4),(x+1,y-7),(x+3,y+1)],fill=(252,190,60)); d.rectangle([x-1,y-1,x,y+1],fill=(255,244,190))
q=Image.open(A+'environment/custom_tiles/james_quadro.png').convert('RGBA')
def barrel(x,y):
    d=ImageDraw.Draw(img); d.rounded_rectangle([x,y,x+8,y+11],2,fill=(120,76,34),outline=(50,30,14)); d.line([x+1,y+3,x+7,y+3],fill=(150,150,158)); d.line([x+1,y+8,x+7,y+8],fill=(150,150,158)); d.line([x+2,y+1,x+6,y+1],fill=(240,248,252)); d.line([x+4,y+4,x+4,y+7],fill=(92,56,24))
# --- interiores
def shelfk(k): return tiles.crop((304+16*k,288,320+16*k,304))
bed=tiles.crop((160,112,176,137)); oven=tiles.crop((208,102,227,125)); tab=tiles.crop((129,177,159,190)); chest=items('chest')
def nogray(im):
    p=im.load()
    for y in range(im.height):
        for x in range(im.width):
            c=p[x,y]
            if max(c[:3])<112 and max(c[:3])-min(c[:3])<9: p[x,y]=(0,0,0,0)
    return im
bed,tab=nogray(bed),nogray(tab)
tp=tab.load()
for x in range(30):
    for y in range(0,5): tp[x,y]=(60,34,22,255) if y==0 or x in(0,29) else ((112,68,42,255) if (x+y*2)%7 else (96,56,34,255))
def bar(im,x,y,n=1): 
    for i in range(n): im.alpha_composite(tab,(x+i*30,y))
def barr(im,x,y):
    global img
    o=img; img=im; barrel(x,y); img=o
def rug(im,x,y,w,h,c,e): d=ImageDraw.Draw(im); d.rectangle([x,y,x+w,y+h],fill=c,outline=e); d.rectangle([x+3,y+3,x+w-3,y+h-3],outline=e)
def mug(im,x,y): d=ImageDraw.Draw(im); d.rectangle([x,y,x+2,y+3],fill=(214,160,60)); d.line([x,y,x+2,y],fill=(255,250,236))
SOLID={}  # casas ocupadas por dentro de cada construção
class Casa:
    """interior de uma casa: `lo` fica no chão, `hi` passa por cima de quem está atrás do móvel"""
    def __init__(s,k,floor):
        s.k=k; s.x,s.y,s.w,s.h=B[k]; s.lo=interior(s.w,s.h,floor); s.hi=Image.new('RGBA',s.lo.size)
        f=(s.h-1)*T+8; s.hi.paste(s.lo.crop((0,f-9,s.lo.width,f)),(0,f-9)); s.solid=set()
    def put(s,im,x,y,cy=None):
        """desenha em pixels; cy = linha em que o móvel está apoiado (o que passa dela vai para `hi`)"""
        if cy is None: s.lo.alpha_composite(im,(x,y)); return
        t=Image.new('RGBA',s.lo.size); t.alpha_composite(im,(x,y)); c=cy*T+8
        s.hi.alpha_composite(t.crop((0,0,t.width,c)),(0,0)); s.lo.alpha_composite(t.crop((0,c,t.width,t.height)),(0,c))
    def shelf(s,k,cx): s.lo.paste(shelfk(k),(cx*T,8))
    def oven(s,cx): s.lo.paste(oven,(cx*T-2,5)); s.solid.add((cx,0))
    def table(s,cx,cy,n=2,on=()):
        """balcão de n casas; on = (nome do item, pixels a partir da esquerda) ou 'mug'"""
        w=n*T-2; t=Image.new('RGBA',(w,tab.height)); m=tab.crop((8,0,22,tab.height))
        for x in range(14,w-14,14): t.paste(m,(x,0))
        t.paste(tab.crop((0,0,15,tab.height)),(0,0)); t.paste(tab.crop((15,0,30,tab.height)),(w-15,0))
        X,Y=cx*T+1,cy*T+8+2; s.put(t,X,Y,cy)
        for name,dx in on:
            if name=='mug':
                g=Image.new('RGBA',(3,4)); mug(g,0,0); s.put(g,X+dx,Y-1,cy)
            else:
                i=items(name); i=i.crop(i.getbbox()); s.put(i,X+dx,Y+5-i.height,cy)
        for j in range(n): s.solid.add((cx+j,cy))
    def bed(s,cx,cy): s.put(bed,cx*T,cy*T+8); s.solid|={(cx,cy),(cx,cy+1)}
    def barrel(s,cx,cy,dx=3): barr(s.lo,cx*T+dx,cy*T+8+(2 if cy<s.h-2 else -5)); s.solid.add((cx,cy))
    def stool(s,cx,cy,dx=5):
        d=ImageDraw.Draw(s.lo); x,y=cx*T+dx,cy*T+8+1; d.ellipse([x,y,x+6,y+4],fill=(150,98,46),outline=(60,36,16)); d.line([x+1,y+5,x+1,y+6],fill=(60,36,16)); d.line([x+5,y+5,x+5,y+6],fill=(60,36,16))
    def rug(s,cx,cy,w,h,c,e): rug(s.lo,cx*T+3,cy*T+8+3,w*T-7,h*T-7,c,e)
INT={}
c=INT['taverna']=Casa('taverna',floorW)
for k,x in ((0,1),(4,2),(2,6),(0,7)): c.shelf(k,x)
c.oven(4)
for x in (1,2,6,7): barr(c.lo,x*T+4,12)
c.table(1,2,3,(('mug',4),('meat_pie',10),('mug',28),('james_food_steamed_fish',32)))
for x in (1,2,3): c.stool(x,3)
c.table(6,2,2,(('mug',5),('mug',20))); c.stool(6,3); c.stool(7,3)
c.table(1,5,2,(('mug',4),('pasty',12))); c.stool(1,6); c.stool(2,6)
c.table(6,5,2,(('mug',5),('mug',21))); c.stool(6,6); c.stool(7,6)
c.rug(3,4,3,2,(130,40,40),(206,164,72))
c=INT['padaria']=Casa('padaria',floorS)
c.shelf(0,1); c.oven(2); c.shelf(4,4)
for y,n in ((8,'ration'),(15,'pasty')): it=items(n); c.lo.alpha_composite(it.resize((12,8),0),(18,y))
c.table(1,2,3,(('pasty',0),('ration',15),('pumpkin_pie',30))); c.barrel(1,4); c.barrel(4,4)
c=INT['pescador']=Casa('pescador',floorW)
c.shelf(0,1); c.lo.alpha_composite(items('fishing_spear'),(18,9)); c.bed(3,1); c.bed(4,1); c.table(1,2,2,(('james_food_steamed_fish',8),)); 
c=INT['familia']=Casa('familia',floorW)
c.shelf(2,1); c.oven(2); c.bed(3,1); c.bed(4,1); c.bed(4,3); c.rug(1,2,2,2,(60,84,130),(150,170,200)); c.table(1,4,2,(('mug',4),('pasty',12)))
c=INT['fazenda']=Casa('fazenda',floorW)
c.shelf(4,1); c.bed(3,1); c.table(1,2,2,(('seed_sungrass',3),('seed_sungrass',16))); c.barrel(1,1)
c=INT['alq']=Casa('alq',floorS)
c.lo.paste(tiles.crop((128,96,176,112)),(T,8)); c.lo.paste(tiles.crop((128,96,144,112)),(4*T,8))
c.lo.alpha_composite(nogray(tiles.crop((128,112,160,127))),(T,24)); c.solid|={(1,1),(2,1)}; c.bed(4,1)
t3=tiles.crop((129,175,159,190)); t3=nogray(t3); c.put(t3,T+1,4*T+8,4); c.solid|={(1,4),(2,4)}; c.barrel(1,6); c.barrel(4,6)
c=INT['runista']=Casa('runista',floorR)
c.lo.paste(tiles.crop((64,336,144,384)),(T,8)); c.solid|={(1,1),(2,1),(4,1),(5,1),(3,2)}
c=INT['loja']=Casa('loja',floorW)
c.lo.paste(tiles.crop((304,288,384,304)),(T,8)); c.shelf(0,6); barr(c.lo,6*T+4,12)
c.table(1,3,2,(('potion_crimson',2),('potion_azure',10),('potion_golden',18))); c.table(5,3,2,(('scroll_kaunan',1),('scroll_sowilo',15)))
c.rug(3,3,2,2,(130,40,40),(206,164,72)); c.barrel(1,5); c.barrel(6,5); c.table(1,1,1); c.barrel(6,1)
# templo: o piso, o altar, as colunas e o tapete do templo antigo, um pouco mais largos
def temple_in():
    c=Casa.__new__(Casa); c.k='templo'; c.x,c.y,c.w,c.h=B['templo']; c.solid=set(); c.lo=Image.new('RGBA',(8*T,8*T+8)); c.hi=Image.new('RGBA',c.lo.size); d=ImageDraw.Draw(c.lo)
    OL=(30,24,38); WL=(150,146,166); WT=(200,196,212); old=comp
    d.rectangle([0,0,127,135],fill=WL,outline=OL); d.rectangle([1,1,126,6],fill=WT); d.rectangle([1,1,6,134],fill=WT); d.rectangle([121,1,126,134],fill=WT)
    rows=[25,26,27,28,27,28]
    for j,r in enumerate(rows):
        y=T+8+j*T
        L=old.crop((160,r*T,200,r*T+T)); R=old.crop((200,r*T,240,r*T+T)); 
        c.lo.paste(L,(T,y)); c.lo.paste(R,(T+56,y)); m=old.crop((196,r*T,204,r*T+T)); c.lo.paste(m,(T+40,y)); c.lo.paste(m,(T+48,y))
    d.line([T-1,T+8,T-1,7*T+8],fill=OL); d.line([7*T,T+8,7*T,7*T+8],fill=OL); d.line([T-1,T+7,7*T,T+7],fill=(222,178,64)); d.line([T-1,T+6,7*T,T+6],fill=OL)
    for x in (30,52,73,95): d.rectangle([x,10,x+3,19],fill=(120,226,250),outline=OL)
    f=7*T+8; d.rectangle([0,f-9,127,f],fill=WT,outline=OL); d.rectangle([0,f,127,f+15],fill=WL,outline=OL); d.line([1,f-2,126,f-2],fill=(222,178,64))
    c.lo.paste((112,108,130,255),(3*T,f-8,5*T,f+16)); d.rectangle([3*T+6,f-9,5*T-7,f+15],fill=(150,38,48)); 
    for x in (3*T+6,5*T-7): d.line([x,f-9,x,f+15],fill=(222,178,64))
    for x in (3*T-1,5*T): d.line([x,f-9,x,f+15],fill=OL)
    c.hi.paste(c.lo.crop((0,f-9,3*T,f)),(0,f-9)); c.hi.paste(c.lo.crop((5*T,f-9,128,f)),(5*T,f-9))
    return c
INT['templo']=temple_in()
# --- mapa de casas: '.' livre; o resto é sólido e diz o que é
G=[['a']*W for _ in range(H)]
for y in range(H):
    for x in range(W):
        if inside(x,y): G[y][x]='.'
        if (x,y) in path: G[y][x]='p'
for x,y in TREES: 
    if 0<=x<W and 0<=y<H and G[y][x]=='.': G[y][x]='a'
for x,y in GATES: G[y][x]='.'
for y in range(43,H): G[y][25]=G[y][26]='.'; G[y][24]=G[y][27]='a'
for x in range(48,W): G[18][x]=G[19][x]='.'; G[17][x]=G[20][x]='a'
import json,subprocess
J=A+'dungeon/dungeon.json'
old=json.loads(subprocess.check_output(['git','show','e1a1c564a:'+J]))['dungeon']['Town']['custom_layout']
for y in range(0,9):
    for x in range(20,32): G[y+1][x+14]='.' if old['map'][x+32*y] in (1,8) else 'r'
def mark(x,y,w,h,ch):
    for j in range(h):
        for i in range(w): G[y+j][x+i]=ch
# --- desenho final
base=img.copy(); hiimg=Image.new('RGBA',img.size)
def both(im,x,y,row):
    """peça apoiada na linha `row`: o que passa para cima dela cobre quem está atrás"""
    t=Image.new('RGBA',img.size); t.alpha_composite(im,(x,y)); c=row*T
    hiimg.alpha_composite(t.crop((0,0,t.width,c)),(0,0)); img.alpha_composite(t.crop((0,c,t.width,t.height)),(0,c))
def fence2():
    for x,y in sorted(path,key=lambda c:c[1]):
        s=(x,y+1) in path; img.alpha_composite(V if s else F,(x*T,y*T))
        if (x,y-1) not in path:
            st=S.copy(); q_=st.load()
            for dx,i in ((-1,0),(1,15)):
                if (x+dx,y) not in path:
                    for j in range(8): q_[i,j]=(0,0,0,0)
            hiimg.alpha_composite(st,(x*T,y*T-8))
fence2(); garden(); mark(35,31,5,6,'h')
def post(x,y,h=26):
    """poste alto do portão, com neve e uma tocha"""
    im=Image.new('RGBA',(12,h+6)); d=ImageDraw.Draw(im)
    d.rectangle([2,4,9,h+5],fill=(110,72,30),outline=(44,28,14)); d.line([4,6,4,h+3],fill=(142,96,44)); d.line([8,6,8,h+3],fill=(78,48,20))
    d.rectangle([1,2,10,4],fill=(236,246,252),outline=(150,178,198)); d.line([2,1,9,1],fill=(246,251,255))
    d.rectangle([5,h-9,6,h-5],fill=(60,36,16)); d.rectangle([4,h-13,7,h-10],fill=(232,96,28)); d.rectangle([5,h-12,6,h-11],fill=(255,214,112))
    both(im,x,y-h-6,(y-1)//T)
def beam(x0,x1,y):
    d=ImageDraw.Draw(hiimg); d.rectangle([x0,y,x1,y+5],fill=(126,82,38),outline=(44,28,14)); d.line([x0+1,y+1,x1-1,y+1],fill=(166,112,56)); d.rectangle([x0-1,y-3,x1+1,y-1],fill=(236,246,252)); d.line([x0-1,y-4,x1+1,y-4],fill=(150,178,198))
# portão do sul (casas 25 e 26, linha 42) e do leste (coluna 47, linhas 18 e 19)
post(24*T+5,43*T,30); post(27*T-1,43*T,30); beam(24*T+4,27*T+12,42*T-14)
img.paste(base.crop((47*T,18*T,48*T,20*T)),(47*T,18*T)); post(47*T+2,18*T+2,26); post(47*T+2,20*T+12,26)
FR={}
for k in order:
    x,y,w,h=B[k]; shadow_under(x*T,y*T,w*T,h*T)
    if k=='forja':
        e=EX[k]; X,Y=x*T-4,(y+h)*T-e.height; c=e.height-2*T-3
        img.alpha_composite(e,(X,Y)); hiimg.alpha_composite(e.crop((0,0,e.width,c)),(X,Y))
        for px in (4,e.width-9): hiimg.alpha_composite(e.crop((px,c,px+5,e.height)),(X+px,Y+c))
        mark(x,y,w,3,'w'); G[11][19]='m'; continue
    c=INT[k]; mark(x,y,w,h,'w'); mark(x+1,y+1,w-2,h-2,'.')
    for a,b in c.solid: G[y+b][x+a]='w' if b==0 else 'm'
    G[y+h-1][x+w//2]='d'
    if k=='templo':
        G[y+h-1][x+3]='d'
        for a,b in ((1,1),(6,1),(1,3),(6,3),(1,5),(6,5),(2,1),(3,1),(4,1),(5,1)): G[y+b][x+a]='m'
    under=img.convert('RGB').convert('RGBA').crop((x*T-4,(y+h)*T-EX[k].height,(x+w)*T+4,(y+h)*T))
    img.alpha_composite(c.lo,(x*T,y*T-8)); hiimg.alpha_composite(c.hi,(x*T,y*T-8))
    # onde o telhado é vazado e o interior apareceria, vai o chão de fora
    e=EX[k]; m=Image.new('L',e.size,0); m.paste(c.lo.getchannel('A').point(lambda v:255 if v else 0),(4,e.height-h*T-8))
    ground=Image.new('RGBA',e.size); ground.paste(under,(0,0),m); ground.alpha_composite(e); FR[k]=ground
for i in range(3): barrel(32*T+3+i*9,12*T+3)
barrel(32*T+8,11*T+9); mark(32,12,2,1,'b')
o=img; img=Image.new('RGBA',o.size); stall(31*T,23*T-42); st=img; img=o; both(st,0,0,21); mark(31,21,3,2,'b')
campfire(26*T+8,19*T+7); G[19][26]='f'; G[19][24]=G[19][28]='b'
both(q,29*T,16*T,16); mark(29,16,2,2,'q')
for x,y,c in ((5,34,(255,150,60)),(13,34,(110,220,250)),(5,31,(110,220,250))):
    X,Y=x*T+3,y*T+7; d=ImageDraw.Draw(img); d.rounded_rectangle([X,Y-6,X+9,Y+8],4,fill=(104,108,118),outline=(52,54,62)); d.line([X+3,Y-3,X+3,Y+4],fill=c); d.line([X+3,Y-3,X+6,Y],fill=c); d.line([X+6,Y,X+3,Y+2],fill=c); G[y][x]='s'
d=ImageDraw.Draw(hiimg); d.line([9*T+3,23*T+10,8*T+2,22*T+14],fill=(130,88,40)); d.line([8*T+2,22*T+14,8*T-2,24*T+2],fill=(230,240,246)); G[24][7]=G[24][8]='g'
img=img.convert('RGB').convert('RGBA')
# --- pessoas e saídas: tudo tem de ter caminho a partir da praça
ARRIVE=(24,20); EXIT=(42,4); ROADS=((25,47),(26,47),(52,18),(52,19))  # a borda do mapa nunca é pisável
PEOPLE=dict(Portal=(20,17),Runist=(9,30),Smith=(18,11),Baker=(42,13),Innkeeper=(25,6),Appraiser=(32,23),alchemist=(11,9),Elder=(22,22),Man=(29,13),Woman=(32,37),Boy=(24,17),Girl=(19,23),Fisher=(9,23),Farmer=(40,33),Dog=(20,24),Chicken1=(33,15),Chicken2=(32,16),Chicken3=(34,14),Priestess=(22,32),Shopkeeper=(39,23),guard1=(35,11),guard2=(38,11))
seen={ARRIVE}; todo=[ARRIVE]
while todo:
    x,y=todo.pop()
    for i in (-1,0,1):
        for j in (-1,0,1):
            n=(x+i,y+j)
            if 0<=n[0]<W and 0<=n[1]<H and n not in seen and G[n[1]][n[0]] in '.d': seen.add(n); todo.append(n)
for k,p in list(PEOPLE.items())+[('saida',EXIT)]+[('estrada',r_) for r_ in ROADS]: assert p in seen,(k,p,G[p[1]][p[0]])
lost=[(x,y) for y in range(H) for x in range(W) if G[y][x]=='.' and (x,y) not in seen]
for x,y in lost: G[y][x]='a' if not any(X<=x<X+w and Y<=y<Y+h for X,Y,w,h in B.values()) and not(x>=34 and y<10) else 'm' if y>10 else 'r'
D=A+'dungeon/'; img.convert('RGB').save(D+'Vila_tiles.png',optimize=True); hiimg.save(D+'Vila_walls.png',optimize=True)
open(D+'Vila_mapa.txt','w').write('\n'.join(''.join(r_) for r_ in G)+'\n')
rows=(('taverna','alq','templo','loja'),('runista','padaria','familia','pescador','fazenda')); sheet=Image.new('RGBA',(sum(FR[k].width for k in rows[0]),max(FR[k].height for k in rows[0])+max(FR[k].height for k in rows[1]))); Y=0
for r_ in rows:
    X=0
    for k in r_: sheet.paste(FR[k],(X,Y)); print('\t\t{%d, %d, %d, %d, %d, %d}, //%s'%(*B[k],X,Y,k)); X+=FR[k].width
    Y=max(FR[k].height for k in r_)
sheet.save(D+'Vila_telhados.png',optimize=True)
# --- dungeon.json: só troca a parte da vila, no mesmo formato
raw=subprocess.check_output(['git','show','e1a1c564a:'+J]).decode(); full=json.loads(raw); t=full['dungeon']['Town']; c=t['custom_layout']
c['width'],c['height'],c['view_distance']=W,H,20; c['map']=[1 if ch in '.d' else 23 for r_ in G for ch in r_]; c['map'][EXIT[0]+EXIT[1]*W]=8
c['entrances']=[dict(x=x,y=y) for x,y in ROADS]; t['entrances']=['surface']*len(ROADS); c['exits']=[dict(x=EXIT[0],y=EXIT[1])]
for it in c['items']: it['x'],it['y']=36+(it['x']-19)%4,24 if it['y']<22 else 22
for m,p in zip(c['mobs'],('Shopkeeper','guard1','guard2')): m['x'],m['y']=PEOPLE[p]
t['visibility']='only_visible'
new=json.dumps(full,indent=2,ensure_ascii=False)
open(J,'w').write(new+('\n' if raw.endswith('\n') else ''))
if len(sys.argv)>1:  # prévia
    a=img.copy(); a.alpha_composite(hiimg); a.save(sys.argv[1]+'/dentro.png')
    for k in FR: x,y,w,h=B[k]; a.alpha_composite(FR[k],(x*T-4,(y+h)*T-FR[k].height))
    a.save(sys.argv[1]+'/fora.png'); s=Image.new('RGBA',a.size); d=ImageDraw.Draw(s)
    for y in range(H):
        for x in range(W):
            if G[y][x] not in '.d': d.rectangle([x*T,y*T,x*T+15,y*T+15],fill=(255,0,0,90))
    for p in PEOPLE.values(): d.ellipse([p[0]*T+3,p[1]*T+3,p[0]*T+12,p[1]*T+12],fill=(0,0,255,255))
    b=Image.open(sys.argv[1]+'/dentro.png').convert('RGBA'); b.alpha_composite(s); b.save(sys.argv[1]+'/solido.png')
