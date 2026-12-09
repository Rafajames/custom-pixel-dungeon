src=open('/tmp/art/previa_cenas.py').read().split("import sys\nfor f")[0]
src=src.replace("k=a[yy,xx,3]/255*am*1.2;","k=a[yy,xx,3]/255*am*1.2*getattr(s,'pa',1.0);")
src=src.replace("arr[Y,X]=arr[Y,X]*(1-k)+255*k","arr[Y,X]=arr[Y,X]*(1-k)+np.array(getattr(s,'pc',(255,255,255)))*k")
exec(src)
HG=tile(6*16+5); GR=tile(2)
_orig_render=Scene.render
def render2(s,t,actors,extra=None):
    def ex(im):
        for (x,y),v in getattr(s,'deco',{}).items():
            if v=='hg': im.alpha_composite(HG,(x*16,y*16))
            elif v=='gr': im.alpha_composite(GR,(x*16,y*16))
            elif v=='web':
                d=ImageDraw.Draw(im); X,Y=x*16,y*16; c=(220,220,220,200)
                d.line([(X,Y),(X+15,Y+15)],fill=c); d.line([(X+15,Y),(X,Y+15)],fill=c); d.line([(X+8,Y),(X+8,Y+15)],fill=c); d.line([(X,Y+8),(X+15,Y+8)],fill=c)
                d.ellipse([X+4,Y+4,X+11,Y+11],outline=c)
            elif isinstance(v,tuple) and v[0]=='plant':
                h=v[1]; d=ImageDraw.Draw(im); X,Y=x*16,y*16; rg=random.Random(x*31+y)
                for _ in range(5):
                    px=X+rg.randint(1,14); py=Y+rg.randint(9,15); hh=int(h*rg.uniform(.5,1))
                    d.line([(px,py),(px+rg.randint(-1,1),py-hh)],fill=(60,170+rg.randint(0,50),60,255))
        if extra: extra(im)
    return _orig_render(s,t,actors,ex)
Scene.render=render2
def dry():
    g=base_grid()
    for y in range(TH):
        for x in range(TW):
            if g[y][x]=='water': g[y][x]='floor'
    return g
def bolt_to(s,t,t0,tx,col,steps=5):
    if t0<=t<t0+steps:
        k=(t-t0)/(steps-1); s.dot(1*16+13+k*(tx*16+8-(1*16+13)),3*16+8,col,4,.3)
