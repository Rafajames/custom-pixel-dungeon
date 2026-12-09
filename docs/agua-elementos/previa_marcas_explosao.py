# Prévia: marcas circulares da explosão do cajado de fogo (piso e paredes).
# Arte REAL: piso, parede (frente/topo), brasas (EMBERS) do esgoto e o Mago. Desenhado só para a prévia: explosão, fuligem.
import math, numpy as np
from PIL import Image, ImageDraw, ImageFont
from scipy.ndimage import gaussian_filter
import sys
A='/home/claude/custom-pixel-dungeon/core/src/main/assets/'
R=Image.open(A+'environment/REFERENCE_tiles_sewers.png').convert('RGBA')
L=lambda f:Image.open(A+'environment/sewers/'+f).convert('RGBA')
t=lambda i:R.crop(((i%16)*16,(i//16)*16,(i%16)*16+16,(i//16)*16+16))
FONT=ImageFont.truetype(A+'fonts/pixel_font.ttf',16)
MAGE=Image.open(A+'sprites/chars/mage.png').convert('RGBA')
def fr(i): c=MAGE.width//12; return MAGE.crop(((i%c)*12,(i//c)*15,(i%c)*12+12,(i//c)*15+15))
G=["##############",
   "#.......######",
   "#............#",
   "#............#",
   "#............#",
   "#....##......#",
   "##############"]
if 'grama' in sys.argv:
    G=["##############","#.......######","#..gg..gghhgg#","#..gg.hhhhhgg#","#....gghhhgg.#","#....##ggg...#","##############"]
H,W=len(G),len(G[0]); S=4
import sys
CX,CY=(10*16+8,2*16+8) if "parede" in sys.argv else (9*16+8,3*16+8); RAD=3.2*16
base=Image.new('RGBA',(W*16,H*16))
wall=np.zeros((H*16,W*16),bool)
for y in range(H):
    for x in range(W):
        base.alpha_composite(t(0),(x*16,y*16))
        if G[y][x] in 'gh': base.alpha_composite(L('grass.png' if G[y][x]=='g' else 'flat_high_grass.png'),(x*16,y*16))
        if G[y][x]=='#':
            below=G[y+1][x]=='#' if y+1<H else True
            if not below: base.alpha_composite(t(112),(x*16,y*16))
            else: base.paste((24,22,20,255),(x*16,y*16,x*16+16,y*16+16))
            wall[y*16:y*16+16,x*16:x*16+16]=True
# brasas reais nas casas de piso dentro do círculo (borda irregular)
rg=np.random.default_rng(4); scorched=base.copy()
for y in range(H):
    for x in range(W):
        d=math.hypot(x*16+8-CX,y*16+8-CY)/16
        if G[y][x] in '.gh' and d<=3.2+rg.uniform(-.6,.3): scorched.alpha_composite(t(3),(x*16,y*16))
# fuligem radial em piso e paredes, mais forte no centro, borda irregular
yy,xx=np.mgrid[0:H*16,0:W*16]; dist=np.hypot(xx-CX,yy-CY)
noise=gaussian_filter(rg.random((H*16,W*16)),2.5); noise=(noise-noise.mean())/noise.std()
soot=np.clip(1-(dist/(RAD*1.15))+noise*0.12,0,1)**0.8
# raias saindo do centro (marcas da explosão)
ang=np.arctan2(yy-CY,xx-CX); rays=(np.sin(ang*11+1.3)>0.55)&(dist<RAD*1.25)&(dist>8)
soot=np.maximum(soot,rays*0.45*np.clip(1-dist/(RAD*1.3),0,1))
sc=np.array(scorched).astype(float)
k=(soot*np.where(wall,0.95,0.85))[...,None]
sc[...,:3]=sc[...,:3]*(1-k)+np.array([14,10,8])*k
SC=Image.fromarray(sc.clip(0,255).astype('uint8'))
frames=[]
mx,my=3*16+2,3*16+1
for f in range(70):
    pr=0 if f<14 else min(1,(f-14)/10)
    if f<14: img=base.copy()
    else:
        a=min(1,(f-14)/12); img=Image.blend(base,SC,a)
    d=ImageDraw.Draw(img)
    if 6<=f<14:  # bola de fogo voando
        k=(f-6)/8; bx,by=mx+8+k*(CX-mx-8),my+7+k*(CY-my-7)
        d.ellipse([bx-3,by-3,bx+3,by+3],fill=(255,170,60,255))
    if 14<=f<28:  # explosão
        r=pr*RAD; al=int(255*(1-(f-14)/14))
        d.ellipse([CX-r,CY-r,CX+r,CY+r],outline=(255,190,80,al),width=3)
        rr=r*0.6; d.ellipse([CX-rr,CY-rr,CX+rr,CY+rr],fill=(255,120,40,al//2))
    if 14<=f<40:
        for i in range(10):
            a=rg.uniform(0,6.28); r=rg.uniform(0,RAD*0.9)
            px,py=CX+math.cos(a)*r,CY+math.sin(a)*r-(f-14)*0.4
            d.rectangle([px,py,px+1,py+1],fill=(255,int(rg.uniform(110,200)),40,200))
    if 'grama' in sys.argv and 20<=f<50:
        for y in range(H):
            for x in range(W):
                if G[y][x] in 'gh' and math.hypot(x*16+8-CX,y*16+8-CY)<=RAD and rg.random()<.25:
                    px,py=x*16+rg.uniform(2,14),y*16+rg.uniform(0,10)-(f-20)*0.3
                    d.rectangle([px,py,px+2,py+2],fill=(60,58,56,150))
    img.alpha_composite(fr(13 if 4<=f<8 else 14 if 8<=f<12 else 0),(mx,my))
    lbl='CAJADO DE FOGO: EXPLOSÃO' if f<28 else 'GRAMA QUEIMA (FUMAÇA) E VIRA CINZA' if 'grama' in sys.argv and f<46 else 'MARCAS EM CÍRCULO NO PISO E NAS PAREDES'
    pg=Image.new('RGB',(W*16*S,H*16*S+30),(18,18,18)); pg.paste(img.convert('RGB').resize((W*16*S,H*16*S),Image.NEAREST),(0,30))
    ImageDraw.Draw(pg).text((8,6),lbl,fill=(240,240,240),font=FONT)
    frames.append(pg.resize((pg.width//2,pg.height//2),Image.NEAREST))
frames[0].save('/tmp/art/previa-marcas-explosao'+('-parede' if 'parede' in sys.argv else '-grama' if 'grama' in sys.argv else '')+'.gif',save_all=True,append_images=frames[1:],duration=[80]*69+[1500],loop=0)
frames[-1].save('/tmp/art/previa-marcas-explosao'+('-parede' if 'parede' in sys.argv else '-grama' if 'grama' in sys.argv else '')+'_q.png')
