import random, numpy as np, math
from PIL import Image, ImageDraw, ImageFont
A='/home/claude/custom-pixel-dungeon/core/src/main/assets/'
E=A+'environment/'
R=Image.open(E+'REFERENCE_tiles_sewers.png').convert('RGBA')
t=lambda i: R.crop(((i%16)*16,(i//16)*16,(i%16)*16+16,(i//16)*16+16))
L=lambda f: Image.open(E+'sewers/'+f).convert('RGBA')
FLOOR=L('floor.png'); WALL=t(7*16)
def mid(img):
    a=np.array(img).astype(float); f=np.array(FLOOR).astype(float)
    diff=np.abs(a[...,:3]-f[...,:3]).sum(-1)>30
    a[...,:3]=np.where(diff[...,None],a[...,:3]*[.72,.78,.62],a[...,:3]); return Image.fromarray(a.clip(0,255).astype('uint8'))
T=dict(grass=t(2),high=mid(L('flat_high_grass.png')),furrow=t(6*16+6))   # variação 5
F=ImageFont.truetype(A+'fonts/pixel_font.ttf',16)
def fr(path,i,w=12,h=15):
    sh=Image.open(A+'sprites/chars/'+path).convert('RGBA'); c=sh.width//w; return sh.crop(((i%c)*w,(i//c)*h,(i%c)*w+w,(i//c)*h+h))
SEED=Image.open(A+'sprites/items/'+'seed_sungrass.png').convert('RGBA') if __import__('os').path.exists(A+'sprites/items/seed_sungrass.png') else None
TW,TH=11,6; S=4; N=96
def scene(cls,title,huntress):
    g={}
    for x in range(3,9):
        for y in (2,3): g[(x,y)]='high'
    rng=random.Random(4); parts=[]; seed=None
    path=[(x,3) for x in range(1,10)]
    out=[]; hx,hy=1.0,3.0
    rat=(9,2)
    for t in range(N):
        step=min(len(path)-1,max(0,(t-6)//9))
        frac=0 if t<6 else min(1,((t-6)%9)/6)
        cur=path[step]; nxt=path[min(step+1,len(path)-1)]
        hx=cur[0]+(nxt[0]-cur[0])*frac
        cell=(round(hx),3)
        if g.get(cell)=='high':
            g[cell]='furrow' if huntress else 'grass'
            for _ in range(5): parts.append([cell[0]*16+8+rng.uniform(-4,4),cell[1]*16+8,rng.uniform(-8,8),-20,1.2,1.2,rng.choice([(0x48,0x76,0x3c),(0x59,0x99,0x4a)]),rng.uniform(2,3)])
            if cell==(6,3): seed=cell
        im=Image.new('RGBA',(TW*16,TH*16))
        for y in range(TH):
            for x in range(TW):
                if y in(0,TH-1) or x in(0,TW-1): im.paste(WALL,(x*16,y*16)); continue
                im.paste(FLOOR,(x*16,y*16))
                k=g.get((x,y))
                if k: im.alpha_composite(T[k],(x*16,y*16))
        if seed: 
            d=ImageDraw.Draw(im); X,Y=seed[0]*16+5,seed[1]*16+9; d.ellipse([X,Y,X+5,Y+4],fill=(120,200,60),outline=(30,60,20))
        # rato atrás da grama alta: só aparece quando o caminho entre eles está aberto
        blocked=any(g.get((x,3))=='high' for x in range(cell[0]+1,9)) or g.get((8,2))=='high'
        moving=t>=6 and frac>0 and frac<1
        hero=fr(cls,(2+ (t//2)%4) if moving else 0)
        im.alpha_composite(hero,(int(hx*16)+2,3*16+1))
        if not blocked: im.alpha_composite(fr('rat.png',(t//6)%2,16,15).transpose(Image.FLIP_LEFT_RIGHT),(rat[0]*16,rat[1]*16+1))
        arr=np.array(im).astype(float); keep=[]
        for p in parts:
            x,y,vx,vy,life,left,col,sz=p; f=left/life; am=(f<.5 and f or 1-f)*2
            n=max(1,round(sz)); 
            for yy in range(int(y),int(y)+n):
                for xx in range(int(x),int(x)+n):
                    if 0<=xx<TW*16 and 0<=yy<TH*16: arr[yy,xx,:3]=arr[yy,xx,:3]*(1-am)+np.array(col)*am
            p[0]+=vx*.06; p[1]+=vy*.06; p[3]+=25*.06; p[5]-=.06
            if p[5]>0: keep.append(p)
        parts[:]=keep
        big=Image.fromarray(arr.clip(0,255).astype('uint8')).convert('RGB').resize((TW*16*S,TH*16*S),Image.NEAREST)
        page=Image.new('RGB',(big.width,big.height+30),(18,18,18)); page.paste(big,(0,30)); d=ImageDraw.Draw(page); d.text((8,6),title,fill=(240,240,240),font=F)
        out.append(page)
    return out
a=scene('mage.png','OUTRAS CLASSES: A GRAMA ALTA VIRA GRAMA BAIXA',False)
b=scene('huntress.png','CAÇADORA: VIRA GRAMA PISADA',True)
pages=[]
for i in range(N):
    P=Image.new('RGB',(a[0].width*2+8,a[0].height),(22,22,22)); P.paste(a[i],(0,0)); P.paste(b[i],(a[0].width+8,0)); pages.append(P)
pages[0].save('/tmp/art/previa-grama-pisar.gif',save_all=True,append_images=pages[1:],duration=[70]*(N-1)+[1300],loop=0)
pages[50].save('/tmp/p/gp.png'); print('ok')
