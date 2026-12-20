#!/usr/bin/env python3
"""Besteiro (classe ARCHER): repintura do Ladino de couro do Shattered, com o sombreamento dele.
Cabelo preto (tons do Duelista) com franja, calca verde, bota marrom. Linhas 0-2 = roupa de besteiro;
3+ = armaduras do Shattered; 6 = placas em bronze. Rodar na raiz do repositorio; previas vao para /tmp."""
from PIL import Image, ImageDraw
h=lambda s:tuple(int(s[i:i+2],16) for i in (0,2,4))
C='core/src/main/assets/sprites/chars/'
rogue=Image.open(C+'rogue.png').convert('RGBA')
HAIR={'623709':'0f070b','85490c':'190e14','ab5e10':'1f131a','b88837':'1f131a','d19b3f':'271a23'}
LEATHER_PANTS={'a67c52':'598b61','8c6845':'598b61','735538':'33563e','6c3c1a':'33563e','4d2a13':'2e411e','341c0c':'2e411e'}
BOOT='6c3c1a'; BOOT_D='4d2a13'
def eyes(f):
    for y in range(2,13):
        for x in range(0,9):
            if f.getpixel((x,y))[:3]==(0,0,0) and f.getpixel((x,y))[3] and f.getpixel((x+3,y))[:3]==(0,0,0) and f.getpixel((x+3,y))[3]:
                return x,y
def repaint(f, besteiro):
    g=f.copy(); px=g.load(); e=eyes(f)
    ey=e[1] if e else 4
    for y in range(15):
        for x in range(12):
            r,gg,b,a=px[x,y]
            if not a: continue
            k='%02x%02x%02x'%(r,gg,b)
            if k in HAIR: k=HAIR[k]
            elif besteiro and y>=ey+8 and k in LEATHER_PANTS:
                below=[yy for yy in range(y+1,15) if px[x,yy][3]]
                k = (BOOT_D if k in ('341c0c','4d2a13') else BOOT) if not below else LEATHER_PANTS[k]
            px[x,y]=h(k)+(a,)
    if e:   # franja sobre a testa, sem cobrir os olhos
        ex,ey=e
        for dx,c in ((0,'1f131a'),(1,'190e14'),(3,'1f131a')):
            if px[ex+dx,ey-1][3]: px[ex+dx,ey-1]=h(c)+(255,)
    return g
row0={p[:3] for p in rogue.crop((0,0,252,15)).getdata() if p[3]}
row5={p[:3] for p in rogue.crop((0,75,252,90)).getdata() if p[3]}
ARMOR=sorted(row5-row0,key=lambda c:.3*c[0]+.59*c[1]+.11*c[2])
RAMP=[h('3c2410'),h('7a5020'),h('c08a3c')]
def bronze(g):
    px=g.load()
    for y in range(15):
        for x in range(12):
            p=px[x,y]
            if p[3] and p[:3] in ARMOR:
                px[x,y]=RAMP[min(2,ARMOR.index(p[:3])*3//len(ARMOR))]+(p[3],)
    return g
sheet=Image.new('RGBA',(512,128),(0,0,0,0))
for tier in range(8):
    src_row = 2 if tier<=2 else (5 if tier==6 else tier)   # 0-2 roupa de besteiro; 6 = placas repintadas de bronze (armadura de classe propria)
    for i in range(21):
        f=rogue.crop((i*12,src_row*15,i*12+12,src_row*15+15))
        if 8<=i<=12: g=f                  # morte: a mesma caveira
        else:
            g=repaint(f, tier<=2)
            if tier==6: g=bronze(g)
        sheet.alpha_composite(g,(i*16+2,tier*15))
sheet.save(C+'james_archer.png')
# previa: parado, andando e atacando, no fundo branco e escuro
def fr(i,t=1): return sheet.crop((i*16,t*15,i*16+16,t*15+15))
S=10
frames=[]
seq=[0,0,1,0]+[2,3,4,5,6,7]*2+[13,14,15,0]
ref_seq=seq
for i in seq:
    im=Image.new('RGBA',(2*16*S+60,15*S+40),(255,255,255,255))
    r=rogue.crop((i*12,30,i*12+12,45)); rr=Image.new('RGBA',(16,15)); rr.alpha_composite(r,(2,0))
    for j,(x,src) in enumerate(((10,rr),(16*S+50,fr(i)))):
        b=src.resize((16*S,15*S),Image.NEAREST); im.alpha_composite(b,(x,30))
    ImageDraw.Draw(im).text((10,8),'Ladino de couro (referencia)',fill=(0,0,0,255))
    ImageDraw.Draw(im).text((16*S+50,8),'Besteiro',fill=(0,0,0,255))
    frames.append(im.convert('RGB'))
dur=[400,400,400,400]+[60]*12+[80,80,80,300]
frames[0].save('/tmp/besteiro_andando.gif',save_all=True,append_images=frames[1:],duration=dur,loop=0)
# todas as armaduras, quadro parado
S=8
arm=Image.new('RGBA',(8*18*S,17*S+30),(255,255,255,255)); d=ImageDraw.Draw(arm)
names=['sem armadura','pano','couro','malha','escamas','placas','de classe','ancestral']
for t in range(8):
    b=fr(0,t).resize((16*S,15*S),Image.NEAREST); arm.alpha_composite(b,(t*18*S+S,26)); d.text((t*18*S+S,6),names[t],fill=(0,0,0,255))
arm.save('/tmp/besteiro_armaduras.png')
print('ok')
