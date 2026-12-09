import random, math, numpy as np
from PIL import Image, ImageDraw, ImageFont
from scipy.ndimage import binary_dilation
A='/home/claude/custom-pixel-dungeon/core/src/main/assets/'
TS=Image.open(A+'environment/REFERENCE_tiles_sewers.png').convert('RGBA')
tile=lambda i: TS.crop(((i%16)*16,(i//16)*16,(i%16)*16+16,(i//16)*16+16))
FLOORS=[tile(0),tile(16+0)] if False else [tile(0)]
EMB=tile(3); WALL=tile(7*16)
WTEX=np.array(Image.open(A+'environment/water0.png').convert('RGB'))
STM=Image.open(A+'effects/specks/steam.png').convert('RGBA')
FONT=ImageFont.truetype(A+'fonts/pixel_font.ttf',16)
MAGE=Image.open(A+'sprites/chars/mage.png').convert('RGBA'); RAT=Image.open(A+'sprites/chars/rat.png').convert('RGBA'); GN=Image.open(A+'sprites/chars/gnoll.png').convert('RGBA')
def fr(sh,i,w,h): c=sh.width//w; return sh.crop(((i%c)*w,(i//c)*h,(i%c)*w+w,(i//c)*h+h))
flip=lambda im: im.transpose(Image.FLIP_LEFT_RIGHT)
TW,TH=12,7; W,H=TW*16,TH*16; S=4; N=90
rng0=np.random.default_rng(3)
ICE=np.zeros((16,16,3)); ICE[:]=[186,224,246]
for _ in range(16): ICE[rng0.integers(0,16),rng0.integers(0,16)]=[240,250,255]
for _ in range(5):
    y,x=rng0.integers(0,15),rng0.integers(0,13); ICE[y,x:x+3]=[160,205,238]
def stitchmask(grid,x,y,val):
    b=0
    nb=lambda xx,yy: grid[yy][xx] if 0<=xx<TW and 0<=yy<TH else 'wall'
    for bit,(dx,dy) in ((1,(0,-1)),(2,(1,0)),(4,(0,1)),(8,(-1,0))):
        v=nb(x+dx,y+dy)
        if v not in (val,'wall') and not (val=='water' and v=='ice') and not (val=='ice' and v=='water'): b+=bit
    return np.array(tile(32+b))
class Scene:
    def __init__(s,title,grid,seed):
        s.title=title; s.g=[list(r) for r in grid]; s.rng=random.Random(seed); s.parts=[]; s.puffs=[]; s.txt=[]
    def render(s,t,actors,extra=None):
        img=np.zeros((H,W,3))
        for y in range(TH):
            for x in range(TW):
                v=s.g[y][x]; X,Y=x*16,y*16
                if v=='wall': img[Y:Y+16,X:X+16]=np.array(WALL)[...,:3]; continue
                base=np.array(EMB if v=='emb' else FLOORS[0])[...,:3].astype(float)
                img[Y:Y+16,X:X+16]=base
                if v in('water','ice'):
                    if v=='water':
                        ox=int(t*.6)
                        tex=np.array([[WTEX[(Y+j)%32,(X+i+ox)%32] for i in range(16)] for j in range(16)]).astype(float)
                    else: tex=ICE.copy()
                    m=stitchmask(s.g,x,y,v); edge=m[...,3]>0
                    out=tex.copy()
                    if v=='water':
                        out[edge]=out[edge]*(1-m[edge][:,3:4]/255)+m[edge][:,:3]*(m[edge][:,3:4]/255)
                    else:
                        out[edge]=base[edge]
                        rim=binary_dilation(edge)&~edge; out[rim]=[236,248,255]
                    img[Y:Y+16,X:X+16]=out
        im=Image.fromarray(np.clip(img,0,255).astype('uint8')).convert('RGBA')
        if extra: extra(im)
        for a in actors: im.alpha_composite(a[0],(int(a[1]),int(a[2])))
        arr=np.array(im.convert('RGB')).astype(float)
        dt=.06; keep=[]
        for q in s.parts:
            x,y,col,size,life,left,vx,vy,add=q; f=left/life; sz=size*f if add else size
            am=min(1,(1-f)*5) if f>.8 else 1
            n=max(1,round(sz)); x0,y0=int(x-sz/2),int(y-sz/2)
            for yy in range(y0,y0+n):
                for xx in range(x0,x0+n):
                    if 0<=xx<W and 0<=yy<H:
                        arr[yy,xx]= arr[yy,xx]+np.array(col)*am*.8 if add else arr[yy,xx]*(1-am)+np.array(col)*am
            q[0]+=vx*dt; q[1]+=vy*dt; q[5]-=dt
            if not add: q[7]+=120*dt
            if q[5]>0: keep.append(q)
        s.parts=keep; keep=[]
        for q in s.puffs:
            x,y,life,left,vy,ang,av=q; pr=1-left/life; am=math.sqrt(max(0,(pr if pr<.5 else 1-pr)*.5)); sc=1+pr
            p=STM.rotate(ang,expand=True); p=p.resize((max(1,int(p.width*sc*1.4)),)*2,Image.NEAREST); a=np.array(p).astype(float)
            h,w=a.shape[:2]; x0,y0=int(x-w/2),int(y-h/2)
            for yy in range(h):
                for xx in range(w):
                    X,Y=x0+xx,y0+yy
                    if 0<=X<W and 0<=Y<H and a[yy,xx,3]>0: k=a[yy,xx,3]/255*am*1.2; arr[Y,X]=arr[Y,X]*(1-k)+255*k
            q[1]+=vy*.07; q[5]+=av*.07; q[3]-=.07
            if q[3]>0: keep.append(q)
        s.puffs=keep
        out=Image.fromarray(np.clip(arr,0,255).astype('uint8')).resize((W*S,H*S),Image.NEAREST)
        d=ImageDraw.Draw(out); keep=[]
        for q in s.txt:
            x,y,txt,col,left=q; d.text((x*S,(y-(1.2-left)*14)*S),txt,fill=col,font=FONT,stroke_width=2,stroke_fill=(0,0,0)); q[4]-=.06
            if q[4]>0: keep.append(q)
        s.txt=keep
        page=Image.new('RGB',(W*S,H*S+30),(18,18,18)); page.paste(out,(0,30)); ImageDraw.Draw(page).text((8,6),s.title,fill=(240,240,240),font=FONT)
        return page
    def puff(s,cx,cy,n=1):
        for _ in range(n): s.puffs.append([cx*16+s.rng.uniform(3,13),cy*16+s.rng.uniform(5,14),1.0,1.0,-s.rng.uniform(10,15),s.rng.uniform(0,360),s.rng.uniform(-180,180)])
    def dot(s,x,y,col,size,life,vx=0,vy=0,add=True): s.parts.append([x,y,col,size,life,life,vx,vy,add])
def tint(img,col,a):
    px=np.array(img).astype(float); m=px[...,3]>0; px[m,:3]=px[m,:3]*(1-a)+np.array(col)*a; return Image.fromarray(px.astype('uint8'))
def mage_frame(t,t0): return fr(MAGE,13 if t0<=t<t0+3 else 14 if t<t0+6 and t>=t0 else 15 if t0+6<=t<t0+8 else (t//5)%2,12,15)
def base_grid():
    g=[['wall']*TW]+[['floor']*TW for _ in range(TH-2)]+[['wall']*TW]
    for y in range(TH): g[y][TW-1]='wall'
    for (x,y) in [(5,2),(6,2),(7,2),(4,3),(5,3),(6,3),(7,3),(8,3),(5,4),(6,4),(7,4),(8,4),(6,5),(7,5),(4,4)]: g[y][x]='water'
    return g
def save(frames,name):
    frames[0].save('/tmp/art/'+name+'.gif',save_all=True,append_images=frames[1:],duration=[70]*(len(frames)-1)+[1300],loop=0)
    frames[len(frames)//3].save('/tmp/art/'+name+'_q.png')

# ---------- GELO ----------
def gelo():
    s=Scene('VARINHA DE GELO NA ÁGUA: +50% DANO, CONGELA 2X, GELO COM A BORDA DA ÁGUA',base_grid(),1)
    rats=[(6,3),(7,4),(9,2)]; out=[]; frozen=set()
    order=sorted([(x,y) for y in range(TH) for x in range(TW) if s.g[y][x] in('water','floor') and (x-6)**2+(y-3)**2<=5],key=lambda c:(c[0]-6)**2+(c[1]-3)**2)
    for t in range(N):
        if 6<=t<12:
            k=(t-6)/5; s.dot(1*16+13+k*(5*16-5),3*16+8,(230,245,255),3,.3)
        if t>=12:
            for i,c in enumerate(order):
                if t==12+int(math.sqrt((c[0]-6)**2+(c[1]-3)**2)*3):
                    s.g[c[1]][c[0]]='ice'
                    for _ in range(4): s.dot(c[0]*16+s.rng.uniform(2,14),c[1]*16+s.rng.uniform(2,14),(240,250,255),3,.5)
        if t==13:
            s.txt.append([6*16+1,3*16-4,'-18',(255,230,90),1.2]); s.txt.append([7*16+1,4*16-4,'-18',(255,230,90),1.2])
        if t>=12 and t%3==0:
            for c in order: 
                if s.rng.random()<.2: s.dot(c[0]*16+s.rng.uniform(2,14),c[1]*16+s.rng.uniform(0,6),(245,252,255),2,1.0,0,7)
        acts=[(mage_frame(t,6),1*16+2,3*16+1)]
        for (x,y) in rats:
            fz= t>=14 and s.g[y][x]=='ice'
            r=flip(fr(RAT,0 if fz else (t//6)%2,16,15))
            if fz: r=tint(r,(150,210,255),.55)
            acts.append((r,x*16,y*16+1))
        out.append(s.render(t,acts))
    save(out,'previa-gelo')
# ---------- DESINTEGRAÇÃO ----------
def desint():
    s=Scene('DESINTEGRAÇÃO: SÓ A LINHA EVAPORA E O PISO FICA QUEIMADO',base_grid(),2)
    rats=[(5,3),(8,3),(6,4)]; out=[]; dead=set()
    line=[(x,3) for x in range(2,TW-1)]
    for t in range(N):
        def beam(im,t=t):
            if 8<=t<22:
                d=ImageDraw.Draw(im); a=1-(t-8)/14; y=3*16+8; x0=1*16+13; x1=(TW-1)*16
                d.line([(x0,y),(x1,y)],fill=(255,80,200,int(255*a)),width=5); d.line([(x0,y),(x1,y)],fill=(255,230,255,int(255*a)),width=2)
        if t==9:
            for (x,y) in line:
                was=s.g[y][x]; s.g[y][x]='emb'
                if was=='water': s.puff(x,y,4)
                for _ in range(3): s.dot(x*16+s.rng.uniform(1,15),y*16+s.rng.uniform(4,14),(238,119,34),4,.6,0,-25)
            s.txt.append([5*16,3*16-4,'-24',(255,230,90),1.2]); s.txt.append([8*16,3*16-4,'-24',(255,230,90),1.2])
        if 10<=t<40 and t%4==0:
            for (x,y) in line:
                if s.rng.random()<.25: s.dot(x*16+s.rng.uniform(3,13),y*16+s.rng.uniform(8,14),(238,119,34),2,.5,0,-15)
        acts=[(mage_frame(t,6),1*16+2,3*16+1)]
        for (x,y) in rats:
            if y==3 and t>=9:
                k=min(4,(t-9)//3)
                if t>=9+15: continue
                r=flip(fr(RAT,11+k if k<4 else 14,16,15))
            else: r=flip(fr(RAT,(t//6)%2,16,15))
            acts.append((r,x*16,y*16+1))
        out.append(s.render(t,acts,beam))
    save(out,'previa-desintegracao')
# ---------- ONDA DE CHOQUE ----------
RING=Image.open(A+'effects/ripple.png').convert('RGBA')
def onda():
    s=Scene('ONDA DE CHOQUE: A ÁGUA SAI DO CENTRO E ANDA CASAS PARA FORA',base_grid(),3)
    cx,cy=6,3; R=2; push=2
    rats=[[6,3,0],[8,4,0],[5,2,0]]; out=[]; flying=[]
    for t in range(N):
        if 6<=t<11:
            k=(t-6)/4; s.dot(1*16+13+k*(5*16-10),3*16+8,(230,240,255),3,.3)
        if t==11:
            moves=[]
            for y in range(TH):
                for x in range(TW):
                    if s.g[y][x]=='water' and max(abs(x-cx),abs(y-cy))<=R:
                        dx=(x>cx)-(x<cx); dy=(y>cy)-(y<cy)
                        if dx==0 and dy==0: dx=1
                        tx,ty=x,y
                        for _ in range(push):
                            nx,ny=tx+dx,ty+dy
                            if 0<=nx<TW and 0<=ny<TH and s.g[ny][nx]!='wall': tx,ty=nx,ny
                        moves.append(((x,y),(tx,ty)))
            for (a,b) in moves: s.g[a[1]][a[0]]='floor'
            for (a,b) in moves:
                flying.append([a,b,0])
                for _ in range(4): s.dot(a[0]*16+8,a[1]*16+8,(110,170,230),3,.8,(b[0]-a[0])*35+s.rng.uniform(-10,10),(b[1]-a[1])*30-45,add=False)
            for r in rats:
                dx=(r[0]>cx)-(r[0]<cx); dy=(r[1]>cy)-(r[1]<cy)
                if dx==0 and dy==0: dx=1
                r.append((dx,dy))
            s.txt.append([6*16,3*16-4,'-15',(255,230,90),1.2])
        if t==19:
            for (a,b,_) in flying:
                if s.g[b[1]][b[0]]!='wall': s.g[b[1]][b[0]]='water'
        def ring(im,t=t):
            for j,r0 in enumerate((11,15)):
                if r0<=t<r0+12:
                    k=(t-r0)/11; sz=int(16+k*16*2*(R+1)); rg=RING.resize((sz,sz),Image.NEAREST); a=np.array(rg); a[...,3]=(a[...,3]*(1-k)*(a[...,0]>100)).astype('uint8')
                    im.alpha_composite(Image.fromarray(a),(cx*16+8-sz//2,cy*16+8-sz//2))
        acts=[(mage_frame(t,6),1*16+2,3*16+1)]
        for r in rats:
            ox=oy=0
            if t>=11:
                k=min(1,(t-11)/7); ox=r[3][0]*16*push*k; oy=r[3][1]*16*push*k
                ex=r[0]+r[3][0]*push; ey=r[1]+r[3][1]*push
                ex=min(max(ex,1),TW-2); ey=min(max(ey,1),TH-2); ox=(ex-r[0])*16*k; oy=(ey-r[1])*16*k
            rr=flip(fr(RAT,(t//6)%2,16,15))
            acts.append((rr,r[0]*16+ox,r[1]*16+1+oy))
        out.append(s.render(t,acts,ring))
    save(out,'previa-onda')
import sys
for f in sys.argv[1:] or ['gelo','desint','onda']: globals()[f]()
print('ok')
