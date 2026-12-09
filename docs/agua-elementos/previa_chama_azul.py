import random, numpy as np
from PIL import Image, ImageDraw, ImageFont
A='/home/claude/custom-pixel-dungeon/core/src/main/assets/'
S=5; TW,TH=9,5; W,H=TW*16,TH*16
floor=Image.open(A+'environment/REFERENCE_tiles_caves.png').convert('RGBA')
tiles=[floor.crop((x*16,0,x*16+16,16)) for x in range(3)]
wall=floor.crop((0,16*7,16,16*8))
mage=Image.open(A+'sprites/chars/mage.png').convert('RGBA')
gn=Image.open(A+'sprites/chars/gnoll.png').convert('RGBA')
def fr(sh,i,row=0,w=12,h=15):
    cols=sh.width//w; return sh.crop(((i%cols)*w,(row+i//cols)*h,(i%cols)*w+w,(row+i//cols)*h+h))
def flipx(im): return im.transpose(Image.FLIP_LEFT_RIGHT)
FONT=ImageFont.truetype(A+'fonts/pixel_font.ttf',7*S//2*2) if True else None
rng=random.Random(5)
bg=Image.new('RGBA',(W,H))
for ty in range(TH):
    for tx in range(TW):
        t=wall if ty==0 else tiles[(tx*7+ty*3)%3] if ty<TH-1 else wall
        bg.paste(t,(tx*16,ty*16))
MAGE=(1,3); GNO=(6,3)      # tiles (x,y)
CONE=[(5,3),(6,3),(7,3),(6,2),(7,2),(7,4)[:2]]
CONE=[(5,3),(6,3),(7,3),(6,2),(7,2),(8,2),(8,3),(5,2)]
FIRE={'laranja':dict(col=(238,119,34),core=(255,210,90),size=4,life=.6,rate=.03,glow=(120,50,10)),
      'azul':dict(col=(40,110,255),core=(210,235,255),size=5,life=.75,rate=.022,glow=(20,50,140))}
class P:
    def __init__(s,x,y,cfg,core=False):
        s.x,s.y=x,y; s.l=s.life=cfg['life']*(rng.uniform(.8,1.1)); s.size=cfg['size']*(0.55 if core else 1)
        s.col=cfg['core'] if core else cfg['col']; s.vx=rng.uniform(-6,6)
def render(kind,t,parts,state):
    cfg=FIRE[kind]; dt=.05
    im=bg.copy()
    # herói
    ta=t
    mi=0 if ta<6 else 13 if ta<9 else 14 if ta<12 else 15 if ta<14 else 0
    idle=(t//4)%2 if mi==0 else mi
    mh=fr(mage,idle if mi==0 else mi)
    im.alpha_composite(mh,(MAGE[0]*16+2,MAGE[1]*16+1))
    # gnoll
    burning=16<=t<56
    gi=(t//4)%2
    g=flipx(fr(gn,gi)); 
    if burning and (t//2)%2==0:
        g=Image.blend(g,Image.new('RGBA',g.size,(255,70,30,255)),.0)
        px=np.array(g).astype(int); m=px[...,3]>0; ch=0 if kind=='laranja' else 2; px[...,ch]=np.minimum(255,px[...,ch]+60)*m+px[...,ch]*(~m); g=Image.fromarray(px.astype('uint8'))
    gx=GNO[0]*16+2+(2 if t==16 else 0); im.alpha_composite(g,(gx,GNO[1]*16+1))
    arr=np.array(im.convert('RGB')).astype(float)
    # luz de chão (brilho aditivo)
    if state['fire']>0:
        for (cx,cy) in CONE:
            if rng.random()<.0: pass
            pass
        yy,xx=np.mgrid[0:H,0:W]
        for (cx,cy) in CONE:
            d=np.hypot(xx-(cx*16+8),yy-(cy*16+8))
            arr+= (np.array(cfg['glow'])[None,None,:]*np.clip(1-d/26,0,1)[...,None]**2*state['fire']*.5)
    # raio da varinha
    if 9<=t<=15:
        k=(t-9)/6; bx=MAGE[0]*16+12+k*(GNO[0]-MAGE[0]-.4)*16; by=MAGE[1]*16+7
        for j in range(5):
            parts.append(P(bx-j*3+rng.uniform(-1,1),by+rng.uniform(-2,2),cfg,core=j<2))
    # emissão
    if state['fire']>0:
        n=int(dt/cfg['rate']*.5*state['fire']+rng.random())
        for (cx,cy) in CONE:
            for _ in range(n):
                parts.append(P(cx*16+rng.uniform(1,13),cy*16+rng.uniform(4,14),cfg))
                if rng.random()<.25: parts.append(P(cx*16+rng.uniform(4,10),cy*16+rng.uniform(7,14),cfg,core=True))
    # chamas no corpo do gnoll
    if burning:
        for _ in range(2):
            parts.append(P(gx+rng.uniform(2,9),GNO[1]*16+rng.uniform(5,14),cfg))
    # partículas (aditivas, encolhem, sobem)
    keep=[]
    for p in parts:
        f=p.l/p.life; sz=max(0,p.size*f)
        am=(1-f)*5 if f>.8 else 1
        if sz>=.5:
            x0,y0=int(p.x-sz/2),int(p.y-sz/2); n=max(1,round(sz))
            for yy in range(y0,y0+n):
                for xx in range(x0,x0+n):
                    if 0<=xx<W and 0<=yy<H: arr[yy,xx]+=np.array(p.col)*min(1,am)*.6
        p.l-=dt; p.y-=(30*(1-f)+10)*dt*1.0; p.x+=p.vx*dt
        if p.l>0: keep.append(p)
    parts[:]=keep
    out=Image.fromarray(np.clip(arr,0,255).astype('uint8'))
    return out
N=64; frames={'laranja':[],'azul':[]}
for kind in FIRE:
    rng.seed(7); parts=[]
    for t in range(N):
        fire=0
        if 15<=t<50: fire=1
        elif 50<=t<58: fire=(58-t)/8
        frames[kind].append(render(kind,t,parts,{'fire':fire}))
lab=['VARINHA DE FOGO ATÉ +10','VARINHA DE FOGO +11 OU MAIS']
out=[]
for t in range(N):
    page=Image.new('RGB',(W*S*2+6,H*S+30),(18,18,18)); d=ImageDraw.Draw(page)
    for i,kind in enumerate(('laranja','azul')):
        page.paste(frames[kind][t].resize((W*S,H*S),Image.NEAREST),(i*(W*S+6),30))
        d.text((i*(W*S+6)+8,6),lab[i],fill=(240,240,240),font=ImageFont.truetype(A+'fonts/pixel_font.ttf',16))
    out.append(page)
out[0].save('/tmp/art/previa-chama-azul.gif',save_all=True,append_images=out[1:],duration=[60]*(N-1)+[900],loop=0)
s=Image.new('RGB',(out[0].width,out[0].height*2))
for n,i in enumerate((20,34)): s.paste(out[i],(0,n*out[0].height))
s.save('/tmp/art/previa-chama-azul-quadros.png'); print('ok',out[0].size)
