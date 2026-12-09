import re
src=open('/tmp/art/previa_agua.py').read().split("def run(kind):")[0]
src=src.replace("arr[Y,X]*(1-k)+255*k","arr[Y,X]*(1-k)+np.array(getattr(p,'pc',(255,255,255)))*k")
exec(src)
import math
RING=Image.open(A+'effects/ripple.png').convert('RGBA')
def beam(arr,y,x0,x1,col,w=3):
    im=Image.fromarray(np.clip(arr,0,255).astype('uint8')); d=ImageDraw.Draw(im)
    d.line([(x0,y),(x1,y)],fill=col,width=w); d.line([(x0,y),(x1,y)],fill=(255,255,255),width=max(1,w-2)); return np.array(im).astype(float)
def mix(arr,c,col,f):
    x0,y0=c[0]*16,c[1]*16; arr[y0:y0+16,x0:x0+16]=arr[y0:y0+16,x0:x0+16]*(1-f)+np.array(col)*f
def cellprog(t,t0,i,step=1,dur=10): return max(0,min(1,(t-t0-i*step)/dur))
ORDER=[(4,2),(4,3),(5,2),(5,3),(6,2),(6,3),(7,3)]
def run(kind):
    titles={'desint':'DESINTEGRAÇÃO: SÓ A LINHA DO FEIXE','corr':'CORROSÃO: POÇA ÁCIDA','onda':'ONDA: A ÁGUA ANDA CASAS (FORÇA)','terra':'TERRA VIVA: LAMA LENTA','luz':'LUZ PRISMÁTICA: REFLEXO','regen':'REGENERAÇÃO: PLANTAS NA POÇA'}
    p=Pan(titles[kind],hash(kind)%100,{c:'water' for c in POOL},kind); p.fc=(255,255,255); out=[]
    gs=[(5,2),(7,3)]; rng=p.rng
    if kind=='onda' : p.base=p.base
    for t in range(N):
        mi=mi_of(t,6); gl=[]; dxs=[0,0]
        hit=14<=t
        if kind=='onda' and t>=14:
            k=min(1,(t-14)/8); dxs=[int(10*k),int(14*k)]
            if t>=60: dxs=[int(10*(1-(t-60)/10)) if t<70 else 0, int(14*(1-(t-60)/10)) if t<70 else 0]
        if kind=='terra' and t>=20: dxs=[(t//10)%2*2,(t//9)%2*2]
        # estados de cor dos gnolls
        tintc=(); amt=0
        if kind=='corr' and 18<=t<62: tintc,amt=((1,),60)
        if kind=='terra' and 20<=t<70: tintc,amt=((0,),25)
        if kind=='luz' and 14<=t<44: tintc,amt=((0,1,2),70) if t%2==0 else ((),0)
        if kind=='desint' and 12<=t<30: tintc,amt=((0,),60) if t%3==0 else ((),0)
        if kind=='regen' and 16<=t<70: tintc,amt=((1,),40)
        gl=[(gs[i][0],gs[i][1],tintc,amt,dxs[i]) for i in range(2)]
        im=draw(p,t,mi,gl)
        # projéteis
        cols={'desint':(210,150,255),'corr':(150,220,90),'onda':(230,240,255),'terra':(140,110,70),'luz':(255,245,170),'regen':(110,230,110)}
        if kind not in('desint',): bolt(p,t,6,cols[kind],kind)
        arr=parts(p,im); arr=puffs(p,arr)
        if kind=='desint' and 8<=t<34:
            arr=beam(arr,3*16+8,1*16+13,int((8+min(1,(t-8)/6)*(7-1.2)*16)),(190,120,255),3)
            for i,c in enumerate([(4,3),(5,3),(6,3),(7,3)]):
                pr=cellprog(t,10,i,2,6)
                if pr>0:
                    mix(arr,c,(44,41,39),min(1,pr)); p.cells[c]='floor' if pr>=1 else 'water'
                    if p.rng.random()<.5 and t%2==0 and pr<1: p.__dict__.setdefault('puffs',[]).append([c[0]*16+p.rng.uniform(3,13),c[1]*16+p.rng.uniform(6,14),1.0,1.0,-p.rng.uniform(10,15),p.rng.uniform(0,360),p.rng.uniform(-180,180)])
        if kind=='desint' and t>=34:
            for c in POOL: pass
        if kind=='corr':
            p.pc=(190,230,110)
            for i,c in enumerate(sorted(POOL)):
                pr=cellprog(t,14,i,1,8)*(1-cellprog(t,62,i,1,8))
                if pr>0: mix(arr,c,(110,170,40),.65*pr)
            if 16<=t<60 and t%3==0:
                for c in POOL: p.__dict__.setdefault('puffs',[]).append([c[0]*16+p.rng.uniform(3,13),c[1]*16+p.rng.uniform(6,14),1.0,1.0,-p.rng.uniform(10,15),p.rng.uniform(0,360),p.rng.uniform(-180,180)]) if p.rng.random()<.45 else None
            if 18<=t<60 and t%4==0:
                for (cx,cy) in gs: p.parts.append([cx*16+p.rng.uniform(3,10),cy*16+p.rng.uniform(5,12),(150,220,70),2,.6,.6,10,0,False,1.0])
        if kind=='onda':
            for j,r0 in enumerate((14,20,26)):
                if r0<=t<r0+14:
                    k=(t-r0)/13; sz=int(16*(1+k*5)); ring=RING.resize((sz,sz),Image.NEAREST); a=np.array(ring).astype(float); a[...,3]=a[...,3]*(a[...,0]>128)
                    cx0,cy0=5*16+8-sz//2,2*16+8-sz//2
                    for yy in range(sz):
                        for xx in range(sz):
                            X,Y=cx0+xx,cy0+yy
                            if 0<=X<W and 0<=Y<H and a[yy,xx,3]>0: arr[Y,X]=arr[Y,X]*(1-.8*(1-k)*a[yy,xx,3]/255)+255*.8*(1-k)*a[yy,xx,3]/255
            BL=[(4,2),(5,2),(6,2),(4,3),(5,3),(6,3)]; NEW=[(2,2),(2,3),(8,2),(8,3)]
            if t>=14:
                for c in BL:
                    if p.cells.get(c)=='water' or t<16: mix(arr,c,(44,41,39),1.0); p.cells[c]='floor'
                if 14<=t<17:
                    for c in BL:
                        for _ in range(3):
                            sgn=-1 if c[0]<5 else 1 if c[0]>5 else p.rng.choice((-1,1))
                            p.parts.append([c[0]*16+8,c[1]*16+8,(90,150,230),3,.7,.7,p.rng.uniform(-40,-15),sgn*p.rng.uniform(40,75),False,1.0])
                for i,c in enumerate(NEW):
                    if t>=26+i: p.cells[c]='water'
            for c in NEW:
                if p.cells.get(c)=='water' and 26<=t<32: mix(arr,c,(200,225,255),.5)
        if kind=='terra':
            if 12<=t<24:
                for _ in range(3): p.parts.append([5*16+p.rng.uniform(0,16),2*16-4,(100+p.rng.randint(0,40),95+p.rng.randint(0,30),80),5,.7,.7,40,0,False,1.0])
            for i,c in enumerate(sorted(POOL)):
                pr=cellprog(t,18,i,1,8)*(1-cellprog(t,70,i,1,8))
                if pr>0: mix(arr,c,(98,72,44),.8*pr)
            if 18<=t<60 and t%7==0:
                for (cx,cy) in gs: p.parts.append([cx*16+p.rng.uniform(2,10),cy*16+14,(70,50,30),2,.8,.8,-6,0,False,1.0])
        if kind=='luz':
            if 14<=t<44:
                f=math.sin((t-14)/30*math.pi)
                yy,xx=np.mgrid[0:H,0:W]
                for c in POOL:
                    d=np.hypot(xx-(c[0]*16+8),yy-(c[1]*16+8)); arr+=np.array((255,240,150))[None,None,:]*np.clip(1-d/30,0,1)[...,None]**2*f*.35
                rn=random.Random(t//3)
                for _ in range(3):
                    sx,sy=rn.choice(POOL); ang=rn.uniform(-2.6,-.5); L=rn.uniform(30,60)
                    arr=zap(arr,[(sx*16+8,sy*16+8),(sx*16+8+math.cos(ang)*L,sy*16+8+math.sin(ang)*L)],(255,245,170),1)
                if t%2==0:
                    for c in POOL: p.parts.append([c[0]*16+p.rng.uniform(2,14),c[1]*16+p.rng.uniform(2,14),(255,250,200),2,.4,.4,0,0,True,1.0])
        if kind=='regen':
            rg=random.Random(3)
            for c in POOL:
                for _ in range(4):
                    px=c[0]*16+rg.randint(1,14); py=c[1]*16+rg.randint(4,15); hh=rg.randint(3,7); sh=cellprog(t,16,0,1,14)
                    hgt=int(hh*max(0,min(1,(t-16-rg.randint(0,10))/12)))
                    for k in range(hgt):
                        if 0<=py-k<H: arr[py-k,px]=(70,170+rg.randint(0,50),60)
                if (c[0]+c[1])%2==0 and t>=24:
                    ox,oy=c[0]*16+8,c[1]*16+8
                    for yy in range(-2,3):
                        for xx in range(-4,5):
                            if xx*xx/16+yy*yy/4<=1 and t>=24+(c[0]%3)*3: arr[oy+yy,ox+xx]=(60,150,70)
        fim=Image.fromarray(np.clip(arr,0,255).astype('uint8')).resize((W*S,H*S),Image.NEAREST)
        pg=Image.new('RGB',(W*S,H*S+22),(18,18,18)); pg.paste(fim,(0,22)); ImageDraw.Draw(pg).text((5,4),p.title,fill=(240,240,240),font=FONT)
        out.append(pg)
    return out
if __name__=='__main__':
    ks=['desint','corr','onda','terra','luz','regen']; fr_={k:run(k) for k in ks}
    pw,ph=fr_['desint'][0].size; pages=[]
    for t in range(N):
        P=Image.new('RGB',(pw*2+6,ph*3+12),(22,22,22))
        for i,k in enumerate(ks): P.paste(fr_[k][t],((i%2)*(pw+6),(i//2)*(ph+6)))
        pages.append(P)
    pages[0].save('/tmp/art/previa-varinhas-agua.gif',save_all=True,append_images=pages[1:],duration=[70]*(N-1)+[1200],loop=0)
    pages[24].save('/tmp/art/v24.png'); pages[40].save('/tmp/art/v40.png'); print('ok')
