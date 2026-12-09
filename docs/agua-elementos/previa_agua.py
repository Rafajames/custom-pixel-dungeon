import random, math, numpy as np
from PIL import Image, ImageDraw, ImageFont
A='/home/claude/custom-pixel-dungeon/core/src/main/assets/'
S=3; TW,TH=9,5; W,H=TW*16,TH*16; N=84
fl=Image.open(A+'environment/REFERENCE_tiles_caves.png').convert('RGBA')
FL=[fl.crop((x*16,0,x*16+16,16)) for x in range(3)]; WALL=fl.crop((0,112,16,128))
mage=Image.open(A+'sprites/chars/mage.png').convert('RGBA'); gn=Image.open(A+'sprites/chars/gnoll.png').convert('RGBA')
def fr(sh,i,w=12,h=15):
    c=sh.width//w; return sh.crop(((i%c)*w,(i//c)*h,(i%c)*w+w,(i//c)*h+h))
flip=lambda im: im.transpose(Image.FLIP_LEFT_RIGHT)
w0=np.array(Image.open(A+'environment/water0.png').convert('RGB')).astype(float)
lum=w0.mean(axis=2); WT=np.stack([50+(lum-lum.mean())*1.3,105+(lum-lum.mean())*1.3,175+(lum-lum.mean())*1.2],-1)
def wtile(cx,cy): return WT[(cy*16)%32:(cy*16)%32+16,(cx*16)%32:(cx*16)%32+16]
def basebg(rng):
    im=Image.new('RGBA',(W,H))
    for ty in range(TH):
        for tx in range(TW):
            im.paste(WALL if ty in(0,TH-1) else FL[(tx*7+ty*3)%3],(tx*16,ty*16))
    return np.array(im.convert('RGB')).astype(float)
FONT=ImageFont.truetype(A+'fonts/pixel_font.ttf',13)
def tint(img,ch,amt):
    px=np.array(img).astype(int); m=px[...,3]>0
    for c in ch: px[...,c]=np.where(m,np.minimum(255,px[...,c]+amt),px[...,c])
    return Image.fromarray(px.astype('uint8'))
class Pan:
    def __init__(s,title,seed,cells,kind): s.title=title; s.rng=random.Random(seed); s.base=basebg(s.rng); s.cells=dict(cells); s.parts=[]; s.kind=kind; s.gn=[]; s.flash={}; s.frozen={}
    def part(s,x,y,col,size,life,vy=-20,vx=0,add=True,a=1.0): s.parts.append([x,y,col,size,life,life,vy,vx,add,a])
