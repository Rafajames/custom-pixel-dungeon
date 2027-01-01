#!/usr/bin/env python3
"""Põe as quatro vilas no jogo. Na raiz do repositório:  python3 -W ignore tools/vilas/jogo.py [PASTA DE PREVIA] [vila ...]
Para cada vila escreve em core/src/main/assets/dungeon/: <Vila>_tiles.png (chão), <Vila>_walls.png (o que passa por cima
do herói), <Vila>_telhados.png (casas por fora) e <Vila>_mapa.txt (letras das casas do mapa, casas, moradores e saídas; lido
por james/Vila.java). Também escreve sprites/chars/james_v_povoados.png (uma linha por morador de Towns.FOLK).
O desenho de fora vem de carn_dubh.py, caer_rhew.py, camulodun.py e emain_ard.py; os interiores, de interiores.py."""
import sys,os,importlib
sys.path.insert(0,os.path.dirname(os.path.abspath(__file__)))
import pecas; pecas.__all__=[n for n in dir(pecas) if not n.startswith('__')]
from pecas import *
from interiores import Casa
def H(x,base,w,h,door,rows,wall='madeira',fl='tabua',rugs=(),on=(),px=None,py=None):
    return dict(cx=x,base=base,w=w,h=h,door=door if isinstance(door,tuple) else (door,),rows=rows,kw=dict(wall=wall,fl=fl,rugs=rugs,on=on),px=px,py=py)
