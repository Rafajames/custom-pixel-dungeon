# Prévia: gelo arredondado (estilo da água) e água que congela de verdade e derrete.
# Arte REAL: piso/parede/contorno da água do esgoto, água animada (water0), Mago, rato. Desenhado só para a prévia: textura do gelo.
import math, numpy as np
from PIL import Image, ImageDraw
from scipy.ndimage import gaussian_filter, binary_dilation
src=open(__file__.replace('previa_gelo_redondo.py','previa_cenas.py'),encoding='utf-8').read()
exec(src[:src.index('# ---------- GELO')])
ICEBIG=np.tile(ICE,(TH,TW,1))
def frame(g,ice,t,acts,title,rounded,alpha=1.0):
    s=Scene(title,g,1); s.g=[r[:] for r in g]
    # água congelada desenha como chão (o gelo cobre por cima)
    for (x,y) in ice:
        if s.g[y][x]=='water': s.g[y][x]='floor'
    base=np.array(s.render(t,[]).crop((0,30,W*S,H*S+30)).resize((W,H),Image.NEAREST)).astype(float)
    # água continua visível embaixo do gelo, mais clara
    m=np.zeros((H,W))
    for (x,y) in ice: m[y*16:y*16+16,x*16:x*16+16]=1
    if rounded:
        noise=gaussian_filter(np.random.default_rng(7).random((H,W)),2.2)
        noise=(noise-noise.mean())/noise.std()
        m=np.maximum(m,(gaussian_filter(m,2.6)+noise*0.16>0.5).astype(float))
        m=np.maximum(m,binary_dilation(m>0,iterations=1)*(gaussian_filter(np.random.default_rng(9).random((H,W)),1.5)>0.5))
    edge=m.astype(bool)&~binary_dilation(~m.astype(bool)|False, iterations=0) if False else None
    inner=m.astype(bool); rim=inner&~np.pad(binary_erosion(inner),0)
    out=base.copy()
    if rounded:
        dist=distance_transform_edt(inner)
        yy,xx=np.mgrid[0:H,0:W]
        tex=np.zeros((H,W,3)); tex[:]=[150,205,238]
        # degradê: mais claro em cima, azul mais fundo no meio (translúcido, a água/piso aparece de leve)
        depth=np.clip(dist/10,0,1)[...,None]
        tex=tex*(1-depth)+np.array([118,178,226])*depth
        tex+= ((np.sin((xx+yy*0.6)/9.0)+1)*6)[...,None]
        # faixas de brilho diagonais
        band=((xx-yy*0.8)%46<3)|((xx-yy*0.8+20)%46<1.5)
        tex[band]=tex[band]*0.4+np.array([235,248,255])*0.6
        # rachaduras finas
        rg=np.random.default_rng(5); cr=np.zeros((H,W),bool)
        for _ in range(7):
            x,y=rg.integers(60,150),rg.integers(30,90); a=rg.uniform(0,6.28)
            for k in range(rg.integers(8,18)):
                a+=rg.uniform(-.5,.5); x+=math.cos(a); y+=math.sin(a)
                if 0<=int(y)<H and 0<=int(x)<W: cr[int(y),int(x)]=True
        tex[cr]=tex[cr]*0.5+np.array([235,248,255])*0.5
        # brilhos pontuais que piscam
        sp=rg.random((H,W))>0.9965; tw=(np.sin(t*0.5+xx*0.3)>0.6); tex[sp&tw]=[255,255,255]
        mix=0.78*alpha
        out[inner]=out[inner]*(1-mix)+tex[inner]*mix
        # sombra por dentro da borda e contorno claro em cima / escuro embaixo
        sh=inner&(dist<=2.5)&~rim
        out[sh]=out[sh]*(1-.35*alpha)+np.array([90,150,205])*.35*alpha
        up=rim&~np.roll(inner,1,axis=0); lo=rim&~up
        out[up]=out[up]*(1-alpha)+np.array([248,253,255])*alpha
        out[lo]=out[lo]*(1-alpha)+np.array([120,180,230])*alpha
    else:
        out[inner]=out[inner]*(1-.85*alpha)+ICEBIG[inner]*.85*alpha
        out[rim]=out[rim]*(1-alpha)+np.array([240,250,255])*alpha
    im=Image.fromarray(np.clip(out,0,255).astype('uint8')).convert('RGBA')
    if rounded and alpha>0 and ice:
        grow=min(1,len(ice)/12)
        fa=alpha*max(0,1-max(0,t-FULL)/6)
        if fa<=0: grow=-1
        for (fx,fy,kind,delay) in FLAKES:
            if grow<0 or grow*12<delay: continue
            fl=FLAKE[kind]; h,w=len(fl),len(fl[0])
            for j in range(h):
                for i in range(w):
                    c=fl[j][i]
                    if c=='.': continue
                    X,Y=fx-w//2+i,fy-h//2+j
                    if not(0<=X<W and 0<=Y<H) or not inner[Y,X]: continue
                    col={'D':(200,225,245),'M':(235,245,255),'L':(250,253,255),'W':(255,255,255)}[c]
                    o=im.getpixel((X,Y)); im.putpixel((X,Y),tuple(int(o[k]*(1-fa)+col[k]*fa) for k in range(3))+(255,))
    for a in acts: im.alpha_composite(a[0],(int(a[1]),int(a[2])))
    page=Image.new('RGB',(W*S,H*S+30),(18,18,18)); page.paste(im.convert('RGB').resize((W*S,H*S),Image.NEAREST),(0,30))
    ImageDraw.Draw(page).text((8,6),title,fill=(240,240,240),font=FONT); return page
