"""Peças para montar as vilas (Carn Dubh, Caer Rhew, Camulodun e Emain Ard), no mesmo jeito da vila inicial grande
(tools/make_vila_maior.py): casas de 16 pixels vistas de frente, telhado inteiro, luz de cima e da esquerda.
Cada peça é uma imagem transparente apoiada na última linha; `Vila.put` põe no mapa pela base."""
import math, random, os
import numpy as np
from PIL import Image, ImageDraw, ImageFilter
T=16
A=os.path.join(os.path.dirname(__file__),'..','..','core/src/main/assets/')
def load(n): return Image.open(A+n).convert('RGBA')
def sh(c,k): return tuple(max(0,min(255,int(v*k))) for v in c[:3])+(255,)
def mix(a,b,t): return tuple(int(a[i]*(1-t)+b[i]*t) for i in range(3))+(255,)
def new(w,h): return Image.new('RGBA',(int(w),int(h)))
# --------------------------------------------------------------- texturas
_old=load('dungeon/Town_tiles.png')
def _dirt():
    L=[]
    for y in range(32):
        for x in range(32):
            if not((17<=y<=23 and 11<=x<=14) or (14<=y<=15 and 16<=x<=29)): continue
            t=_old.crop((x*T,y*T,x*T+T,y*T+T)); px=list(t.getdata())
            if all(p[3]>0 and 40<p[0]<135 and p[0]>p[2] for p in px): L.append(np.array(t.convert('L')).astype(float))
    return L
DIRT=_dirt()
def ground(W,H,ramp,seed=1):
    """chão com o grão da terra do jogo, pintado com `ramp` (do escuro ao claro)"""
    r=random.Random(seed); o=np.zeros((H*T,W*T))
    for y in range(H):
        for x in range(W): o[y*T:y*T+T,x*T:x*T+T]=r.choice(DIRT)
    lo,hi=np.percentile(o,3),np.percentile(o,97); k=np.clip((o-lo)/(hi-lo),0,.999)
    R=np.array([c[:3]+(255,) for c in ramp],dtype=np.uint8); return Image.fromarray(R[(k*len(ramp)).astype(int)],'RGBA')