BLUE=((52,78,140),(206,176,96)); GREEN=((60,96,70),(196,170,96)); PUR=((84,54,120),(206,170,96)); DARK=((66,48,58),(140,110,90))
GOODS=('potion_crimson','potion_azure','scroll_kaunan','ring_diamond'); SHOP=['311204','......','TTTT..','......','X....X','......']
"""casas: onde a casa está no desenho, tamanho, porta e interior. gente: letra -> casa do mapa (1-7 moradores, M mercador,
P portal, A anciã e dono da prova, E escada de cima, X escada para a região). estrada: saídas que só dão o aviso.
solido/livre: retângulos (letra, x, y, w, h) por cima do que o programa descobriu pelo desenho. fogo: x, y, w, h em pixels"""
VILAS=dict(
carn_dubh=dict(tint=(.86,.9,1.0),boost=.9,forjas=[(5,29,7,7)],
  casas=[H(13.5,20,8,10,(3,4),['vv..vv','S....S','..AA..','......','NN..NN','......','NN..NN','V....V'],'pedra','laje',[(3,3,2,7)]),
    H(15.5,32,6,6,3,['0O.j','B..C','....','kTT.'],'escura','tabua',[(2,2,2,2)+DARK],['mug','pasty']),
    H(6.6,42.2,5,6,2,['c.c','...','JJ.','T..'],'pedra','laje',(),['mug']),
    H(21,42.6,8,6,4,['4.O042','TTT..C','......','kTk.kT'],'escura','tabua',[(4,2,2,2)],['mug','meat_pie','mug','mug','pasty']),
    H(42.5,34,6,6,3,['2O.j','kT.B','....','P...'],'escura','tabua',[(2,2,2,2)+PUR],['mug']),
    H(52,25.5,7,5,3,['0.O.j','q.q.B'],'pedra','laje'),
    H(52,37,7,5,3,['4.O.j','C.TTB','.k...'],'escura','tabua',(),['pumpkin_pie','mug']),
    H(37.5,43,8,7,4,SHOP,'escura','tabua',[(3,4,2,2)],GOODS)],
  troca=[('b','t',33,7,23,11)],
  gente={'1':(44,12),'2':(13,13),'3':(11,43),'4':(38,33),'5':(31,26),'6':(42,20),'7':(8,29),'M':(36,37),'P':(28,20),'E':(4,8),'X':(53,46)},
  estrada=[(27,48),(28,48),(29,48)],fogo=[(5*16-5,26*16+10,10,6)],
  solido=[('p',0,0,58,7),('p',0,7,1,43),('p',57,20,1,30),('p',1,46,26,4),('p',30,46,21,4),('p',51,47,7,3),('p',3,7,1,6),('p',6,7,1,6),('p',51,44,1,3),('p',55,44,1,3),('t',51,6,4,4),('n',22,12,7,3),('n',23,10,5,2),('k',27,26,3,2),('j',32,19,6,1),('j',42,19,16,1),('j',32,5,1,14),('j',56,5,2,14)],
  livre=[(4,7,2,7),(52,43,3,4),(27,43,3,6),(38,18,4,3)]),
caer_rhew=dict(tint=(.66,.78,.96),boost=.25,forjas=[(18.5,19.4,11,7)],
  casas=[H(11.5,29.3,12,7,6,['4.e.OO.e.4','..........','kTTTT.TTTT','..........','p..p...p..'],'madeira','tabua',[(5,1,2,1)],['mug','meat_pie','mug','meat','mug','meat','pasty','mug']),
    H(6.5,42.6,6,6,3,['1O11','F..B','....','P...'],'madeira','tabua',[(2,2,2,2)+GREEN]),
    H(20.6,40.2,7,6,3,['0.O.j','B.B.C','.....','kTT..'],'madeira','tabua',[(3,2,1,2)],['mug','pasty']),
    H(43,27.8,9,6,4,['e.O.e.0','B....W.','..p....','TT...C.'],'madeira','tabua',(),['meat','mug']),
    H(53,34.2,6,6,3,['0O.j','X..B','....','kT..'],'gelo','laje',(),['pickaxe']),
    H(39.5,39.6,8,7,4,['311204','......','TTTT..','......','Y....Y','......'],'escura','tabua',[(3,4,2,2)+PUR],GOODS),
    H(54,15.4,6,5,3,['0O.4','a..B','TT..'],'madeira','tabua',(),['james_food_steamed_fish','mug'])],
  gente={'1':(22,20),'2':(40,29),'3':(10,44),'4':(42,45),'5':(46,18),'6':(26,35),'7':(33,37),'M':(38,34),'P':(28,20),'E':(6,8),'X':(53,45)},
  estrada=[(27,48),(28,48),(29,48)],fogo=[(26*16+5,28*16-6,9,4),(18*16-34,17*16-3,8,5),(18*16+25,17*16-3,8,5)],
  solido=[('r',0,0,40,7),('r',0,0,5,13),('r',8,7,7,1),('r',0,13,3,7),('p',23,7,3,2),('p',47,0,11,8),('r',45,0,3,6),('r',38,0,3,4),('p',0,46,24,4),('p',33,46,7,4),('a',0,49,58,1),('a',57,0,1,50),('a',0,20,1,30),('f',25,27,3,1),('s',31,27,3,2),('h',10,39,5,4),('r',49,42,9,5),('m',46,43,3,3),('m',46,15,5,1),('g',47,18,2,1),('p',24,45,3,4),('p',30,45,3,4)],
  livre=[(5,8,3,6),(52,45,3,2),(27,43,3,6),(41,1,4,6)]),
camulodun=dict(tint=None,boost=.9,forjas=[],
  casas=[H(20,18,11,7,5,['e.e.b.e.e','B.B...B.B','.........','.........','D.TT....D'],'rosa','laje',[(5,1,1,5)],['mug','mug']),
    H(41,18,11,7,5,['223222322','.........','LL.LLL.LL','.........','.ZZ...ZZ.'],'clara','marmore',[(4,3,3,3)+GREEN]),
    H(6.9,30.6,5,6,2,['2Oj','B.T','...','P..'],'clara','tabua',(),['mug']),H(12.3,29.8,5,6,2,['4O0','T.B','...','..C'],'clara','tabua',(),['pasty']),
    H(48.2,29.8,5,6,2,['1Oj','B.P','...','T..'],'clara','tabua',(),['james_food_green_apple']),H(53.6,30.6,5,6,2,['0Oj','T.B','...','C..'],'clara','tabua',(),['james_food_berry_pie'],px=51),
    H(18.8+19/16,30,7,6,3,['4.O.0','.....','TTT.M','....C'],'madeira','areia',(),['pasty','ration','pumpkin_pie']),
    H(11,48.6,10,7,5,['v2.OO.2v','P......P','B..TT..h','........'],'clara','marmore',[(4,3,3,3)+((150,60,90),(230,196,110))],['james_food_berry_pie','mug']),
    H(40,49.2,10,7,5,['4.4OO404','........','TTTT...C','......CC','kTk..kTk'],'madeira','tabua',[(4,4,3,2)],['mug','meat_pie','mug','pasty','mug','meat']),
    H(51.5,48.6,8,6,6,['311241','......','TTTT..','......','Y.....'],'escura','tabua',[(5,3,2,2)+PUR],GOODS,px=48)],
  gente={'1':(22,19),'2':(40,15),'3':(13,50),'4':(37,43),'5':(26,22),'6':(25,31),'7':(34,26),'M':(50,44),'P':(29,18),'A':(10,17),'E':(30,2),'X':(52,12)},
  estrada=[(29,56),(30,56)],fogo=[(15*16+13,29*16-2,9,4)],
  solido=[('a',0,0,28,5),('a',32,0,28,5),('p',0,5,28,3),('p',32,5,28,3),('a',0,0,2,58),('a',58,0,2,58),('p',2,5,2,50),('p',56,5,2,50),('p',0,52,28,3),('p',32,52,28,3),('a',0,55,28,3),('a',32,55,28,3),('p',28,5,1,3),('p',31,5,1,3),('p',28,52,1,6),('p',31,52,1,6),('l',4,35,14,3),('l',22,35,16,3),('l',42,35,14,3),('k',28,25,5,3),('w',39,28,7,3),('p',50,10,5,4),('a',7,15,2,1),('p',15,16,11,2)],
  livre=[(29,1,2,12),(29,48,2,9),(52,12,2,4),(18,34,4,5),(38,34,4,5)]),
emain_ard=dict(tint=None,boost=.9,forjas=[],
  casas=[H(34,22.4,18,10,(8,9),['v.b.v.b..b.v.b.v','.......HH.......','.S............S.','................','...S........S...','................','.S............S.','P..............P'],'branca','marmore',[(8,2,2,8)+BLUE]),
    H(18.6,24,5,5,2,['2O2','B.h','..k'],'branca','tabua'),H(49.4,20.6,5,5,2,['222','Z.t'],'branca','tabua',[(2,2,1,2)+BLUE]),
    H(12.6,47.6,7,6,3,['0.O.j','B.B.P','.....','kTT..'],'clara','tabua',[(3,2,1,2)+BLUE],['mug','pasty']),
    H(21.4,46.6,9,6,4,['4.O.404','TTT...C','.......','kTk..kT'],'clara','tabua',[(4,2,2,3)+BLUE],['mug','meat_pie','mug','pasty','mug']),
    H(37.9,41.6,7,6,3,['2.O.1','ZZ..B','.....','P....'],'branca','tabua',[(2,2,2,2)+BLUE]),H(44.6,42,6,6,3,['4O.j','B..C','....','kT..'],'clara','tabua',(),['james_food_green_apple'],px=41),
    H(40,50.4,8,6,4,['311204','......','TTTT..','......','U....U'],'clara','marmore',[(3,3,2,3)+BLUE],GOODS)],
  gente={'1':(33,14),'2':(10,35),'3':(47,26),'4':(27,31),'5':(14,49),'6':(35,30),'M':(38,45),'P':(39,23),'E':(30,58),'X':(13,12)},
  estrada=[(56,32),(56,33)],fogo=[],
  solido=[('k',28,30,4,2),('p',4,22,1,16),('p',8,38,1,14),('p',6,15,1,7),('p',13,51,1,3),('p',44,51,1,3),('p',47,36,1,16),('p',52,13,1,18),('p',10,8,2,7),('p',15,8,2,7),('p',10,8,7,4),('p',26,54,1,7),('p',33,54,1,7),('a',9,26,4,2),('v',57,30,7,8),('p',53,31,4,1),('p',53,34,4,1)],
  livre=[(12,12,3,5),(27,52,6,8),(50,32,7,2)]))