def draw(p,t,mi,gnolls):
    # gnolls: list of (cx,cy,tintch,amt,dx)
    arr=p.base.copy()
    for (cx,cy),kind in p.cells.items():
        x0,y0=cx*16,cy*16
        if kind=='water': arr[y0:y0+16,x0:x0+16]=wtile(cx,cy)
        elif kind=='ice':
            arr[y0:y0+16,x0:x0+16]=arr[y0:y0+16,x0:x0+16]*.4+np.array([200,232,248])*.6
            for k in range(6): arr[y0+(k*5+cx)%15,x0+(k*7+cy*3)%15]=[245,252,255]
        if (cx,cy) in p.flash and p.flash[(cx,cy)]>0:
            f=p.flash[(cx,cy)]; arr[y0:y0+16,x0:x0+16]+=np.array(p.fc)*f*.45
            p.flash[(cx,cy)]-=.18
    im=Image.fromarray(np.clip(arr,0,255).astype('uint8')).convert('RGBA')
    im.alpha_composite(fr(mage,mi),(1*16+2,3*16+1))
    for (cx,cy,ch,amt,dx) in gnolls:
        g=flip(fr(gn,(t//4)%2))
        if amt: g=tint(g,ch,amt)
        im.alpha_composite(g,(cx*16+2+dx,cy*16+1))
    return im
def parts(p,im):
    arr=np.array(im.convert('RGB')).astype(float); dt=.06; keep=[]
    for q in p.parts:
        x,y,col,size,life,left,vy,vx,add,a=q; f=left/life; sz=size*(f if add else (1.1-.4*f))
        am=min(1,(1-f)*5) if f>.8 else (1 if add else min(1,f*1.6))
        n=max(1,round(sz)); x0,y0=int(x-sz/2),int(y-sz/2)
        for yy in range(y0,y0+n):
            for xx in range(x0,x0+n):
                if 0<=xx<W and 0<=yy<H:
                    if add: arr[yy,xx]+=np.array(col)*am*.7*a
                    else: arr[yy,xx]=arr[yy,xx]*(1-.55*am*a)+np.array(col)*.55*am*a
        q[0]+=vx*dt; q[1]+=vy*dt; q[5]-=dt
        if q[5]>0: keep.append(q)
    p.parts=keep; return arr
def bolt(p,t,t0,col,kind):
    if t0<=t<t0+6:
        k=(t-t0)/5; bx=1*16+12+k*(4.5*16-12); by=3*16+8
        for j in range(4): p.part(bx-j*3,by+p.rng.uniform(-1,1),col,3,.35,vy=0,add=True)
def zap(arr,pts,col,w=1):
    im=Image.fromarray(np.clip(arr,0,255).astype('uint8')); d=ImageDraw.Draw(im)
    d.line(pts,fill=col,width=w); return np.array(im).astype(float)
def mi_of(t,t0): return 13 if t0<=t<t0+3 else 14 if t0+3<=t<t0+6 else 15 if t0+6<=t<t0+8 else (t//4)%2
STM=Image.open(A+'effects/specks/steam.png').convert('RGBA')
def puffs(p,arr):
    keep=[]; dt=.07
    for q in p.__dict__.setdefault('puffs',[]):
        x,y,life,left,vy,ang,av=q; pr=1-left/life; am=math.sqrt(max(0,(pr if pr<.5 else 1-pr)*.5)); sc=1+pr
        im=STM.rotate(ang,expand=True,resample=Image.NEAREST); im=im.resize((max(1,int(im.width*sc*1.4)),max(1,int(im.height*sc*1.4))),Image.NEAREST)
        a=np.array(im).astype(float); h,w=a.shape[:2]; x0,y0=int(x-w/2),int(y-h/2)
        for yy in range(h):
            for xx in range(w):
                X,Y=x0+xx,y0+yy
                if 0<=X<W and 0<=Y<H and a[yy,xx,3]>0:
                    k=a[yy,xx,3]/255*am*1.15; arr[Y,X]=arr[Y,X]*(1-k)+255*k
        q[1]+=vy*dt; q[5]+=av*dt; q[3]-=dt
        if q[3]>0: keep.append(q)
    p.puffs=keep; return arr
def sparks(p,cells):
    for (cx,cy) in cells:
        if p.rng.random()<.8:
            a=-p.rng.uniform(0,math.pi); sp=p.rng.uniform(20,40)
            lf=p.rng.uniform(.5,1); p.parts.append([cx*16+p.rng.uniform(2,14),cy*16+p.rng.uniform(4,14),(255,255,255),5,lf,lf,sp*math.sin(a),sp*math.cos(a),True,1.0])
def steam(p,cells,lvl,t,t0,dur):
    n={0:1,1:2,2:4}[lvl]
    if t0<=t<t0+dur and t%3==0:
        for (cx,cy) in cells:
            for _ in range(n): p.__dict__.setdefault('puffs',[]).append([cx*16+p.rng.uniform(3,13),cy*16+p.rng.uniform(5,14),1.0,1.0,-p.rng.uniform(10,15),p.rng.uniform(0,360),p.rng.uniform(-180,180)])
    return
def steam_old(p,cells,lvl,t,t0,dur):
    dens={0:.35,1:.8,2:1.6}[lvl]; size={0:3,1:4,2:5}[lvl]; life={0:.7,1:1.0,2:1.5}[lvl]
    if t0<=t<t0+dur:
        for (cx,cy) in cells:
            k=int(dens*3+p.rng.random()*1)
            for _ in range(k):
                p.part(cx*16+p.rng.uniform(1,14),cy*16+p.rng.uniform(4,15),(235,238,245),size+p.rng.uniform(0,2),life*p.rng.uniform(.8,1.2),vy=-14-p.rng.uniform(0,10),vx=p.rng.uniform(-6,6),add=False,a=.55+.25*lvl)
POOL=[(4,2),(5,2),(6,2),(4,3),(5,3),(6,3),(7,3)]
def run(kind):
    if kind=='raio':
        p=Pan('RAIO NA ÁGUA',1,{c:'water' for c in POOL},kind); p.fc=(120,170,255); gs=[(5,2),(7,3),(3,3)]
    elif kind=='gelo':
        p=Pan('GELO NA ÁGUA: +50% E CONGELA 2X',2,{c:'water' for c in POOL},kind); p.fc=(120,200,255); gs=[(5,3)]
    elif kind=='combo':
        p=Pan('COMBO: FOGO, RAIO E GELO',3,{c:'ice' for c in POOL},kind); p.fc=(255,170,60); gs=[(5,2),(6,3)]
    else:
        lv=int(kind[-1]); p=Pan(['VAPOR BAIXO (ATÉ +2)','VAPOR MÉDIO (+3 A +6)','VAPOR ALTO (+7 OU MAIS)'][lv],10+lv,{c:'ice' for c in POOL},kind); p.fc=(255,170,60); gs=[(5,2),(6,3)]
    out=[]
    for t in range(N):
        mi=mi_of(t,6 if kind!='combo' else 6)
        if kind=='combo':
            if t>=44: mi=mi_of(t,44)
        gl=[]; ch=(); amt=0
        # estados
        if kind=='raio':
            if 12<=t<34 : ch,amt=((0,1,2),90) if t%2==0 else ((),0)
            gl=[(cx,cy,ch if (cx,cy)!=(3,3) else (),amt if (cx,cy)!=(3,3) else 0,0) for (cx,cy) in gs]
            if 12<=t<34: sparks(p,POOL)
        elif kind=='gelo':
            frz=14<=t<72
            gl=[(5,3,(1,2),70 if frz else 0,0)]
            if 12<=t<24:
                for i,c in enumerate(sorted(POOL,key=lambda c:abs(c[0]-5)+abs(c[1]-3))):
                    if t>=12+i: p.cells[c]='ice'; p.flash[c]=.9
            if t>=64:  # derrete (só o gelo da água fica mais)
                pass
        elif kind=='combo':
            if t<30: pass
            gl=[(cx,cy,(),0,0) for (cx,cy) in gs]
            if 12<=t<26:
                for i,c in enumerate(POOL):
                    if t>=12+i*1: p.cells[c]='water'; p.flash[c]=.8
            if 28<=t<44:
                sparks(p,POOL)
                gl=[(cx,cy,(0,1,2) if t%2==0 else (),90,0) for (cx,cy) in gs]
            if 46<=t<60:
                p.fc=(120,200,255)
                for i,c in enumerate(POOL):
                    if t>=46+i: p.cells[c]='ice'; p.flash[c]=.9
            if t>=52: gl=[(cx,cy,(1,2),70,0) for (cx,cy) in gs]
        else:
            lv=int(kind[-1]); hurt=12<=t<(30+lv*14)
            if hurt: ch,amt=((0,),70) if t%4<2 else ((),0)
            if lv==2 and hurt: ch,amt=((0,1,2),0) if False else (ch,amt)
            gl=[(cx,cy,ch,amt,0) for (cx,cy) in gs]
            if 12<=t<24:
                for i,c in enumerate(POOL):
                    if t>=12+i: p.cells[c]='water'; p.flash[c]=.9
        im=draw(p,t,mi,gl)
        # bolts
        if kind=='raio': bolt(p,t,6,(160,200,255),kind)
        elif kind=='gelo': bolt(p,t,6,(220,240,255),kind)
        elif kind=='combo':
            if t<20: bolt(p,t,6,(255,160,50),kind)
        else: bolt(p,t,6,(255,160,50),kind)
        if kind=='gelo' and 12<=t<64 and t%3==0:
            for c in POOL: p.part(c[0]*16+p.rng.uniform(2,14),c[1]*16+p.rng.uniform(2,10),(235,248,255),2,1.0,vy=6,add=True,a=.9)
        if kind in ('vapor0','vapor1','vapor2'):
            lv=int(kind[-1]); cells={0:[(5,2),(6,3)],1:POOL[:5],2:POOL}[lv]
            steam(p,cells,lv,t,12,{0:10,1:22,2:36}[lv])
            if 12<=t<24:
                for (cx,cy) in cells[:4]:
                    for _ in range(2): p.part(cx*16+p.rng.uniform(2,13),cy*16+p.rng.uniform(6,14),(238,119,34),4,.5,vy=-30)
        if kind=='combo':
            if 12<=t<28: steam(p,POOL[:5],1,t,12,12)
        arr=parts(p,im); arr=puffs(p,arr)
        if kind in('raio','combo') and ((12<=t<18 and kind=='raio') or (28<=t<34 and kind=='combo')):
            rn=random.Random(t); order=[(5,2),(5,3),(6,3),(7,3)] if kind=='raio' else [(5,2),(5,3),(6,3),(7,3)]
            pts=[(1*16+14,3*16+7)]
            for (cx,cy) in order: pts.append((cx*16+8+rn.randint(-3,3),cy*16+8+rn.randint(-3,3)))
            zp=[pts[0]]
            for a,b in zip(pts,pts[1:]):
                for k in (1,2,3): zp.append((a[0]+(b[0]-a[0])*k/4+rn.randint(-2,2),a[1]+(b[1]-a[1])*k/4+rn.randint(-2,2)))
                zp.append(b)
            arr=zap(arr,zp,(255,255,255),1)
        fim=Image.fromarray(np.clip(arr,0,255).astype('uint8')).resize((W*S,H*S),Image.NEAREST)
        pg=Image.new('RGB',(W*S,H*S+22),(18,18,18)); pg.paste(fim,(0,22)); ImageDraw.Draw(pg).text((5,4),p.title,fill=(240,240,240),font=FONT)
        out.append(pg)
    return out
ks=['raio','gelo','vapor0','vapor1','vapor2','combo']; fr_={k:run(k) for k in ks}
pw,ph=fr_['raio'][0].size; pages=[]
for t in range(N):
    P=Image.new('RGB',(pw*2+6,ph*3+12),(22,22,22))
    for i,k in enumerate(ks): P.paste(fr_[k][t],((i%2)*(pw+6),(i//2)*(ph+6)))
    pages.append(P)
pages[0].save('/tmp/art/previa-agua-elementos.gif',save_all=True,append_images=pages[1:],duration=[70]*(N-1)+[1200],loop=0)
s=Image.new('RGB',(pages[0].width,pages[0].height)); pages[22].save('/tmp/art/q22.png'); pages[36].save('/tmp/art/q36.png'); print(pages[0].size)