def noise(w,h,s,seed):
    r=np.random.RandomState(seed); n=Image.fromarray(r.randint(0,256,(h//s+3,w//s+3)).astype(np.uint8)); return np.array(n.resize((w,h),Image.BICUBIC)).astype(float)
def _cells(u,v,s,seed,jit=.75):
    """pedras irregulares: devolve (número da pedra, distância até a junta)"""
    r=np.random.RandomState(seed); N=211; J=r.rand(N,N,2)
    gu,gv=np.floor(u/s).astype(int),np.floor(v/s).astype(int); b1=np.full(u.shape,1e9); b2=b1.copy(); idn=np.zeros(u.shape,int)
    for a in (-1,0,1):
        for b in (-1,0,1):
            cu,cv=gu+a,gv+b; j=J[cu%N,cv%N]; d=np.hypot(u-(cu+.5+(j[...,0]-.5)*jit)*s,v-(cv+.5+(j[...,1]-.5)*jit)*s)
            n=d<b1; b2=np.where(n,b1,np.minimum(b2,d)); idn=np.where(n,(cu%N)*N+cv%N,idn); b1=np.where(n,d,b1)
    return idn,b2-b1
def _paint(idn,e,pal,seed,joint,j=1.1):
    r=np.random.RandomState(seed); pick=r.randint(0,len(pal),211*211+1); P=np.array([c[:3] for c in pal],float); o=P[pick[idn]]
    up=np.roll(e,1,0)<j; dn=np.roll(e,-1,0)<j; o[up]=np.minimum(255,o[up]*1.13); o[dn]*=.86; o[e<j]=joint[:3]
    return Image.fromarray(np.dstack([o.astype(np.uint8),np.full(e.shape,255,np.uint8)]),'RGBA')
def cobble(w,h,pal,joint,s=9,seed=3):
    y,x=np.mgrid[0:h,0:w].astype(float); i,e=_cells(x,y*1.15,s,seed); return _paint(i,e,pal,seed,joint)
def rings(rx,ry,pal,joint,s=11,seed=4):
    """praça redonda de pedra, em anéis"""
    w,h=2*rx,2*ry; y,x=np.mgrid[0:h,0:w].astype(float); X=(x-rx+.5); Y=(y-ry+.5)*rx/ry; d=np.hypot(X,Y); a=(np.arctan2(Y,X)+math.pi)/(2*math.pi)
    k=np.floor(d/s).astype(int); n=np.maximum(1,np.round(2*math.pi*(k+.5)*s/(s*1.55)).astype(int)); u=(a*n+(k%2)*.5)%n; c=np.floor(u).astype(int)
    idn=(k*53+c*17)%(211*211); e=np.minimum(np.minimum(d%s,s-d%s)*1.0,np.minimum(u%1,1-u%1)*s*1.55)
    im=_paint(idn,e,pal,seed,joint,.8); p=np.array(im); p[d>rx-.5,3]=0; return Image.fromarray(p,'RGBA')
def bricks(w,h,pal,joint,bw=10,bh=6,seed=5,moss=None):
    im=new(w,h); d=ImageDraw.Draw(im); r=random.Random(seed)
    for j,y in enumerate(range(h-bh,-bh,-bh)):
        x=-r.randrange(0,bw)
        while x<w:
            b=bw+r.randint(-2,2); c=r.choice(pal); d.rectangle([x,y,x+b-2,y+bh-2],fill=c[:3]); d.line([x,y,x+b-2,y],fill=sh(c,1.14)[:3]); d.line([x,y+bh-1,x+b-1,y+bh-1],fill=joint[:3]); d.line([x+b-1,y,x+b-1,y+bh-1],fill=joint[:3]); x+=b
    if moss: blotch(im,moss,.22,seed)
    return im
def blotch(im,cols,amount,seed=1,s=7,where=None):
    """manchas (musgo, neve) por cima do que já está desenhado"""
    n=noise(im.width,im.height,s,seed)*.7+noise(im.width,im.height,3,seed+9)*.3; a=np.array(im); t=np.percentile(n,100*(1-amount)); m=(n>t)&(a[...,3]>200)
    if where is not None: m&=where
    r=np.random.RandomState(seed); pk=r.randint(0,len(cols),n.shape); C=np.array([c[:3] for c in cols]); a[m,:3]=C[pk[m]]
    edge=m&~np.roll(m,-1,0); a[edge,:3]=(a[edge,:3]*.72).astype(np.uint8); im.paste(Image.fromarray(a,'RGBA')); return im
# --------------------------------------------------------------- paletas
INK=(28,22,24)
BLACKSTONE=[(66,68,74),(74,76,82),(58,60,67),(82,84,90)]; BJ=(36,37,43)
GREYSTONE=[(122,124,132),(110,112,121),(134,136,143),(116,120,128)]; GJ=(74,76,84)
ICESTONE=[(104,116,132),(92,104,122),(116,130,146),(98,112,130)]; IJ=(58,68,86)
PINK=[(196,142,138),(184,130,128),(206,154,148),(190,138,132)]; PJ=(138,88,90)
WHITE=[(214,212,216),(202,200,208),(224,222,224),(208,208,216)]; WJ=(156,154,168)
SAND=[(206,190,160),(196,178,148),(216,202,172),(200,186,158)]; SJ=(150,130,104)
SLATE=[(62,66,80),(70,75,90),(54,58,71),(78,83,98)]
CLAY=[(168,76,44),(182,88,50),(154,66,38),(192,100,58)]
WINE=[(112,42,48),(124,50,54),(100,36,42),(136,58,60)]
NAVY=[(48,70,116),(56,80,128),(42,62,104),(66,92,142)]
VIOLET=[(88,58,124),(98,66,138),(78,50,112),(110,76,150)]
WOODR=[(112,76,44),(122,84,50),(100,66,38),(132,94,56)]
THATCH=[(170,142,78),(184,156,90),(156,128,68),(196,170,104)]
DTHATCH=[(128,112,66),(140,124,74),(116,100,58),(150,134,84)]
GOLD=[(214,160,48),(228,178,64),(198,142,38),(240,196,88)]
COPPER=[(82,142,122),(92,154,134),(74,130,112),(108,168,148)]
MOSS=[(74,98,44),(88,112,52),(64,86,38)]; SNOW=[(236,243,250),(226,236,246),(244,249,253)]
LIT=((242,164,58),(255,214,112)); DARKW=((40,46,62),(62,72,92))
# --------------------------------------------------------------- telhado
def roof(im,poly,pal,mat='telha',k=1.0,base=None,seed=0):
    """pinta o polígono: telha (fileiras), palha (fios) ou tábua; base = função x->y da beirada (as fileiras seguem ela)"""
    m=Image.new('L',im.size,0); ImageDraw.Draw(m).polygon([(round(a),round(b)) for a,b in poly],fill=255); M=np.array(m)>0; p=np.array(im); h,w=M.shape
    y,x=np.mgrid[0:h,0:w]; yb=np.array([base(i) for i in range(w)]) if base else np.full(w,max(q[1] for q in poly)); t=(yb[None,:]-y).astype(int)+400
    r=np.random.RandomState(seed+17); tone=r.randint(0,len(pal),(400,400)); C=np.array([c[:3] for c in pal],float)
    if mat=='telha':
        row=t//5; col=(x+(row%2)*3+400)//6; o=C[tone[row%400,col%400]]; f=t%5; g=(x+(row%2)*3+400)%6
        o=np.where((f==0)[...,None],o*.62,o); o=np.where((f==4)[...,None],o*1.16,o); o=np.where(((g==0)&(f>0))[...,None],o*.8,o)
    elif mat=='palha':
        row=(t+r.randint(0,3,(w,))[None,:])//9; o=C[tone[(t//4+x*7)%400,x%400]]; o=np.where((((t+r.randint(0,4,(w,))[None,:])%11)==0)[...,None],o*.66,o)
    else:
        col=x//5; o=C[tone[3,col%400]]; o=np.where((x%5==0)[...,None],o*.68,o); o=np.where((((t+col*13)%23)==0)[...,None],o*.72,o); o=np.where((x%5==1)[...,None],o*1.1,o)
    p[M,:3]=np.clip(o*k,0,255).astype(np.uint8)[M]; p[M,3]=255; im.paste(Image.fromarray(p,'RGBA')); return M
def window(d,x,y,w=8,h=8,lit=LIT,frame=(84,52,24),snow=False):
    d.rectangle([x-1,y-1,x+w,y+h],fill=sh(frame,.5)[:3]); d.rectangle([x,y,x+w-1,y+h-1],fill=lit[0]); d.rectangle([x+1,y+1,x+w-2,y+h//2-1],fill=lit[1])
    d.line([x+w//2-1,y,x+w//2-1,y+h-1],fill=frame); d.line([x,y+h//2,x+w-1,y+h//2],fill=frame); d.line([x-1,y+h+1,x+w,y+h+1],fill=(232,244,250) if snow else sh(frame,1.35)[:3])
def doorway(d,cx,y1,w=8,hh=20,c=(126,78,34),arch=False,step=(150,150,156)):
    if arch: d.pieslice([cx-w,y1-hh-w+2,cx+w-1,y1-hh+w+1],180,360,fill=(40,28,20)); d.pieslice([cx-w+2,y1-hh-w+4,cx+w-3,y1-hh+w],180,360,fill=c)
    d.rectangle([cx-w,y1-hh+(2 if arch else 0),cx+w-1,y1],fill=(40,28,20)); d.rectangle([cx-w+2,y1-hh+2,cx+w-3,y1],fill=c)
    for x in range(cx-w+4,cx+w-3,4): d.line([x,y1-hh+2-(w-4 if arch else 0),x,y1],fill=sh(c,.72)[:3])
    d.rectangle([cx+w-6,y1-9,cx+w-5,y1-8],fill=(232,196,84)); d.rectangle([cx-w+1,y1-1,cx+w-2,y1],fill=step)
def chimney(im,x,y,h=16,pal=GREYSTONE,snow=False):
    b=bricks(10,h,pal,sh(pal[0],.6),6,4,seed=x); im.paste(b,(x,y)); d=ImageDraw.Draw(im); d.rectangle([x-1,y,x+10,y+h],outline=sh(pal[0],.45)[:3]); d.rectangle([x-2,y-1,x+11,y+2],fill=SNOW[0] if snow else sh(pal[0],1.2)[:3],outline=sh(pal[0],.5)[:3]); d.line([x+2,y,x+7,y],fill=(24,22,26))
def facade(w,h,style,pal=None,seed=1,beam=(92,60,28),foot=GREYSTONE):
    """parede da frente, w x h pixels"""
    r=random.Random(seed); im=new(w,h); d=ImageDraw.Draw(im)
    if style in('pedra','tijolo'): im=bricks(w,h,pal or GREYSTONE,sh((pal or GREYSTONE)[0],.62),seed=seed); d=ImageDraw.Draw(im)
    elif style=='toras':
        for y in range(h-1,-1,-6):
            d.rectangle([0,y-5,w,y],fill=(112,74,38)); d.line([0,y-5,w,y-5],fill=(146,102,56)); d.line([0,y-4,w,y-4],fill=(130,88,46)); d.line([0,y,w,y],fill=(58,36,18))
            for _ in range(w//14): x=r.randrange(w); d.line([x,y-2,x+r.randint(2,5),y-2],fill=(88,56,28))
        for x in (0,w-4):
            for y in range(h-1,-1,-6): d.ellipse([x,y-5,x+4,y-1],fill=(176,128,74),outline=(74,46,22))
    elif style=='tabua':
        for x in range(0,w,6):
            c=r.choice([(118,80,42),(108,72,36),(126,88,48)]); d.rectangle([x,0,x+5,h],fill=c); d.line([x,0,x,h],fill=(66,42,20)); d.line([x+1,0,x+1,h],fill=sh(c,1.15)[:3])
    else:
        c=(pal or [(206,186,150)])[0]; d.rectangle([0,0,w,h],fill=c[:3])
        for _ in range(w*h//14): d.point((r.randrange(w),r.randrange(h)),fill=sh(c,r.choice([.93,1.06]))[:3])
        if style=='taipa':
            for x in list(range(0,w-4,T))+[w-3]: d.rectangle([x,0,x+2,h],fill=beam); d.line([x,0,x,h],fill=sh(beam,1.35)[:3])
            d.rectangle([0,max(0,h-17),w,max(0,h-16)],fill=beam)
            for x in range(3,w-T,T*2): d.line([x,h-5,x+12,h-16],fill=beam,width=2)
        else:
            for x in (0,w-3): d.rectangle([x,0,x+2,h],fill=sh(c,.84)[:3])
        im.paste(bricks(w,5,foot,sh(foot[0],.6),8,5,seed),(0,h-5)); d=ImageDraw.Draw(im)
    d.line([0,0,0,h],fill=INK); d.line([w-1,0,w-1,h],fill=INK); d.line([0,h-1,w,h-1],fill=INK)
    return im
def eave(im,x0,x1,yf,pal,snow=False,seed=1):
    d=ImageDraw.Draw(im); r=random.Random(seed); n=0; off=0
    for x in range(int(x0),int(x1)+1):
        y=int(yf(x)) if callable(yf) else yf
        d.point((x,y),fill=sh(pal[0],.5)); d.point((x,y+1),fill=INK+(255,)); d.point((x,y+2),fill=(20,14,14,150)); d.point((x,y+3),fill=(20,14,14,80))
        if snow:
            if n<=0: n=r.randrange(4,10); off=r.randrange(0,4)
            n-=1
            for j in range(4+off): d.point((x,y-3+j-(3-off if off<3 else 0)),fill=SNOW[0]+(255,))
            d.point((x,y-3+4+off-(3-off if off<3 else 0)),fill=(168,192,212,255))
            if x%11==seed%11: d.line([x,y+2,x,y+5],fill=(206,234,250,230))
def house(w,h,kind='h',style='taipa',wall=None,pal=SLATE,mat='telha',fh=30,floors=1,chim=.75,dorm=0,door=True,doorx=None,wins=True,lit=LIT,snow=0,moss=0,beam=(92,60,28),seed=1,doorc=(126,78,34),foot=GREYSTONE,arch=False,litmask=None,winh=8):
    """casa de w x h quadrados. kind 'h': cumeeira deitada; 'v': empena na frente. fh = altura da parede, por andar"""
    ov=4; WW,HH=w*T,h*T+8; fh=fh*floors; top=14+(floors-1)*16; im=new(WW+ov*2,HH+top); yb=im.height-fh; cx=(doorx if doorx is not None else w//2)*T+8+ov; rx=im.width//2
    if kind=='v':
        gh=int(WW*.38); f=facade(WW,fh+gh,style,wall,seed,beam,foot); im.paste(f,(ov,im.height-f.height)); yf=lambda x: yb-gh+abs(x-rx)*gh/(WW/2+ov); a=np.array(im)
        for x in range(im.width): a[:max(0,int(yf(x))),x]=0
        im=Image.fromarray(a,'RGBA'); tp=6; lt=tp+gh*.75
        roof(im,[(0,lt),(rx,tp),(rx,yb-gh),(0,yb)],pal,mat,1.05,yf,seed); roof(im,[(rx,tp),(im.width,lt),(im.width,yb),(rx,yb-gh)],pal,mat,.8,yf,seed+1)
        out=[(0,lt),(rx,tp),(im.width-1,lt)]
        d=ImageDraw.Draw(im); ridge=[rx-1,tp,rx,yb-gh]
    else:
        f=facade(WW,fh,style,wall,seed,beam,foot); im.paste(f,(ov,yb)); tp=4; ry=tp+int((yb-tp)*.36); yf=lambda x: yb
        roof(im,[(6,tp),(im.width-7,tp),(im.width-1,ry),(0,ry)],pal,mat,.78,lambda x:ry,seed); roof(im,[(0,ry),(im.width,ry),(im.width,yb),(0,yb)],pal,mat,1.05,yf,seed+1)
        out=[(0,ry),(6,tp),(im.width-7,tp),(im.width-1,ry)]; d=ImageDraw.Draw(im); ridge=[0,ry-1,im.width-1,ry]
    Mr=np.zeros((im.height,im.width),bool)
    for x in range(im.width): Mr[:int(yf(x)),x]=True
    if moss: blotch(im,MOSS,moss,seed,8,Mr)
    if snow: blotch(im,SNOW,snow,seed,13,Mr)
    d=ImageDraw.Draw(im); o=sh(pal[0],.42)[:3]
    d.rectangle(ridge,fill=SNOW[2] if snow else sh(pal[3],1.2)[:3]); d.line([(a,b) for a,b in out],fill=o); d.line([out[0],(0,yf(0))],fill=o); d.line([out[-1],(im.width-1,yf(im.width-1))],fill=o)
    eave(im,0,im.width-1,yf,pal,snow>0,seed); d=ImageDraw.Draw(im)
    for k in range(dorm):
        x=int(im.width*(k+1)/(dorm+1)); y=ry+int((yb-ry)*.42); d.rectangle([x-9,y,x+8,y+16],fill=beam,outline=INK); window(d,x-4,y+5,lit=lit,snow=snow>0); d.polygon([(x-13,y+3),(x,y-9),(x+12,y+3)],fill=SNOW[0] if snow else pal[3][:3],outline=o); d.line([x-12,y+4,x+11,y+4],fill=pal[0][:3])
    if door: doorway(d,cx,im.height-1,c=doorc,arch=arch)
    n=0
    for fl in range(floors):
        y=im.height-20-fl*(fh//floors)-(winh-8)
        for i in range(w):
            x=ov+i*T+4
            if not wins or (fl==0 and door and abs(x+4-cx)<18) or (i+w//2+(floors>1 and fl==0))%2: continue
            n+=1; l=lit if litmask is None or n in litmask else DARKW; window(d,x,y,8,winh,l,snow=snow>0)
    if kind=='v': window(d,rx-4,yb-gh//2-1,lit=lit if litmask is None else DARKW,snow=snow>0)
    if chim: chimney(im,int(chim*im.width),8 if kind=='h' else 20,pal=foot,snow=snow>0)
    return im
# --------------------------------------------------------------- muralhas e torres
def battlement(w,pal,mh=6,mw=7,gap=5,seed=1):
    """ameias vistas de frente"""
    im=new(w,mh+3); d=ImageDraw.Draw(im); d.rectangle([0,mh,w,mh+2],fill=pal[2][:3]); x=0
    while x<w: d.rectangle([x,0,min(w-1,x+mw-1),mh],fill=pal[2][:3],outline=sh(pal[0],.55)[:3]); d.line([x+1,1,min(w-1,x+mw-2),1],fill=sh(pal[2],1.18)[:3]); x+=mw+gap
    d.line([0,mh+2,w,mh+2],fill=sh(pal[0],.6)[:3]); return im
def wall_h(w,pal,joint,fh=26,walk=9,broken=0,moss=None,snow=False,seed=1):
    """muralha deitada: caminho de cima, ameias e frente. broken = quanto o topo caiu"""
    b=bricks(w,fh,pal,joint,seed=seed,moss=moss); im=new(w,fh+walk+7); d=ImageDraw.Draw(im); d.rectangle([0,6,w,6+walk],fill=sh(pal[1],1.12)[:3]); 
    for x in range(0,w,9): d.line([x,7,x,6+walk],fill=sh(pal[1],.9)[:3])
    if not broken: im.alpha_composite(battlement(w,pal),(0,0))
    im.paste(b,(0,7+walk)); im.alpha_composite(battlement(w,pal),(0,walk-1)) if not broken else None; d=ImageDraw.Draw(im); d.line([0,7+walk,w,7+walk],fill=sh(pal[2],1.2)[:3]); d.line([0,im.height-1,w,im.height-1],fill=INK)
    if broken:
        r=random.Random(seed); a=np.array(im); c=0.0; y=r.uniform(0,broken*.5); tgt=y; X=0
        while X<w:
            n=r.randint(5,13); tgt=max(0,min(broken,tgt+r.uniform(-8,8))); k=int(tgt//3*3)
            a[:k+5,X:X+n]=0; 
            if k+5<im.height: a[k+5:k+7,X:X+n]=sh(pal[2],1.22); 
            a[k+5:,X:X+1,:3]=(a[k+5:,X:X+1,:3]*.7).astype(np.uint8); X+=n
        im=Image.fromarray(a,'RGBA')
    if snow: top=np.array(im)[...,3]>0; f=top&~np.roll(top,4,0); f[:4]=top[:4]; a=np.array(im); a[f]=SNOW[0]+(255,); e=f&~np.roll(f,-1,0); a[e]=(176,200,220,255); im=Image.fromarray(a,'RGBA'); icicles(im,seed,7+walk)
    return im
def icicles(im,seed,y):
    d=ImageDraw.Draw(im); r=random.Random(seed)
    for x in range(3,im.width-3,1):
        if r.random()<.16:
            yy=y+r.randint(0,3)
            if yy<im.height and im.getpixel((x,yy))[3]: n=r.randint(3,10); d.line([x,yy,x,yy+n],fill=(198,232,250)); d.line([x+1,yy,x+1,yy+n//2],fill=(150,200,232))
def wall_v(h,pal,joint,w=14,broken=False,snow=False,seed=1):
    """muralha em pé: só se vê o topo"""
    im=bricks(w,h,[sh(c,1.1) for c in pal],joint,7,8,seed); d=ImageDraw.Draw(im); o=sh(pal[0],.5)[:3]
    for y in range(0,h,11):
        for x in (0,w-4): d.rectangle([x,y,x+3,y+6],fill=pal[2][:3],outline=o)
    d.line([0,0,0,h],fill=o); d.line([w-1,0,w-1,h],fill=o)
    if broken:
        a=np.array(im); r=random.Random(seed)
        for _ in range(h//26): y=r.randrange(h); n=r.randint(4,12); s=r.choice([0,1]); k=r.randint(3,7); a[y:y+n,(0 if s else w-k):(k if s else w)]=0
        im=Image.fromarray(a,'RGBA')
    if snow: blotch(im,SNOW,.62,seed,8)
    return im
def tower(r,h,pal,joint,snow=False,broken=False,moss=None,cone=None,seed=1,slit=True,flag=None,lit=False,mer=True):
    """torre redonda; cone = paleta do telhado pontudo"""
    w=2*r+6; ry=max(4,int(r*.42)); ch=int(r*2.3) if cone else 0; im=new(w,h+2*ry+8+ch+(12 if flag else 0)); y0=im.height-h-ry; cx=w//2
    b=np.array(bricks(2*r,h+ry,pal,joint,8,6,seed,moss)); x=np.arange(2*r); k=1.12-.5*(x/(2*r))**1.5; k[:2]*=.8; b[...,:3]=np.clip(b[...,:3]*k[None,:,None],0,255); body=Image.fromarray(b,'RGBA')
    m=Image.new('L',body.size,255); md=ImageDraw.Draw(m); md.rectangle([0,h,2*r,h+ry],fill=0); md.ellipse([0,h-ry,2*r-1,h+ry-1],fill=255); im.paste(body,(3,y0),m); d=ImageDraw.Draw(im); o=sh(pal[0],.45)[:3]
    d.line([3,y0,3,im.height-ry],fill=o); d.line([w-4,y0,w-4,im.height-ry],fill=o); d.arc([3,im.height-2*ry-1,w-4,im.height-1],0,180,fill=o)
    if slit:
        for yy in range(y0+16,im.height-22,24): d.rectangle([cx-2,yy,cx+1,yy+8],fill=(242,176,72) if lit else (30,26,36),outline=o)
    if cone:
        yc=y0+2; roof(im,[(0,yc),(cx,yc-ch),(w-1,yc),(cx,yc+ry)],cone,'telha',1.0,lambda x: yc+ry*math.sqrt(max(0,1-((x-cx)/(cx+.1))**2)),seed); a=np.array(im); a[:yc+ry,cx+2:,:3]=(a[:yc+ry,cx+2:,:3]*.78).astype(np.uint8); im=Image.fromarray(a,'RGBA'); d=ImageDraw.Draw(im); oc=sh(cone[0],.4)[:3]
        d.line([0,yc,cx,yc-ch],fill=oc); d.line([cx,yc-ch,w-1,yc],fill=oc); d.arc([0,yc-ry,w-1,yc+ry],0,180,fill=oc); d.line([cx,yc-ch-4,cx,yc-ch],fill=(222,178,64))
        if flag: d.line([cx,yc-ch-12,cx,yc-ch],fill=(90,70,50)); d.polygon([(cx+1,yc-ch-12),(cx+10,yc-ch-10),(cx+1,yc-ch-6)],fill=flag)
    elif broken:
        a=np.array(im); q=random.Random(seed); X=0
        while X<w: n=q.randint(4,8); k=q.randint(0,18); a[:y0+k,X:X+n]=0; a[y0+k:y0+k+2,X:X+n,:3]=np.where(a[y0+k:y0+k+2,X:X+n,3:]>0,np.array(sh(pal[2],1.2)[:3]),0); X+=n
        im=Image.fromarray(a,'RGBA')
    else:
        d.ellipse([0,y0-ry-2,w-1,y0+ry],fill=sh(pal[2],1.1)[:3],outline=o); d.ellipse([5,y0-ry+2,w-6,y0+ry-4],fill=SNOW[1] if snow else sh(pal[0],.72)[:3],outline=o)
        if mer:
            for i in range(0,360,30):
                a=math.radians(i); X,Y=cx+(cx-3)*math.cos(a),y0-1+ry*math.sin(a); d.rectangle([X-3,Y-5,X+2,Y+1],fill=sh(pal[2],1.05)[:3],outline=o); d.line([X-2,Y-4,X+1,Y-4],fill=SNOW[0] if snow else sh(pal[2],1.3)[:3])
    if snow: icicles(im,seed,y0+ry)
    return im
def stairs(w,n,pal,up=True,rail=True,dark=.0,side=5):
    """escada larga vista de frente; dark = quanto escurece para o fundo (descida)"""
    im=new(w,n*6); d=ImageDraw.Draw(im)
    for i in range(n):
        k=(1-dark*(i/n)) if not up else (1-dark*((n-1-i)/n)); c=sh(pal[2],k); y=i*6; d.rectangle([0,y,w,y+3],fill=sh(c,1.1)[:3]); d.rectangle([0,y+4,w,y+5],fill=sh(c,.68)[:3])
        for x in range((i*7)%19,w,19): d.line([x,y,x,y+3],fill=sh(c,.85)[:3])
    if rail:
        for x in (0,w-side): d.rectangle([x,0,x+side-1,im.height],fill=pal[1][:3],outline=sh(pal[0],.5)[:3]); d.line([x+1,0,x+1,im.height],fill=sh(pal[2],1.2)[:3])
    return tag(im,'chao')
# --------------------------------------------------------------- objetos
def cutout(w,h,f):
    im=new(w,h); f(ImageDraw.Draw(im)); return im
def tag(im,t):
    """etiqueta para tools/vilas/jogo.py: chao (pisável), solto (pisável, com altura), ar (só por cima), fora (o jogo desenha), gente"""
    im.etiqueta=t; return im
def lantern(pole=True,h=26):
    def f(d):
        if pole: d.rectangle([5,8,6,h-1],fill=(70,56,48),outline=None); d.line([5,8,5,h],fill=(104,84,70)); d.rectangle([3,h-2,8,h-1],fill=(52,42,38)); 
        d.polygon([(2,3),(5,0),(6,0),(9,3)],fill=(60,50,48)); d.rectangle([2,3,9,10],fill=(48,38,36)); d.rectangle([3,4,8,9],fill=(255,186,72)); d.rectangle([4,5,7,8],fill=(255,236,160))
    return cutout(12,h,f)
def statue(kind='capuz',pal=GREYSTONE):
    a,b,c=sh(pal[0],.62)[:3],pal[0][:3],sh(pal[2],1.18)[:3]
    def f(d):
        d.rectangle([2,31,21,37],fill=b,outline=a); d.line([3,32,20,32],fill=c); d.rectangle([4,28,19,31],fill=b,outline=a)
        if kind=='capuz':
            d.polygon([(6,28),(8,10),(11,3),(14,3),(17,10),(18,28)],fill=b,outline=a); d.ellipse([9,6,15,13],fill=(26,24,32)); d.line([8,12,7,27],fill=c); d.line([12,16,12,27],fill=a); d.line([17,15,20,17],fill=a); d.rectangle([18,17,22,23],fill=(255,190,80),outline=(40,32,30)); d.rectangle([19,18,21,21],fill=(255,238,170))
        elif kind=='rei':
            d.polygon([(5,28),(7,12),(17,12),(19,28)],fill=b,outline=a); d.rectangle([9,5,15,12],fill=c,outline=a); d.polygon([(9,5),(9,1),(11,3),(12,0),(13,3),(15,1),(15,5)],fill=c,outline=a); d.line([12,13,12,27],fill=a); d.line([8,14,8,26],fill=c); d.line([3,8,3,28],fill=a); d.line([4,8,4,28],fill=c)
        elif kind=='cavaleiro':
            d.polygon([(6,28),(7,12),(17,12),(18,28)],fill=b,outline=a); d.rectangle([9,4,15,12],fill=c,outline=a); d.line([10,8,14,8],fill=a); d.line([12,1,12,4],fill=b); d.line([12,13,12,27],fill=c); d.line([11,13,11,27],fill=a); d.line([9,16,15,16],fill=a); d.line([8,13,8,26],fill=c)
        elif kind=='anjo':
            d.polygon([(7,12),(1,3),(2,18),(7,22)],fill=c,outline=a); d.polygon([(17,12),(23,3),(22,18),(17,22)],fill=b,outline=a); d.polygon([(7,28),(9,11),(15,11),(17,28)],fill=c,outline=a); d.ellipse([9,4,15,11],fill=c,outline=a); d.line([12,15,12,27],fill=b)
    return cutout(24,38,f)
def grave(k,pal=GREYSTONE):
    a,b,c=sh(pal[0],.55)[:3],pal[0][:3],sh(pal[2],1.15)[:3]
    def f(d):
        if k==0: d.rounded_rectangle([2,3,12,17],5,fill=b,outline=a); d.rectangle([2,12,12,17],fill=b); d.line([2,10,2,17],fill=a); d.line([12,10,12,17],fill=a); d.line([4,6,4,15],fill=c); d.line([6,8,9,8],fill=a); d.line([6,11,9,11],fill=a)
        elif k==1: d.rectangle([5,0,9,17],fill=b,outline=a); d.rectangle([1,4,13,8],fill=b,outline=a); d.rectangle([6,5,8,7],fill=b); d.line([6,1,6,16],fill=c)
        elif k==2: d.polygon([(3,17),(3,6),(7,2),(11,6),(11,17)],fill=b,outline=a); d.line([5,7,5,15],fill=c); d.ellipse([6,7,8,9],outline=a)
        elif k==3: d.polygon([(2,17),(3,7),(8,5),(13,9),(12,17)],fill=b,outline=a); d.line([8,6,6,11],fill=a); d.line([6,11,9,15],fill=a)
        d.rectangle([1,17,13,18],fill=a)
    return cutout(15,19,f)
def openpit():
    def f(d): d.rounded_rectangle([0,2,20,30],3,fill=(74,54,38)); d.rounded_rectangle([3,5,17,28],2,fill=(20,15,16)); d.rectangle([3,5,17,9],fill=(46,33,26)); [d.point((x,y),fill=(104,78,54)) for x,y in ((1,8),(19,14),(2,20),(18,25),(9,3),(15,30))]
    return cutout(21,32,f)
def candle(n=3,seed=1):
    r=random.Random(seed)
    def f(d):
        for i in range(n): x=1+i*4; h=r.randint(3,7); d.rectangle([x,14-h,x+1,14],fill=(236,222,190)); d.point((x+1,14),fill=(176,156,128)); d.rectangle([x,11-h,x+1,13-h],fill=(255,206,96)); d.point((x,10-h),fill=(255,150,50))
    return tag(cutout(n*4+2,15,f),'solto')
def deadtree(seed=1,h=62,c=(62,50,46),snow=False):
    r=random.Random(seed); im=new(64,h+6); d=ImageDraw.Draw(im); L=sh(c,1.35)[:3]; D=sh(c,.6)[:3]
    def br(x,y,a,l,w):
        x2,y2=x+math.cos(a)*l,y+math.sin(a)*l; d.line([x,y,x2,y2],fill=D,width=w+(2 if w>2 else 1)); d.line([x,y,x2,y2],fill=c,width=w)
        if w>1: d.line([x-w//2,y,x2-w//2+1,y2],fill=L)
        if snow and w<4: d.line([x,y-1,x2,y2-1],fill=SNOW[0])
        if w>1 and l>4:
            for s in ((-.5,.6) if w<5 else (-.75,-.05,.7)): br(x2,y2,a+s+r.uniform(-.25,.25),l*r.uniform(.6,.78),max(1,w-2))
    d.polygon([(25,h+5),(30,h-6),(35,h-6),(41,h+5)],fill=c,outline=D); br(32,h-2,-1.57+r.uniform(-.1,.1),h*.34,6); return im
def leafball(w,h,cols,seed=1,trunk=(92,62,38),th=12,tw=6):
    """árvore de copa cheia: cols do escuro ao claro"""
    r=random.Random(seed); im=new(w,h+th); d=ImageDraw.Draw(im); cx=w//2; d.polygon([(cx-tw//2-3,h+th-1),(cx-tw//2,h-6),(cx+tw//2,h-6),(cx+tw//2+3,h+th-1)],fill=trunk,outline=sh(trunk,.5)[:3]); d.line([cx-tw//2+1,h-4,cx-tw//2,h+th-3],fill=sh(trunk,1.3)[:3])
    B=[]; 
    big=w>70
    for i in range(int(w*h/(60 if big else 90))+6):
        a=r.uniform(0,6.28); q=math.sqrt(r.random()); R=r.uniform(8,12.5) if big else r.uniform(.13,.2)*w; x=cx+math.cos(a)*q*(w/2-R-1); y=h/2+math.sin(a)*q*(h/2-R-1); B.append((y,x,R))
    for y,x,R in B: d.ellipse([x-R-1,y-R-1,x+R+1,y+R+1],fill=sh(cols[0],.55)[:3])
    for y,x,R in sorted(B): 
        d.ellipse([x-R,y-R,x+R,y+R],fill=cols[0][:3]); d.ellipse([x-R,y-R,x+R-3,y+R-4],fill=cols[1][:3]); d.ellipse([x-R+1,y-R+1,x+R*.3,y+R*.1],fill=cols[2][:3])
        for _ in range(5): X,Y=x+r.uniform(-R,R)*.7,y+r.uniform(-R,R)*.7; d.line([X,Y,X+1,Y],fill=r.choice(cols)[:3])
    return im
def pine(seed=1,h=40,snow=True):
    r=random.Random(seed); w=int(h*.72); im=new(w,h); d=ImageDraw.Draw(im); cx=w//2; G=[(30,70,54),(40,88,64),(54,108,76)]; d.rectangle([cx-2,h-6,cx+1,h-1],fill=(84,56,36),outline=(44,28,20)); n=4
    for i in range(n,0,-1):
        y=int((h-5)*i/n); W=int(w*.5*(i/n)**.8); t=int(y-(h-5)/n*1.5); d.polygon([(cx-W,y),(cx,max(0,t)),(cx+W,y),(cx+W//2,y+2),(cx,y),(cx-W//2,y+2)],fill=G[0],outline=(18,42,38)); d.polygon([(cx-W+2,y-1),(cx,max(1,t+2)),(cx+1,y-1)],fill=G[1])
        if snow: d.polygon([(cx-W+1,y-2),(cx-1,max(0,t)),(cx+W//2,y-int((y-t)*.45)),(cx,y-5),(cx-W//3,y-3)],fill=SNOW[0]); d.line([cx-W+2,y-1,cx-W//3,y-3],fill=(170,196,216))
    return im
def crystal(h=26,c=((60,140,200),(120,200,240),(206,242,255)),seed=1):
    r=random.Random(seed); im=new(h+4,h+2); d=ImageDraw.Draw(im); cx=h//2+2
    for dx,k,t in ((-h*.3,.6,-4),(h*.3,.7,4),(0,1,0)):
        H=h*k; x=cx+dx; y=h+1; w=max(3,h*.13*k+1.5); d.polygon([(x-w,y),(x-w+t,y-H*.75),(x+t,y-H),(x+w+t,y-H*.75),(x+w,y)],fill=c[1],outline=sh(c[0],.6)[:3]); d.polygon([(x+1,y-1),(x+1+t,y-H*.9),(x+w-1+t,y-H*.74),(x+w-1,y-1)],fill=c[0]); d.line([x-w+2,y-2,x-w+2+t,y-H*.72],fill=c[2])
    return im
def barrel():
    def f(d): d.rounded_rectangle([0,0,10,13],3,fill=(128,82,40),outline=(44,28,16)); d.line([1,4,9,4],fill=(132,132,142)); d.line([1,9,9,9],fill=(132,132,142)); d.ellipse([1,0,9,3],fill=(160,110,60),outline=(66,42,22)); d.line([3,5,3,8],fill=(160,110,60))
    return cutout(11,14,f)
def crate(items=None):
    def f(d):
        d.rectangle([0,4,13,13],fill=(134,90,46),outline=(54,34,18)); d.line([1,7,12,7],fill=(92,58,28)); d.line([1,10,12,10],fill=(92,58,28)); d.rectangle([1,4,12,5],fill=(70,44,24))
        if items:
            for i,x in enumerate((1,5,9)): c=items[i%len(items)]; d.ellipse([x,1,x+4,5],fill=c,outline=sh(c,.6)[:3])
    return cutout(14,14,f)
def sack():
    def f(d): d.ellipse([0,3,10,12],fill=(186,154,104),outline=(92,68,42)); d.polygon([(3,4),(2,0),(8,0),(7,4)],fill=(200,170,120),outline=(92,68,42)); d.line([2,6,3,9],fill=(214,188,140))
    return cutout(11,13,f)
def bench_table(w=34):
    def f(d):
        for y in (0,18): d.rectangle([2,y,w-3,y+4],fill=(138,92,48),outline=(54,34,18)); d.line([3,y+1,w-4,y+1],fill=(172,122,70))
        d.rectangle([0,6,w-1,14],fill=(150,102,54),outline=(54,34,18)); d.line([1,7,w-2,7],fill=(186,134,80)); d.line([1,10,w-2,10],fill=(122,80,40)); d.rectangle([0,14,w-1,16],fill=(96,62,32),outline=(54,34,18))
        for x in (6,w-12): d.rectangle([x,6,x+3,10],fill=(222,178,84),outline=(110,76,30)); d.line([x,6,x+3,6],fill=(255,248,226))
    return cutout(w,24,f)
def woodpile(w=24):
    def f(d):
        for j in range(3):
            for x in range(0 if j%2 else 2,w-5-(2 if j%2==0 else 0),5): d.ellipse([x,10-j*4,x+5,15-j*4],fill=(182,134,80),outline=(72,46,24)); d.point((x+2,12-j*4),fill=(120,80,42))
    return cutout(w,16,f)
def well(pal=GREYSTONE,r=17):
    im=new(2*r+2,r+22); d=ImageDraw.Draw(im); b=bricks(2*r,14,pal,sh(pal[0],.55),8,5,3); m=Image.new('L',b.size,255); md=ImageDraw.Draw(m); ry=r//2
    y=ry+1; im.paste(b,(1,y)); d.ellipse([1,y+14-ry,2*r,y+14+ry],fill=pal[0][:3],outline=sh(pal[0],.45)[:3]); im.paste(b,(1,y+ry//2-1)); d.chord([1,y+12-ry,2*r,y+13+ry],0,180,fill=pal[0][:3],outline=sh(pal[0],.45)[:3]); d.line([1,y,1,y+13],fill=sh(pal[0],.45)[:3]); d.line([2*r,y,2*r,y+13],fill=sh(pal[0],.45)[:3])
    for x in range(6,2*r,8): d.line([x,y+13,x,y+17],fill=sh(pal[0],.6)[:3])
    d.ellipse([1,0,2*r,2*ry+2],fill=sh(pal[2],1.15)[:3],outline=sh(pal[0],.45)[:3]); d.ellipse([6,3,2*r-5,2*ry-1],fill=(16,18,26),outline=sh(pal[0],.45)[:3]); d.arc([7,4,2*r-6,2*ry+2],200,300,fill=sh(pal[0],.7)[:3]); return im
def fountain(r=36,pal=WHITE):
    o=sh(pal[0],.5)[:3]; ry=int(r*.55); im=new(2*r+2,2*ry+34); d=ImageDraw.Draw(im); y=24
    d.ellipse([0,y+8,2*r,y+8+2*ry],fill=sh(pal[0],.8)[:3],outline=o); d.ellipse([0,y,2*r,y+2*ry],fill=pal[2][:3],outline=o); d.ellipse([5,y+3,2*r-5,y+2*ry-4],fill=(52,120,170),outline=o); d.ellipse([9,y+6,2*r-9,y+2*ry-7],fill=(78,154,202)); q=random.Random(4)
    for _ in range(16): a=q.uniform(0,6.28); k=q.uniform(.45,.8); x,yy=r+math.cos(a)*k*r,y+ry+math.sin(a)*k*ry; d.rectangle([x,yy,x+1,yy],fill=(246,208,88))
    for _ in range(14): a=q.uniform(0,6.28); k=q.uniform(.4,.8); x,yy=r+math.cos(a)*k*r,y+ry+math.sin(a)*k*ry; d.line([x-2,yy,x+2,yy],fill=(178,222,244))
    c=r; d.rectangle([c-4,y-4,c+4,y+ry],fill=pal[1][:3],outline=o); d.ellipse([c-15,y-4,c+15,y+8],fill=pal[2][:3],outline=o); d.ellipse([c-12,y-3,c+12,y+4],fill=(110,186,226)); d.rectangle([c-2,y-14,c+2,y],fill=pal[2][:3],outline=o); d.ellipse([c-7,y-16,c+7,y-10],fill=pal[2][:3],outline=o); d.ellipse([c-5,y-15,c+5,y-12],fill=(140,206,238))
    for x in (-1,0,1): d.line([c+x,2+abs(x)*3,c+x,y-14],fill=(210,238,250))
    for s in (-1,1): d.arc([c-9 if s<0 else c-1,y-22,c+1 if s<0 else c+9,y-4],180 if s<0 else 270,270 if s<0 else 360,fill=(220,242,252)); d.line([c+s*13,y+4,c+s*14,y+14],fill=(206,236,250)); d.line([c+s*6,y+7,c+s*6,y+18],fill=(190,228,246))
    return im
def awning(w,c1,c2=(232,222,198),h=14):
    def f(d):
        for i,x in enumerate(range(0,w,8)): c=c1 if i%2==0 else c2; d.polygon([(x+1,0),(min(w-1,x+8),0),(min(w-1,x+8),h-4),(min(w-1,x+4),h-1),(x,h-4)],fill=c); d.line([x,h-5,min(w-1,x+4),h-1],fill=sh(c,.7)[:3]); d.line([x+1,0,x,h-5],fill=sh(c,.82)[:3])
        d.line([0,0,w,0],fill=sh(c1,1.3)[:3])
    return cutout(w,h,f)
def stall(c,goods,w=44):
    im=new(w,46); d=ImageDraw.Draw(im)
    for x in (2,w-5): d.rectangle([x,10,x+2,45],fill=(118,78,40),outline=(52,32,16))
    d.rectangle([3,14,w-4,30],fill=(58,38,26)); im.alpha_composite(awning(w,c,h=18)); d.rectangle([0,31,w-1,44],fill=(140,94,48),outline=(54,34,18)); d.line([1,32,w-2,32],fill=(178,126,72))
    for x in range(7,w,8): d.line([x,34,x,43],fill=(104,68,34))
    q=random.Random(w+c[0])
    for x in range(3,w-6,6): g=q.choice(goods); d.ellipse([x,25,x+5,30],fill=g,outline=sh(g,.6)[:3]); d.ellipse([x+2,22,x+6,26],fill=sh(g,1.1)[:3],outline=sh(g,.6)[:3]); d.point((x+1,26),fill=(255,250,235))
    return im
def fence_h(w,c=(128,84,44),snow=False):
    def f(d):
        for y in (4,9): d.rectangle([0,y,w,y+1],fill=c); d.line([0,y+2,w,y+2],fill=sh(c,.5)[:3])
        for x in range(0,w,11): d.rectangle([x,0,x+2,13],fill=sh(c,1.1)[:3],outline=sh(c,.5)[:3]); d.line([x,0,x+2,0],fill=SNOW[0] if snow else sh(c,1.4)[:3])
    return cutout(w,14,f)
def iron_h(w,c=(44,46,56)):
    L=sh(c,1.7)[:3]
    def f(d):
        for y in (6,16): d.line([0,y,w,y],fill=c,width=2); d.line([0,y,w,y],fill=L)
        for x in range(2,w,5): d.line([x,2,x,20],fill=c); d.point((x,1),fill=L); d.point((x-1,3),fill=c); d.point((x+1,3),fill=c)
    return cutout(w,21,f)
def pillar(pal=GREYSTONE,h=26,ball=True,snow=False):
    o=sh(pal[0],.5)[:3]
    def f(d):
        d.rectangle([1,6,10,h-1],fill=pal[0][:3],outline=o); d.line([2,7,2,h-2],fill=sh(pal[2],1.15)[:3]); d.rectangle([0,4,11,7],fill=SNOW[0] if snow else pal[2][:3],outline=o)
        for y in range(12,h-2,6): d.line([2,y,9,y],fill=sh(pal[0],.75)[:3])
        if ball: d.ellipse([3,0,8,4],fill=pal[2][:3],outline=o)
    return cutout(12,h,f)
def plot(w,rows,kind='abobora'):
    """canteiro de w x rows*13 pixels"""
    im=new(w,rows*13+4); d=ImageDraw.Draw(im); q=random.Random(w)
    for r in range(rows):
        y=2+r*13; d.rounded_rectangle([0,y+2,w-1,y+11],3,fill=(74,52,34),outline=(46,32,22)); d.line([3,y+4,w-4,y+4],fill=(96,70,46))
        for x in range(4,w-8,11 if kind=='abobora' else 9):
            if kind=='abobora': d.line([x-2,y+5,x+9,y+5],fill=(58,98,44)); d.ellipse([x,y+2,x+7,y+8],fill=(222,118,36),outline=(120,56,20)); d.line([x+3,y+3,x+3,y+7],fill=(178,84,26)); d.line([x+3,y+1,x+4,y+2],fill=(66,110,48)); d.point((x+1,y+4),fill=(250,172,84))
            else: d.line([x+2,y+4,x+2,y+8],fill=(44,104,46)); d.line([x,y+5,x+4,y+5],fill=(80,156,66)); d.point([(x,y+4),(x+4,y+4)],fill=(122,196,96))
    return im
def clothes(w=46):
    def f(d):
        for x in (0,w-3): d.rectangle([x,2,x+2,25],fill=(104,70,40),outline=(48,30,18))
        d.line([2,5,w-3,5],fill=(220,210,190)); q=random.Random(3)
        for x,c in zip(range(5,w-9,9),((206,200,190),(150,58,58),(92,112,150),(206,200,190),(120,130,90))): d.rectangle([x,6,x+6,14+q.randint(0,4)],fill=c,outline=sh(c,.7)[:3])
    return cutout(w,26,f)
def awall_sign(c=(222,178,84),kind='caneca'):
    def f(d):
        d.line([0,1,15,1],fill=(60,44,36)); d.rectangle([2,3,15,15],fill=(134,90,46),outline=(52,32,18))
        if kind=='caneca': d.rectangle([5,6,10,12],fill=c,outline=(92,62,24)); d.line([5,6,10,6],fill=(255,250,235)); d.rectangle([11,8,12,10],outline=(92,62,24))
        else: d.ellipse([6,6,11,13],fill=(200,60,80),outline=(70,24,40)); d.rectangle([7,4,10,7],fill=(210,220,226),outline=(70,74,90))
    return cutout(16,16,f)
def forge(w,h,pal=GREYSTONE,rp=WOODR,mat='tabua',snow=0,big=False,moss=0):
    """oficina aberta: telhado, parede do fundo com a fornalha, bigorna e ferramentas"""
    WW=w*T; im=new(WW+8,h*T+22); H=im.height; fl=cobble(WW,2*T,[sh(c,.72) for c in pal],sh(pal[0],.4),9); im.paste(fl,(4,H-2*T)); y0=H-2*T-24; im.paste(bricks(WW,24,pal,sh(pal[0],.6)),(4,y0)); d=ImageDraw.Draw(im)
    F=[WW//2] if not big else [WW//3,WW*2//3]
    for cx in F:
        cx+=4; d.pieslice([cx-13,y0-3,cx+12,y0+28],180,360,fill=sh(pal[0],.55)[:3]); d.rectangle([cx-13,y0+12,cx+12,y0+25],fill=sh(pal[0],.55)[:3]); d.pieslice([cx-10,y0+1,cx+9,y0+26],180,360,fill=(60,20,16)); d.rectangle([cx-10,y0+13,cx+9,y0+22],fill=(60,20,16)); d.polygon([(cx-8,y0+22),(cx-6,y0+10),(cx-3,y0+15),(cx,y0+5),(cx+3,y0+13),(cx+6,y0+9),(cx+8,y0+22)],fill=(236,104,30)); d.polygon([(cx-5,y0+22),(cx-3,y0+15),(cx,y0+11),(cx+3,y0+16),(cx+5,y0+22)],fill=(254,196,70)); d.rectangle([cx-2,y0+18,cx+1,y0+22],fill=(255,246,196))
    yb=y0+2; ry=22+(8 if big else 0); 
    roof(im,[(6,4),(im.width-7,4),(im.width-1,ry),(0,ry)],rp,mat,.78,lambda x:ry,3); roof(im,[(0,ry),(im.width,ry),(im.width,yb),(0,yb)],rp,mat,1.05,lambda x:yb,4); M=np.zeros((H,im.width),bool); M[:yb]=True
    if moss: blotch(im,MOSS,moss,5,8,M)
    if snow: blotch(im,SNOW,snow,5,13,M)
    d=ImageDraw.Draw(im); o=sh(rp[0],.42)[:3]; d.line([(0,yb),(0,ry),(6,4),(im.width-7,4),(im.width-1,ry),(im.width-1,yb)],fill=o); d.rectangle([0,ry-1,im.width-1,ry],fill=SNOW[2] if snow else sh(rp[3],1.2)[:3]); eave(im,0,im.width-1,yb,rp,snow>0); d=ImageDraw.Draw(im)
    for x in (3,im.width-9): d.rectangle([x,yb+2,x+5,H-1],fill=(118,80,42),outline=(48,30,18)); d.line([x+1,yb+3,x+1,H-2],fill=(160,114,66))
    for x in range(12,F[0]-14,7): d.line([x,y0+11,x,y0+20],fill=(128,86,44)); d.rectangle([x-2,y0+8,x+2,y0+11],fill=(172,178,190),outline=(74,78,90))
    chimney(im,(im.width//2-5) if not big else im.width//2-5,2,20,pal,snow>0); return im
def anvil():
    def f(d): d.rectangle([5,10,13,16],fill=(112,76,42),outline=(48,30,18)); d.polygon([(0,2),(17,2),(17,5),(12,6),(12,9),(5,9),(5,6),(1,4)],fill=(104,110,126),outline=(40,42,54)); d.line([2,3,16,3],fill=(186,192,206))
    return cutout(18,17,f)
def cart(fill=((90,80,70),(214,166,60)),wheels=True):
    def f(d):
        q=random.Random(5); d.polygon([(0,7),(25,7),(22,18),(3,18)],fill=(122,82,44),outline=(50,32,18)); d.line([2,11,23,11],fill=(84,54,28)); d.line([3,15,22,15],fill=(84,54,28))
        for x in range(2,22,4): c=q.choice(fill); d.ellipse([x,2+q.randint(0,2),x+5,8],fill=c,outline=sh(c,.55)[:3]); d.point((x+1,4),fill=sh(c,1.5)[:3])
        for x in (3,17): d.ellipse([x,15,x+7,22],fill=(92,62,34),outline=(40,26,16)); d.point((x+3,18),fill=(190,190,200))
    return cutout(26,23,f)
def board(snow=False): return tag(load('environment/custom_tiles/james_quadro%s.png'%('_neve' if snow else '')),'quadro')
def portal(): return tag(load('sprites/chars/james_portal.png').crop((0,0,32,34)),'fora')
def merchant(n): return tag(_sheet('james_merchant_%d'%n).crop((0,0,16,16)),'fora')
def campfire():
    im=new(44,34); d=ImageDraw.Draw(im); x,y=22,24
    for a in range(0,360,30): px,py=x+17*math.cos(math.radians(a)),y+8*math.sin(math.radians(a)); d.rectangle([px-3,py-3,px+3,py+1],fill=(118,120,128),outline=(58,60,68))
    d.line([x-10,y+3,x+10,y-2],fill=(92,58,26),width=3); d.line([x-10,y-2,x+10,y+3],fill=(116,74,34),width=3)
    d.polygon([(x-9,y+2),(x-8,y-10),(x-3,y-5),(x,y-22),(x+5,y-8),(x+8,y-13),(x+9,y+2)],fill=(232,96,28)); d.polygon([(x-5,y+2),(x-3,y-6),(x+1,y-14),(x+5,y+2)],fill=(252,190,60)); d.polygon([(x-2,y+2),(x,y-5),(x+2,y+2)],fill=(255,244,190)); return im
# --------------------------------------------------------------- gente
def _sheet(n): return load('sprites/chars/%s.png'%n)
GENTE=[]  # cada morador desenhado, na ordem em que o arquivo da vila chama
def person(base,cols=None,extra=None,f=0):
    """quadro parado de um morador; cols = {cor antiga aproximada: cor nova}; extra = função(desenho) por cima, numa folha 26x26 com o boneco em (7,10)"""
    if f==0: GENTE.append((base,cols,extra))
    w={'james_v_runist':(12,16)}.get(base,(12,15)); S=_sheet(base); im=S.crop((f*w[0],0,f*w[0]+w[0],w[1])); a=np.array(im).astype(float)
    if cols:
        L=a[...,:3].sum(2)/3; src=a.copy()
        for (test,new_) in cols:
            m=test(src[...,0],src[...,1],src[...,2])&(a[...,3]>0); k=(L/ max(1,L[m].max() if m.any() else 1))[...,None]; a[m,:3]=(np.array(new_[:3])*np.clip(k+.08,0,1))[m]
    o=new(26,26); o.alpha_composite(Image.fromarray(np.clip(a,0,255).astype(np.uint8),'RGBA'),(7,25-w[1]))
    if extra:
        # o que ele carrega acompanha o sobe e desce do corpo
        e=new(26,26); extra(ImageDraw.Draw(e)); dy=(im.getbbox()[1]-S.crop((0,0,w[0],w[1])).getbbox()[1]) if f and im.getbbox() else 0; t=new(26,26); t.paste(e,(0,dy)); o.alpha_composite(t)
    return tag(o,'gente')
green=lambda r,g,b:(g>r+8)&(g>b+8); blue=lambda r,g,b:(b>r+15)&(b>60); pink=lambda r,g,b:(r>g+35)&(b>g+15); olive=lambda r,g,b:(g>r)&(g>b+30)
white=lambda r,g,b:(r>195)&(g>185)&(b>160); hairy=lambda r,g,b:(r>150)&(g>120)&(b<110); leather=lambda r,g,b:(r>g+25)&(r<190)&(b<80)
# --------------------------------------------------------------- mapa
class Vila:
    def __init__(s,nome,W,H,ramp): s.nome,s.W,s.H=nome,W,H; GENTE.clear(); s.g=ground(W,H,ramp,7); s.obj=[]; s.glow=[]; s.n1=noise(W*T,H*T,9,1); s.n2=noise(W*T,H*T,26,2)
    def mask(s,f,rough=.35,blur=9):
        m=Image.new('L',s.g.size,0); f(ImageDraw.Draw(m)); m=m.filter(ImageFilter.GaussianBlur(blur)); return np.array(m)+(s.n1-128)*rough+(s.n2-128)*rough>120
    def lay(s,m,tex,edge=None,lip=None,lipn=3):
        a=np.array(s.g); t=np.array(tex.convert('RGBA')); a[m]=t[m]
        if edge: inn=m&np.roll(m,1,0)&np.roll(m,-1,0)&np.roll(m,1,1)&np.roll(m,-1,1); a[m&~inn]=tuple(edge[:3])+(255,)
        if lip: k=m&~np.roll(m,lipn,0)&(np.roll(m,1,0)); a[k]=tuple(lip[:3])+(255,)
        s.g=Image.fromarray(a,'RGBA')
    def tex(s,ramp,seed=11): return ground(s.W,s.H,ramp,seed)
    def flat(s,im,x,y): s.g.alpha_composite(im,(int(x),int(y)))
    def put(s,im,x,base,dz=0,shadow=True):
        """x = meio da peça e base = linha do chão, em pixels"""
        s.obj.append((base+dz,im,int(x-im.width//2),int(base-im.height),shadow))
    def at(s,im,cx,cy,**k): s.put(im,cx*T,cy*T,**k)
    def light(s,cx,cy,r,c=(255,170,70),k=.34): s.glow.append((cx*T,cy*T,r*T,c,k))
    def tufts(s,n,cols,ok,seed=5):
        d=ImageDraw.Draw(s.g); r=random.Random(seed); px=ok
        for _ in range(n):
            x,y=r.randrange(3,s.W*T-4),r.randrange(5,s.H*T-3)
            if not px[y,x]: continue
            c=r.choice(cols); d.line([x,y,x-1,y-2],fill=c); d.line([x+1,y,x+1,y-3],fill=sh(c,1.15)[:3]); d.line([x+2,y,x+4,y-2],fill=c)
    def render(s,tint=None,boost=.9):
        im=s.g.copy(); sd=new(*im.size); d=ImageDraw.Draw(sd)
        for z,o,x,y,shd in s.obj:
            if shd:
                b=o.getbbox(); f=o.crop((0,max(0,b[3]-6),o.width,b[3])).getbbox(); tree=f[2]-f[0]<(b[2]-b[0])*.5
                if tree or b[2]-b[0]<52: W=(b[2]-b[0])*(.36 if tree else .5); c=x+(f[0]+f[2])/2+1; d.ellipse([c-W,y+b[3]-max(4,min(20,W*.45)),c+W+2,y+b[3]+max(3,W*.12)],fill=(10,12,24,80))
                else: d.rectangle([x+b[0]+2,y+b[3]-6,x+b[2]+4,y+b[3]+3],fill=(10,12,24,80))
        im.alpha_composite(sd)
        for z,o,x,y,_ in sorted(s.obj,key=lambda q:q[0]):
            sx,sy=max(0,-x),max(0,-y); o=o.crop((sx,sy,min(o.width,im.width-x),min(o.height,im.height-y))) if x+o.width>im.width or y+o.height>im.height or sx or sy else o
            if o.width>0 and o.height>0: im.alpha_composite(o,(x+sx,y+sy))
        a=np.array(im).astype(float)[...,:3]; Y,X=np.mgrid[0:im.height,0:im.width]; L=np.zeros_like(a)
        for x,y,r,c,k in s.glow: q=np.clip(1-np.hypot(X-x,(Y-y)*1.25)/r,0,1); q=np.ceil(q*5)/5*k; L=np.maximum(L,q[...,None]*np.array(c)/255)
        if tint is not None: a*=np.minimum(1.0,np.array(tint)+L*1.1)
        a=a*(1+L*boost); return Image.fromarray(np.clip(a,0,255).astype(np.uint8),'RGB')