NAMES=dict(carn_dubh='CarnDubh',caer_rhew='CaerRhew',camulodun='Camulodun',emain_ard='EmainArd')
#desenhos que mudam de letra pelo tipo; o resto é 'b' (coisas da vila)
PEOPLE=dict(carn_dubh='1234756',caer_rhew='12345670',camulodun='12345A67',emain_ard='123456')
OUT=os.path.join(A,'dungeon/')
def bands(im): b=im.getbbox(); return b
def blit(dst,im,x,y,y0=None,y1=None):
    """cola só a parte entre as linhas y0 e y1 do mapa"""
    a=max(0,(y0-y) if y0 is not None else 0,-y); b=min(im.height,(y1-y) if y1 is not None else im.height,dst.height-y); l=max(0,-x); r=min(im.width,dst.width-x)
    if b>a and r>l: dst.alpha_composite(im.crop((l,a,r,b)),(x+l,y+a))
def build(n,prev=None):
    cfg=VILAS[n]; V=importlib.import_module(n).V; W,HH=V.W,V.H; K=NAMES[n]; G=[['.']*W for _ in range(HH)]; objs=[[z,im,x,y,s,getattr(im,'etiqueta',None)] for z,im,x,y,s in V.obj]; people=list(GENTE)
    def rect(ch,x,y,w,h):
        for j in range(max(0,y),min(HH,y+h)):
            for i in range(max(0,x),min(W,x+w)): G[j][i]=ch
    # --- casas: acha o desenho, encosta na grade e leva junto o que está pregado na fachada
    def snap(cx,base,w,h,px,py):
        o=max((q for q in objs if abs(q[2]+q[1].width//2-cx*T)<30 and abs(q[3]+q[1].height-base*T)<3 and q[5] is None),key=lambda q:q[1].width*q[1].height); return o
    houses=[]
    for c in cfg['casas']:
        o=min((q for q in objs if q[5] is None and q[1].width>=c['w']*T and abs(q[3]+q[1].height-c['base']*T)<3),key=lambda q:abs(q[2]+q[1].width/2-c['cx']*T)+(0 if q[1].width<400 else 999)); im=o[1]
        x0=c['px'] if c['px'] is not None else round(c['cx']-c['w']/2+1e-6); y1=c['py'] or round(c['base']); ox={1:0}.get(0,(im.width-c['w']*T)//2)
        if n=='camulodun' and im.width==7*T+46: ox=42   # padaria: o forno fica para fora, à esquerda
        nx,ny=x0*T-ox,y1*T-im.height; dx,dy=nx-o[2],ny-o[3]; box=(o[2],o[3],o[2]+im.width,o[3]+im.height+4)
        for q in objs:
            if q is not o and q[1].width<im.width and q[0]>o[0] and (q[5]=='ar' or q[0]-(q[3]+q[1].height)>=12) and box[0]-8<=q[2]+q[1].width/2<=box[2]+8 and box[1]<=q[3] and q[3]+q[1].height<=box[3]: q[2]+=dx; q[3]+=dy; q[0]+=dy; q[5]='fachada'
        o[2],o[3],o[0],o[5]=nx,ny,y1*T,'casa'; houses.append(dict(c,x=x0,y=y1-c['h'],im=im,ox=nx,oy=ny,o=o))
    for cx,base,w,h in cfg['forjas']:
        o=min((q for q in objs if abs(q[3]+q[1].height-base*T)<3 and q[1].width==w*T+8),key=lambda q:abs(q[2]+q[1].width/2-cx*T)); x0,y1=round(cx-w/2+1e-6),round(base); o[2],o[3],o[0],o[5]=x0*T-4,y1*T-o[1].height,y1*T-20,'forja'; o.append((x0,y1,w,h))
    Q=next(q for q in objs if q[5]=='quadro'); qx,qb=round((Q[2]+Q[1].width/2)/T)-1,round((Q[3]+Q[1].height)/T); Q[2],Q[3],Q[0]=qx*T+16-Q[1].width//2,qb*T-Q[1].height,qb*T
    objs=[q for q in objs if q[5] not in('gente','fora')]; objs.sort(key=lambda q:q[0])
    # --- luz da vila
    Y,X=np.mgrid[0:HH*T,0:W*T]; L=np.zeros((HH*T,W*T,3))
    for x,y,r,c,k in V.glow: q=np.clip(1-np.hypot(X-x,(Y-y)*1.25)/r,0,1); q=np.ceil(q*5)/5*k; L=np.maximum(L,q[...,None]*np.array(c)/255)
    F=(np.minimum(1.0,np.array(cfg['tint'])+L*1.1) if cfg['tint'] else 1.0)*(1+L*cfg['boost'])
    def lit(im): a=np.array(im).astype(float); a[...,:3]=np.clip(a[...,:3]*F,0,255); return Image.fromarray(a.astype(np.uint8),'RGBA')
    # --- sombras e chão
    lo=V.g.copy(); sd=new(*lo.size); d=ImageDraw.Draw(sd)
    for q in objs:
        o,x,y=q[1:4]
        if not q[4] or q[5] in('ar','fachada'): continue
        b=o.getbbox(); f=o.crop((0,max(0,b[3]-6),o.width,b[3])).getbbox(); tree=f[2]-f[0]<(b[2]-b[0])*.5
        if tree or b[2]-b[0]<52: w=(b[2]-b[0])*(.36 if tree else .5); c=x+(f[0]+f[2])/2+1; d.ellipse([c-w,y+b[3]-max(4,min(20,w*.45)),c+w+2,y+b[3]+max(3,w*.12)],fill=(10,12,24,80))
        else: d.rectangle([x+b[0]+2,y+b[3]-6,x+b[2]+4,y+b[3]+3],fill=(10,12,24,80))
    lo.alpha_composite(sd); full=lo.copy(); hi=new(*lo.size)
    for q in objs:
        o,x,y,t=q[1],q[2],q[3],q[5]; blit(full,o,x,y); b=o.getbbox()
        if t=='fachada': continue
        if t=='casa':
            h=next(k for k in houses if k['o'] is q); l,r=h['x']*T-4,(h['x']+h['w'])*T+4; row=(h['y']+h['h']-1)*T
            for a,z in ((0,l-x),(r-x,o.width)):   # o que sobra para os lados da casa fica mesmo com o telhado aberto
                if z-a>7 and o.crop((a,0,z,o.height)).getbbox() and n!='emain_ard': p=o.crop((a,0,z,o.height)); blit(hi,p,x+a,y,None,row); blit(lo,p,x+a,y,row); h.setdefault('fixo',[]).append((a,z))
            continue
        if t=='forja':
            x0,y1,w,h=q[6]; row=(y1-2)*T; blit(hi,o,x,y,None,row); blit(lo,o,x,y,row); rect('w',x0,y1-h,w,h-2); [blit(hi,o.crop((a,0,a+6,o.height)),x+a,y,row) for a in (3,o.width-9)]; continue
        if t=='chao': # por cima do que já estava ali (a escada que atravessa a muralha)
            blit(lo,o,x,y); z=new(*hi.size); blit(z,o,x,y); a=np.array(hi); a[np.array(z)[...,3]>0]=0; hi=Image.fromarray(a,'RGBA').copy(); continue
        if t=='ar' or q[0]-(y+o.height)>100: blit(hi,o,x,y); continue
        base=y+b[3]; r=min(HH-1,max(0,round(base/T)-1)); tall=q[0]<base-100   # muralha em pé: só o topo, toda no chão
        if tall: blit(lo,o,x,y); continue
        if t=='solto' : blit(lo,o,x,y,r*T); blit(hi,o,x,y,None,r*T); continue
        blit(hi,o,x,y,None,r*T); blit(lo,o,x,y,r*T)
        f=np.array(o)[max(0,b[3]-9):b[3],:,3].max(0)>0; ch='b' if b[3]-b[1]<60 else 'a' if (f.sum()<(b[2]-b[0])*.6) else 'p'; i=int((x+np.nonzero(f)[0].mean())//T)
        if f.sum()<=15 and 0<=i<W: G[r][i]=ch; continue
        for i in range(max(0,x//T),min(W,(x+o.width)//T+1)):
            s=f[max(0,i*T-x):max(0,i*T+T-x)].sum()
            if s>=min(7,f.sum()*.5): G[r][i]=ch
    if n=='camulodun': pass
    # --- o que o chão não deixa pisar
    if n=='emain_ard':
        M=importlib.import_module(n).top
        for j in range(HH):
            for i in range(W):
                if M[j*T:j*T+T,i*T:i*T+T].mean()<.72: G[j][i]='v'
        rect('l',8,31,5,4)
    for r in cfg['solido']: rect(*r)
    for a,b,x,y,w,h in cfg.get('troca',()): [G[j].__setitem__(i,b) for j in range(y,y+h) for i in range(x,x+w) if G[j][i]==a]
    rect('q',qx,qb-2,2,2)
    lo,hi,full=lit(lo),lit(hi),lit(full); fora=lo.copy()
    # --- interiores e telhados
    roofs=[]; cover=np.array(hi)[...,3].astype(float)
    for k,h in enumerate(houses):
        x,y,w,hh=h['x'],h['y'],h['w'],h['h']; C=Casa(w,hh,h['rows'],h['door'],seed=k+3,neve=n=='caer_rhew',**h['kw']); rect('w',x,y,w,hh); rect('.',x+1,y+1,w-2,hh-2)
        for a,b in C.solid: G[y+b][x+a]='m'
        for a in h['door']: G[y+hh-1][x+a]='d'
        im=h['im']; al=np.array(im)[...,3]>0; inn=np.zeros(al.shape,bool); q=new(*im.size); q.paste(C.lo.getchannel('A').point(lambda v:255 if v else 0),(x*T-h['ox'],(y*T-8)-h['oy'])) if 0 else None
        ax,ay=x*T-h['ox'],y*T-8-h['oy']; inn[max(0,ay):ay+C.lo.height,max(0,ax):ax+C.lo.width]=True; m=al|inn
        for a,z in h.get('fixo',()): m[:,a:z]=False
        X0,Y0=max(0,h['ox']),max(0,h['oy']); c=np.array(full.crop((h['ox'],h['oy'],h['ox']+im.width,h['oy']+im.height))); c[~m]=0
        if h['oy']<0: c=c[-h['oy']:]
        r=Image.fromarray(c,'RGBA'); roofs.append((h,r,h['ox'],max(0,h['oy']))); t=np.zeros(cover.shape); t[max(0,h['oy']):max(0,h['oy'])+r.height,h['ox']:h['ox']+r.width]=c[...,3][:cover.shape[0],:cover.shape[1]-h['ox']]
        t[y*T:(y+hh)*T,x*T:(x+w)*T]=0; cover=np.maximum(cover,t)
        # o que passa por cima de quem anda na rua, mas cairia dentro da casa, sai
        p=new(w*T,hh*T-T); hi.paste(p,(x*T,y*T)); lo.alpha_composite(C.lo,(x*T,y*T-8)); hi.alpha_composite(C.hi,(x*T,y*T-8))
    # --- casa do mapa escondida atrás de algo alto não se pisa: o herói sumiria
    for j in range(HH):
        for i in range(W):
            if G[j][i]=='.' and not any(h['x']<=i<h['x']+h['w'] and h['y']<=j<h['y']+h['h'] for h in houses) and (cover[max(0,j*T-4):j*T+10,i*T+2:i*T+14]>120).mean()>.62: G[j][i]='o'
    for r in cfg['livre']:
        for j in range(r[1],r[1]+r[3]):
            for i in range(r[0],r[0]+r[2]):
                if 0<=j<HH and 0<=i<W: G[j][i]='.'
    for i in range(W): G[0][i]=G[0][i] if G[0][i]!='.' else 'a'; G[HH-1][i]=G[HH-1][i] if G[HH-1][i]!='.' else 'a'
    for j in range(HH): G[j][0]=G[j][0] if G[j][0]!='.' else 'a'; G[j][W-1]=G[j][W-1] if G[j][W-1]!='.' else 'a'
    for x,y in cfg['estrada']:
        if y==HH-2: G[y+1][x]='.'
    # --- todo mundo tem de ter caminho
    P=cfg['gente']; S=(P['P'][0],P['P'][1]+1); seen={S}; todo=[S]; bad=[]
    if G[S[1]][S[0]]!='.': bad.append('frente do portal')
    while todo:
        x,y=todo.pop()
        for i in (-1,0,1):
            for j in (-1,0,1):
                q=(x+i,y+j)
                if 0<q[0]<W-1 and 0<q[1]<HH-1 and q not in seen and G[q[1]][q[0]] in '.d' and q!=P['P']: seen.add(q); todo.append(q)
    for k,p in list(P.items())+[('estrada',p) for p in cfg['estrada']]+[('porta',(h['x']+h['door'][0],h['y']+h['h']-1)) for h in houses]:
        if p not in seen and k!='P': bad.append((k,p,G[p[1]][p[0]]))
    lost=0
    for j in range(HH-1):
        for i in range(W):
            if G[j][i]=='.' and (i,j) not in seen and (i,j)!=P['P']: G[j][i]='m' if any(h['x']<=i<h['x']+h['w'] and h['y']<=j<h['y']+h['h'] for h in houses) else 'o'; lost+=1
    print(n,(W,HH),'andável',len(seen),'fechado',lost,'PROBLEMAS',bad)
    # --- escreve
    sw=max(1024,max(r.width for _,r,_,_ in roofs)); X0=Y0=mh=0; pos=[]
    for h,r,x,y in sorted(roofs,key=lambda q:-q[1].height):
        if X0+r.width>sw: X0=0; Y0+=mh; mh=0
        pos.append((h,r,x,y,X0,Y0)); X0+=r.width; mh=max(mh,r.height)
    sheet=new(sw,Y0+mh); [sheet.paste(r,(a,b)) for h,r,x,y,a,b in pos]; sheet=sheet.crop((0,0,sheet.getbbox()[2],sheet.height))
    lo.convert('RGB').save(OUT+K+'_tiles.png',optimize=True); hi.save(OUT+K+'_walls.png',optimize=True); sheet.save(OUT+K+'_telhados.png',optimize=True)
    t=['%d %d'%(W,HH)]+[''.join(r) for r in G]+['casa '+' '.join(str(v) for v in (h['x'],h['y'],h['w'],h['h'],h['x']+h['door'][0],a,b,r.width,r.height,x,y)) for h,r,x,y,a,b in pos]
    t+=['lugar %s %d %d'%(k,*p) for k,p in P.items()]+['lugar Q %d %d'%(qx,qb-2)]+['estrada %d %d'%p for p in cfg['estrada']]+['fogo %d %d %d %d'%p for p in cfg['fogo']]
    open(OUT+K+'_mapa.txt','w').write('\n'.join(t)+'\n')
    if prev:
        a=lo.copy(); a.alpha_composite(hi); a.save('%s/%s_dentro.png'%(prev,K)); g=a.copy(); s=new(*a.size); d=ImageDraw.Draw(s); col=dict(w=(255,0,0),m=(255,0,255),o=(0,0,0),a=(0,120,0),l=(0,0,255),v=(0,0,120),d=(0,255,0))
        for j in range(HH):
            for i in range(W):
                if G[j][i]!='.': d.rectangle([i*T,j*T,i*T+15,j*T+15],fill=col.get(G[j][i],(255,90,0))+(95,))
        for k,p in P.items(): d.ellipse([p[0]*T+2,p[1]*T+2,p[0]*T+13,p[1]*T+13],fill=(0,160,255,255)); d.text((p[0]*T+5,p[1]*T+2),k,fill=(255,255,255))
        for p in cfg['estrada']: d.rectangle([p[0]*T+4,p[1]*T+4,p[0]*T+11,p[1]*T+11],fill=(255,255,0,255))
        g.alpha_composite(s); g.resize((g.width*3//2,g.height*3//2),0).save('%s/%s_solido.png'%(prev,K)); f=a.copy(); [f.alpha_composite(r,(x,y)) for h,r,x,y in roofs]; f.save('%s/%s_fora.png'%(prev,K))
    return people
if __name__=='__main__':
    a=sys.argv[1:]; prev=a.pop(0) if a and a[0] not in VILAS else None; rows=[]
    for n in VILAS:
        if a and n not in a: continue
        g=build(n,prev); rows+=sorted([(list(VILAS).index(n),c,p) for c,p in zip(PEOPLE[n],g) if c not in '0'],key=lambda q:(q[0],q[1]))
    if not a:
        s=new(26*8,25*len(rows))
        for j,(v,c,p) in enumerate(rows):
            for f in range(8): s.paste(person(*p,f=f if p[0]!='james_v_runist' else min(f,3)).crop((0,0,26,25)),(f*26,j*25))
        s.save(A+'sprites/chars/james_v_povoados.png',optimize=True); print('moradores',[(v,c) for v,c,p in rows])
        if prev: s.resize((s.width*3,s.height*3),0).save(prev+'/moradores.png')