def side(a,b,name):
    pages=[]
    for i in range(len(a)):
        P=Image.new('RGB',(a[0].width*2+8,a[0].height),(22,22,22)); P.paste(a[i],(0,0)); P.paste(b[i],(a[0].width+8,0)); pages.append(P)
    pages[0].save('/tmp/art/'+name+'.gif',save_all=True,append_images=pages[1:],duration=[70]*(len(pages)-1)+[1300],loop=0)
    pages[len(pages)//2-8].save('/tmp/p/'+name+'.png')
def single(a,name):
    a[0].save('/tmp/art/'+name+'.gif',save_all=True,append_images=a[1:],duration=[70]*(len(a)-1)+[1300],loop=0)
    a[len(a)//2-8].save('/tmp/p/'+name+'.png')
# 1 TEIA
def teia():
    s=Scene('1. FOGO QUEIMA A TEIA EM CADEIA',dry(),11)
    webs=[(4,3),(5,3),(6,3),(7,3),(7,2),(7,4),(8,3)]; s.deco={c:'web' for c in webs}
    burn={}; out=[]
    for t in range(N):
        bolt_to(s,t,6,4,(255,170,60))
        if t==11: burn[(4,3)]=t
        for c,tb in list(burn.items()):
            if t==tb+3:
                for n in webs:
                    if n not in burn and abs(n[0]-c[0])+abs(n[1]-c[1])==1: burn[n]=t
        for c,tb in burn.items():
            if tb<=t<tb+8:
                if t==tb: s.deco.pop(c,None); s.g[c[1]][c[0]]='floor'
                for _ in range(3): s.dot(c[0]*16+s.rng.uniform(1,15),c[1]*16+s.rng.uniform(4,15),(238,119,34),4,.6,0,-30)
        stuck=(8,3) not in burn or t<burn[(8,3)]
        r=flip(fr(RAT,0 if stuck else 6+(t//3)%5,16,15))
        rx=8*16 if stuck else 8*16+min(16,(t-burn[(8,3)])*2)
        if not stuck and t-burn[(8,3)]<20: r=tint(r,(255,120,40),.3)
        acts=[(mage_frame(t,6),1*16+2,3*16+1),(r,rx,3*16+1)]
        out.append(s.render(t,acts))
    single(out,'previa-1-teia')
# 2 FUMAÇA
def fumaca():
    s=Scene('2. GRAMA QUEIMANDO SOLTA FUMAÇA (NÃO BLOQUEIA A VISÃO)',dry(),12); s.pc=(120,120,125); s.pa=.75
    grass=[(x,y) for y in range(2,6) for x in range(5,10)]; s.deco={c:'hg' for c in grass}
    burn={}; out=[]
    for t in range(N):
        bolt_to(s,t,6,5,(255,170,60))
        if t==11: burn[(5,3)]=t
        for c,tb in list(burn.items()):
            if t==tb+2:
                for n in grass:
                    if n not in burn and abs(n[0]-c[0])+abs(n[1]-c[1])==1 and s.rng.random()<.8: burn[n]=t
        for c,tb in burn.items():
            if tb<=t<tb+10:
                if t==tb+4: s.deco.pop(c,None); s.g[c[1]][c[0]]='emb'
                for _ in range(2): s.dot(c[0]*16+s.rng.uniform(1,15),c[1]*16+s.rng.uniform(4,15),(238,119,34),4,.6,0,-30)
            if tb+3<=t<tb+40 and t%3==0 and s.rng.random()<.5: s.puff(c[0],c[1],1)
        acts=[(mage_frame(t,6),1*16+2,3*16+1),(flip(fr(RAT,(t//6)%2,16,15)),10*16,4*16+1)]
        out.append(s.render(t,acts))
    single(out,'previa-2-fumaca')
# 3 GÁS: FOGO x RAIO
def gas(kind):
    s=Scene('GÁS + FOGO (JÁ EXISTE)' if kind=='fogo' else '3. GÁS + RAIO (NOVO): EXPLOSÃO ELÉTRICA',dry(),13); s.pc=(80,255,96); s.pa=.6
    cells=[(x,y) for y in range(2,6) for x in range(5,10) if (x-7)**2+(y-3.5)**2<=5]; out=[]; boom=13
    for t in range(N):
        if t<boom and t%2==0:
            for c in cells:
                if s.rng.random()<.5: s.puff(c[0],c[1],1)
        if kind=='fogo': bolt_to(s,t,6,5,(255,170,60),7)
        if t==boom:
            s.puffs=[]
            for c in cells:
                for _ in range(4):
                    a=s.rng.uniform(0,6.28); sp=s.rng.uniform(10,50)
                    col=(255,190,80) if kind=='fogo' else s.rng.choice([(255,255,255),(140,190,255),(90,140,255)])
                    s.dot(c[0]*16+8,c[1]*16+8,col,8 if kind=='fogo' else 5,.6,math.cos(a)*sp,math.sin(a)*sp)
            s.txt.append([7*16,3*16-4,'-20',(255,230,90),1.2]); s.txt.append([8*16,4*16-4,'-20',(255,230,90),1.2])
        if kind=='raio' and boom<t<boom+12 and t%2==0:
            for c in cells:
                if s.rng.random()<.5:
                    a=-s.rng.uniform(0,math.pi); sp=s.rng.uniform(20,40); lf=s.rng.uniform(.5,1)
                    s.parts.append([c[0]*16+s.rng.uniform(2,14),c[1]*16+s.rng.uniform(2,14),(255,255,255),5,lf,lf,sp*math.cos(a),sp*math.sin(a),True])
        if kind=='fogo' and boom<t<boom+14:
            for c in cells:
                if s.rng.random()<.4: s.dot(c[0]*16+s.rng.uniform(1,15),c[1]*16+s.rng.uniform(4,15),(238,119,34),4,.6,0,-30)
        def fx(im,t=t):
            if kind=='raio' and 6<=t<boom+8:
                rn=random.Random(t); d=ImageDraw.Draw(im)
                if t<boom+1:
                    pts=[(1*16+14,3*16+7)]; x=pts[0][0]
                    while x<7*16: x+=8; pts.append((x,3*16+8+rn.randint(-4,4)))
                    d.line(pts,fill=(255,255,255,255),width=1)
                else:
                    for _ in range(6):
                        a=rn.uniform(0,6.28); L=rn.uniform(16,40); px,py=7*16+8,3*16+16; pts=[(px,py)]
                        for k in range(4): px+=math.cos(a)*L/4+rn.randint(-3,3); py+=math.sin(a)*L/4+rn.randint(-3,3); pts.append((px,py))
                        d.line(pts,fill=(200,225,255,230),width=1)
            if boom<=t<boom+3:
                d=ImageDraw.Draw(im); r=(t-boom+1)*16; col=(255,200,120) if kind=='fogo' else (170,205,255)
                ov=Image.new('RGBA',im.size,(0,0,0,0)); od=ImageDraw.Draw(ov); od.ellipse([7*16+8-r,3*16+16-r,7*16+8+r,3*16+16+r],fill=col+(55,),outline=col+(200,),width=2); im.alpha_composite(ov)
        acts=[(mage_frame(t,6),1*16+2,3*16+1)]
        for (x,y) in [(7,3),(8,4)]:
            if t<boom: acts.append((flip(fr(RAT,(t//6)%2,16,15)),x*16,y*16+1))
            elif t<boom+16:
                r=flip(fr(RAT,11+min(3,(t-boom)//4),16,15))
                if kind=='raio' and t%2==0: r=tint(r,(255,255,255),.7)
                if kind=='fogo': r=tint(r,(255,120,40),.35)
                acts.append((r,x*16,y*16+1))
        out.append(s.render(t,acts,fx))
    return out
# 8 VAPOR + GELO
def vapor_gelo():
    s=Scene('8. VAPOR + GELO: VIRA NEBLINA GELADA E DEIXA LENTO',dry(),18)
    cells=[(x,y) for y in range(2,6) for x in range(5,10) if (x-7)**2+(y-3.5)**2<=5]
    rats=[[6.0,2.0],[9.0,4.0]]; outside=[3.0,5.0]; out=[]; hit=14
    for t in range(N):
        s.pc=(255,255,255) if t<hit else (175,215,255)
        if t%2==0:
            for c in cells:
                if s.rng.random()<(.5 if t<hit else .45): s.puff(c[0],c[1],1)
        bolt_to(s,t,6,6,(230,245,255),8)
        if t==hit:
            for c in cells:
                for _ in range(3): s.dot(c[0]*16+s.rng.uniform(2,14),c[1]*16+s.rng.uniform(2,14),(235,248,255),3,.5)
        if t>=hit and t%3==0:
            for c in cells:
                if s.rng.random()<.35: s.dot(c[0]*16+s.rng.uniform(2,14),c[1]*16+s.rng.uniform(0,6),(245,252,255),2,1.0,0,7)
        if t==hit+3: s.txt.append([6*16-4,2*16-6,'LENTO',(160,220,255),1.4]); s.txt.append([9*16-4,4*16-6,'LENTO',(160,220,255),1.4])
        slow=t>=hit
        sp=1/16 if slow else 1/5
        rats[0][0]=6+math.sin(t*sp*.6)*0.6; rats[1][0]=9-math.sin(t*sp*.6)*0.6
        outside[0]=3+ (t%40)/40*2
        acts=[(mage_frame(t,6),1*16+2,3*16+1)]
        for (x,y) in rats:
            r=flip(fr(RAT,6+(t//(8 if slow else 3))%5,16,15))
            if slow: r=tint(r,(150,210,255),.4)
            acts.append((r,x*16,y*16+1))
        acts.append((fr(RAT,6+(t//3)%5,16,15),outside[0]*16,outside[1]*16+1))
        out.append(s.render(t,acts))
    single(out,'previa-8-vapor-gelo')
# 9 ÁGUA + REGENERAÇÃO
def regen(water):
    g=dry()
    if water:
        for (x,y) in [(6,2),(7,2),(6,3),(7,3),(8,3),(6,4),(7,4)]: g[y][x]='water'
    s=Scene('9. PERTO DA ÁGUA: CRESCE MAIS E MAIS RÁPIDO' if water else 'LONGE DA ÁGUA (COMO HOJE)',g,19); s.deco={}
    cx,cy=7,3; out=[]
    near=lambda x,y: any(abs(x-a)<=1 and abs(y-b)<=1 and s.g[b][a]=='water' for a in range(TW) for b in range(TH))
    for t in range(N):
        bolt_to(s,t,6,7,(110,230,110))
        if t>=12:
            for y in range(1,TH-1):
                for x in range(2,TW-1):
                    if s.g[y][x]=='wall': continue
                    d=math.hypot(x-cx,y-cy); nw=water and near(x,y)
                    R=3.2 if nw else 2.0; speed=2 if nw else 4; hmax=11 if nw else 6
                    if d<=R:
                        h=min(hmax,max(0,(t-12-d*speed)/ (2 if nw else 3)))
                        if h>0: s.deco[(x,y)]=('plant',h)
        acts=[(mage_frame(t,6),1*16+2,3*16+1)]
        out.append(s.render(t,acts))
    return out
import sys
w=sys.argv[1:] or ['teia','fumaca','gas','vapor','regen']
if 'teia' in w: teia()
if 'fumaca' in w: fumaca()
if 'gas' in w: side(gas('fogo'),gas('raio'),'previa-3-gas-raio')
if 'vapor' in w: vapor_gelo()
if 'regen' in w: side(regen(False),regen(True),'previa-9-agua-regeneracao')
print('ok')