from scipy.ndimage import binary_erosion, distance_transform_edt
FULL=26
# flocos desenhados para esta prévia (D escuro, M médio, L claro, W brilho)
FLAKE={
'big':[".....D.....","....DMD....","D...MLM...D",".DM.MLM.MD.","..MMLWLMM..","DMLLWWWLLMD","..MMLWLMM..",".DM.MLM.MD.","D...MLM...D","....DMD....",".....D....."],
'mid':[
"...D...",
".D.M.D.",
"..MLM..",
"DMLWLMD",
"..MLM..",
".D.M.D.",
"...D..."],
'star':[
"..D..",
"..M..",
"DMWMD",
"..M..",
"..D.."],
'dot':[
".M.",
"MWM",
".M."]}
FLAKES=[(6*16+8,3*16+8,'big',0)]
_OLD=[(5*16+4,2*16+6,'mid',3),(8*16+6,4*16+4,'mid',4),(7*16+10,2*16+2,'star',3),
        (4*16+8,4*16+6,'star',5),(6*16+12,5*16+8,'mid',6),(3*16+12,3*16+2,'dot',6),(8*16+12,2*16+12,'dot',5),
        (5*16+2,5*16+4,'dot',7),(7*16+4,5*16+12,'star',7),(9*16+2,3*16+10,'dot',6)]
g=base_grid(); water={(x,y) for y in range(TH) for x in range(TW) if g[y][x]=='water'}
area=sorted([(x,y) for y in range(TH) for x in range(TW) if g[y][x]!='wall' and (x-6)**2+(y-3)**2<=6],key=lambda c:(c[0]-6)**2+(c[1]-3)**2)
frames=[]
for t in range(110):
    k=max(0,t-8); ice=[c for c in area if k>=math.sqrt((c[0]-6)**2+(c[1]-3)**2)*3] if t>=8 else []
    # derrete: chão some antes (turnos), a água congelada depois, voltando a ser água
    if t>=44: ice=[c for c in ice if c in water]
    alpha=1.0 if t<88 else max(0,1-(t-88)/14)
    # rato atravessa a poça congelada
    rx=3+min(6,max(0,(t-46)/6)) if t<88 else 9
    acts=[(mage_frame(t,4),1*16+2,3*16+1),(fr(RAT,(t//4)%2,16,15),rx*16,3*16+1)]
    lbl='GELO NO PISO E NA ÁGUA' if 26<=t<44 else 'PISO DERRETE RÁPIDO; ÁGUA CONTINUA CONGELADA' if 44<=t<88 else 'DERRETE: VOLTA A SER ÁGUA' if t>=88 else 'GELO NOVO: CONTORNO REDONDO COMO A ÁGUA'
    top=frame(g,ice,t,[(mage_frame(t,4),1*16+2,3*16+1)],'HOJE: QUADRADO',False,1.0 if t<44 else 0)
    bot=frame(g,ice,t,acts,lbl,True,alpha)
    p=Image.new('RGB',(top.width,top.height*2),(0,0,0)); p.paste(top,(0,0)); p.paste(bot,(0,top.height)); frames.append(p.resize((p.width//2,p.height//2),Image.NEAREST))
frames[0].save('/tmp/art/previa-gelo-redondo.gif',save_all=True,append_images=frames[1:],duration=90,loop=0)
frames[18].save('/tmp/art/previa-gelo-ataque_q.png'); frames[60].save('/tmp/art/previa-gelo-redondo_q.png')
