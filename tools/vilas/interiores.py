"""Interior das casas das quatro vilas: paredes e móveis da vila inicial (dungeon/Town_*.png), mais as peças de pecas.py.
Cada casa é um desenho de letras: a 1ª linha é a parede do fundo e as outras são o chão (sem as paredes dos lados e a da frente).
Parede: 0-4 estantes, O forno, j janela, b bandeira, v vitral, c correntes, e armas.
Chão: T mesa  B cama (ocupa a de baixo)  k banquinho  C barril  X caixa  U baú  L estante alta  N banco comprido  S estátua
      A altar  J grade  W lenha  Y cristal  H trono  M saco  P planta  D boneco de treino  V velas  F caldeirão  i candeeiro
      Z mesa com livros  t telescópio  h harpa  G bigorna  q caixão  p pelego  a aquário de gelo"""
from pecas import *
tiles=load('dungeon/Town_tiles.png'); comp=tiles.copy(); comp.alpha_composite(load('dungeon/Town_walls.png'))
def cut(x,y,w=1,h=1): return comp.crop((int(x*T),int(y*T),int((x+w)*T),int((y+h)*T)))
shop=cut(18,17.5,7,7.5); WALL=cut(5,21); W2=WALL.copy(); W2.paste(W2.crop((0,0,4,16)).resize((16,16),0),(0,0))
def nogray(im):
    a=np.array(im.convert('RGBA')); c=a[...,:3].astype(int); a[(c.max(2)<112)&(c.max(2)-c.min(2)<9)]=0; return Image.fromarray(a,'RGBA').copy()
bed,tab=nogray(tiles.crop((160,112,176,137))),nogray(tiles.crop((129,177,159,190))); oven=tiles.crop((208,102,227,125))
p_=tab.load()
for x in range(30):
    for y in range(5): p_[x,y]=(60,34,22,255) if y==0 or x in(0,29) else ((112,68,42,255) if (x+y*2)%7 else (96,56,34,255))
def shelfk(k): return tiles.crop((304+16*k,288,320+16*k,304))
def tint(im,ramp):
    """troca as cores pelas de `ramp` (escuro ao claro), guardando o claro e escuro do desenho"""
    a=np.array(im).astype(float); L=a[...,:3].mean(2); k=np.clip(L/130,0,1)*(len(ramp)-1); i=np.minimum(k.astype(int),len(ramp)-2); R=np.array([c[:3] for c in ramp],float); t=(k-i)[...,None]
    a[...,:3]=R[i]*(1-t)+R[i+1]*t; return Image.fromarray(a.astype(np.uint8),'RGBA')
STYLE=dict(madeira=None,escura=[(14,10,12),(46,34,32),(84,62,52),(126,98,78)],pedra=[(18,18,24),(54,56,64),(92,94,102),(138,140,148)],gelo=[(20,26,38),(58,70,90),(104,118,138),(160,176,196)],
    rosa=[(44,24,28),(112,72,74),(166,116,114),(214,164,156)],clara=[(56,46,40),(134,116,96),(190,172,144),(232,218,192)],branca=[(56,52,72),(140,136,156),(196,192,206),(238,236,242)])
def floor(kind,w,h,seed):
    if kind=='tabua': b=cut(20,20)
    elif kind=='pedra': b=cut(9,9)
    elif kind=='lajota': b=cut(4,23)
    if kind in('tabua','pedra','lajota'):
        o=new(w*T,h*T)
        for y in range(h):
            for x in range(w): o.paste(b,(x*T,y*T))
        return o
    pal,j=dict(laje=([(70,72,80),(78,80,88),(64,66,74)],(44,45,53)),areia=([(176,156,126),(188,168,138),(166,146,116)],(132,112,86)),marmore=([(206,204,212),(218,216,222),(196,194,204)],(160,158,172)))[kind]
    return cobble(w*T,h*T,pal,j,12,seed)
def rugd(im,x,y,w,h,c,e): d=ImageDraw.Draw(im); d.rectangle([x,y,x+w,y+h],fill=c,outline=e); d.rectangle([x+3,y+3,x+w-3,y+h-3],outline=e)
def item(n): i=load('sprites/items/%s.png'%n); return i.crop(i.getbbox())
WD,WL=(112,74,40),(50,32,18)
def pew(w): return cutout(w,12,lambda d:(d.rectangle([0,0,w-1,4],fill=(126,84,46),outline=WL),d.line([1,1,w-2,1],fill=(164,116,66)),d.rectangle([0,5,w-1,8],fill=(146,100,56),outline=WL),d.rectangle([1,9,3,11],fill=WL),d.rectangle([w-4,9,w-2,11],fill=WL)))
def altar(w=30): return cutout(w,20,lambda d:(d.rectangle([1,7,w-2,19],fill=(150,148,160),outline=INK),d.rectangle([0,4,w-1,8],fill=(206,204,214),outline=INK),d.rectangle([w//2-5,5,w//2+4,17],fill=(150,40,50)),d.line([w//2,0,w//2,5],fill=(226,182,80),width=2),d.line([w//2-3,2,w//2+3,2],fill=(226,182,80)),[(d.rectangle([x,1,x+1,4],fill=(240,228,200)),d.point((x,0),fill=(255,190,80))) for x in (3,w-5)]))
def bars(): return cutout(16,26,lambda d:([d.line([x,2,x,25],fill=(104,106,120),width=2) for x in (1,5,9,13)],d.rectangle([0,0,15,2],fill=(78,80,92)),d.line([0,14,15,14],fill=(60,62,74),width=2)))
def throne(): return cutout(24,40,lambda d:(d.polygon([(3,39),(3,8),(7,3),(11,0),(16,3),(20,8),(20,39)],fill=(206,154,58),outline=INK),d.rectangle([6,9,17,28],fill=(58,92,166),outline=(120,84,30)),d.rectangle([4,26,19,33],fill=(74,112,190),outline=INK),d.rectangle([1,20,5,38],fill=(228,180,80),outline=INK),d.rectangle([18,20,22,38],fill=(228,180,80),outline=INK),d.ellipse([9,2,14,7],fill=(200,60,80),outline=INK)))
def cauldron(): return cutout(16,18,lambda d:(d.polygon([(2,17),(4,12),(7,16),(9,11),(12,16),(14,13),(14,17)],fill=(240,130,40)),d.ellipse([1,3,14,15],fill=(52,54,64),outline=INK),d.ellipse([2,1,13,7],fill=(96,170,90),outline=INK),d.point([(5,3),(9,4)],fill=(200,240,170))))
def plant(): return cutout(14,22,lambda d:(d.polygon([(3,14),(11,14),(9,21),(5,21)],fill=(176,92,56),outline=INK),[d.ellipse([x,y,x+5,y+5],fill=c) for x,y,c in ((1,5,(52,112,58)),(7,4,(64,130,66)),(4,1,(88,158,78)),(4,8,(64,130,66)))],d.point([(4,3),(9,7)],fill=(244,130,150))))
def scope(): return cutout(26,30,lambda d:(d.line([12,16,5,29],fill=WD,width=2),d.line([12,16,19,29],fill=WD,width=2),d.line([12,16,12,28],fill=WL),d.line([3,19,22,4],fill=INK,width=8),d.line([3,19,22,4],fill=(206,154,58),width=6),d.line([4,17,21,3],fill=(246,212,120))))
def harp(): return cutout(18,26,lambda d:(d.line([2,24,13,24],fill=(206,154,58),width=3),d.arc([1,0,20,24],120,250,fill=(226,180,78),width=3),d.line([3,3,15,6],fill=(226,180,78),width=3),d.line([15,6,13,24],fill=(206,154,58),width=2),[d.line([x,5+x//4,x,22],fill=(250,244,226)) for x in (6,9,12)]))
def coffin(): return cutout(14,28,lambda d:(d.polygon([(3,0),(10,0),(13,7),(10,27),(3,27),(0,7)],fill=(124,80,44),outline=(46,28,16)),d.line([6,5,6,18],fill=(190,150,90)),d.line([3,9,9,9],fill=(190,150,90))))
def dummy(): return cutout(20,28,lambda d:(d.line([10,12,10,27],fill=WD,width=2),d.ellipse([5,8,14,20],fill=(206,170,98),outline=(104,76,36)),d.ellipse([6,0,13,8],fill=(216,182,112),outline=(104,76,36)),d.line([1,11,18,11],fill=(150,106,60),width=2),d.ellipse([8,12,11,15],fill=(196,48,50))))
def icebox(): return cutout(15,17,lambda d:(d.rectangle([0,4,14,16],fill=(92,150,190),outline=(36,70,100)),d.rectangle([0,1,14,6],fill=(206,236,248),outline=(36,70,100)),d.ellipse([4,8,10,12],fill=(200,120,90)),d.polygon([(10,10),(13,8),(13,12)],fill=(200,120,90)),d.point((5,9),fill=INK)))
seca=np.array(shop); q_=seca[96:]; q_[q_[...,:3].max(2)>130]=(83,61,27,255); seca=Image.fromarray(seca,'RGBA').copy()   # a vila inicial tem neve na soleira
class Casa:
    """`lo` fica no chão e `hi` passa por cima de quem está atrás do móvel; a imagem começa 8 pixels acima da casa"""
    def __init__(s,w,h,rows,door,wall='madeira',fl='tabua',rugs=(),on=(),seed=1,neve=False):
        s.w,s.h=w,h; assert len(rows)<=h-1,(w,h,rows); s.solid=set(); S=STYLE[wall]; P=(lambda i:i) if S is None else (lambda i:tint(i,S)); fr=shop if neve else seca; sp,w1,w2=P(fr),P(WALL),P(W2)
        im=new(w*T,h*T+8); im.paste(floor(fl,w,h,seed),(0,8)); im.paste(sp.crop((0,8,16,24)).resize((16,(h-1)*T),0),(0,8)); im.paste(sp.crop((96,8,112,24)).resize((16,(h-1)*T),0),((w-1)*T,8))
        for x in range(1,w-1): im.paste(sp.crop((32,0,48,8)),(x*T,0)); im.paste(w1 if x%2 else w2,(x*T,8))
        if wall not in('madeira','escura'): # parede de pedra no fundo
            q=STYLE[wall]; im.paste(bricks((w-2)*T,16,[sh(q[2],k) for k in (.9,1,1.08)],q[1],9,5,seed),(T,8))
        im.paste(sp.crop((0,0,16,16)),(0,0)); im.paste(sp.crop((96,0,112,16)),((w-1)*T,0)); y=h*T-T+8-9; mid=sp.crop((16,95,32,120))
        for x in range(1,w-1): im.paste(mid,(x*T,y))
        im.paste(sp.crop((0,95,16,120)),(0,y)); im.paste(sp.crop((96,95,112,120)),((w-1)*T,y))
        if len(door)==1: im.paste(sp.crop((46,95,66,120)),(door[0]*T-2,y))
        else: im.paste(floor(fl,2,2,seed),(door[0]*T,y+2),None) if 0 else im.paste(floor(fl,2,2,seed).crop((0,0,32,25)),(door[0]*T,y)); dd=ImageDraw.Draw(im); [dd.rectangle([x,y,x+2,y+24],fill=sh((S or [(0,0,0),(60,40,24),(100,66,36)])[2],.9)[:3],outline=INK) for x in (door[0]*T-2,door[0]*T+31)]
        s.lo=im; s.hi=new(*im.size); f=(h-1)*T+8; s.hi.paste(im.crop((0,f-9,im.width,f)),(0,f-9)); s.hi.paste((0,0,0,0),(door[0]*T,f-9,(door[-1]+1)*T,f)); s.door=door; s.q=random.Random(seed*7+w)
        for r in rugs:
            x,y,a,b=r[:4]; b=b if len(door)>1 else min(b,h-1-y); c,e=(r[4:] or ((130,40,40),(206,164,72))); rugd(s.lo,x*T+3,y*T+11,a*T-7,b*T-7,c,e)
        on=list(on)
        for cy,row in enumerate(rows):
            row=row.ljust(w-2,'.'); i=0
            while i<w-2:
                ch=row[i]; n=1
                if ch in'TZNAH':
                    while i+n<w-2 and row[i+n]==ch: n+=1
                if ch!='.': (s.wallbit if cy==0 else s.bit)(ch,i+1,cy,n,on)
                i+=n
    def put(s,im,x,y,cy):
        t=new(*s.lo.size); t.alpha_composite(im,(0,0)) if 0 else None
        X,Y=int(x),int(y); c=cy*T+8; top=im.crop((0,0,im.width,max(0,min(im.height,c-Y)))); bot=im.crop((0,max(0,min(im.height,c-Y)),im.width,im.height))
        if top.height: s.hi.alpha_composite(top,(max(0,X),max(0,Y)),(max(0,-X),max(0,-Y)))
        if bot.height: s.lo.alpha_composite(bot,(max(0,X),max(Y,c)),(max(0,-X),0))
    def stand(s,im,cx,cy,n=1,dy=0): s.put(im,cx*T+(n*T-im.width)//2,(cy+1)*T+8-im.height-1+dy,cy); s.solid|={(cx+j,cy) for j in range(n)}
    def wallbit(s,ch,cx,cy,n,on):
        d=ImageDraw.Draw(s.lo); x=cx*T
        if ch in'01234': s.lo.paste(shelfk(int(ch)),(x,8))
        elif ch=='O': s.lo.paste(oven,(x-2,5))
        elif ch=='j': window(d,x+4,11)
        elif ch=='b': d.polygon([(x+3,8),(x+12,8),(x+12,22),(x+8,18),(x+3,22)],fill=(150,40,48),outline=(70,20,26)); d.rectangle([x+6,11,x+9,14],fill=(232,190,84))
        elif ch=='v': d.pieslice([x+3,7,x+12,17],180,360,fill=INK); d.rectangle([x+3,12,x+12,22],fill=INK); [d.rectangle([x+4+4*u,10+4*v,x+7+4*u,13+4*v],fill=[(206,62,70),(240,176,62),(74,140,206),(96,180,104)][(u+v*2+cx)%4]) for u in (0,1) for v in range(3)]
        elif ch=='c': s.lo.alpha_composite(cutout(12,16,lambda d:[d.ellipse([a,y,a+2,y+4],outline=(150,150,160)) for a in (1,8) for y in range(0,12,4)]),(x+2,8))
        elif ch=='e': [(d.line([x+a,9,x+a,21],fill=(150,106,60)),d.polygon([(x+a-2,12),(x+a,8),(x+a+2,12)],fill=(206,212,224))) for a in (3,8,13)]
    def bit(s,ch,cx,cy,n,on):
        d=ImageDraw.Draw(s.lo); q=s.q
        if ch in'TZ':
            w=n*T-2; t=new(w,13); m=tab.crop((8,0,22,13)); [t.paste(m,(x,0)) for x in range(14,max(15,w-14),14)] if w>30 else None
            t.paste(tab.crop((0,0,min(15,w//2+1),13)),(0,0)); k=min(15,w//2); t.paste(tab.crop((30-k,0,30,13)),(w-k,0)); X,Y=cx*T+1,cy*T+10; s.put(t,X,Y,cy)
            for j in range(n):
                s.solid.add((cx+j,cy))
                if ch=='Z': s.put(cutout(14,8,lambda d:(d.polygon([(0,3),(6,2),(6,7),(0,7)],fill=(238,230,206),outline=(120,90,60)),d.polygon([(6,2),(12,3),(12,7),(6,7)],fill=(226,216,190),outline=(120,90,60)))) if j%2==0 else cutout(14,8,lambda d:[d.rectangle([2,5-k*2,10,6-k*2],fill=c) for k,c in enumerate(((150,44,44),(44,84,140),(64,120,70)))]),X+j*T+1,Y-3,cy)
                elif on:
                    nm=on.pop(0)
                    if nm=='mug': s.put(cutout(4,5,lambda d:(d.rectangle([0,0,2,4],fill=(214,160,60),outline=(110,76,30)),d.line([0,0,2,0],fill=(255,250,236)))),X+j*T+5,Y-1,cy)
                    elif nm: i=item(nm); s.put(i,X+j*T+(T-i.width)//2-1,Y+6-i.height,cy)
        elif ch=='B': s.lo.alpha_composite(bed,(cx*T,cy*T+8)); s.solid|={(cx,cy),(cx,cy+1)}
        elif ch=='k': x,y=cx*T+5,cy*T+9; d.ellipse([x,y,x+6,y+4],fill=(150,98,46),outline=(60,36,16)); d.line([x+1,y+5,x+1,y+6],fill=(60,36,16)); d.line([x+5,y+5,x+5,y+6],fill=(60,36,16))
        elif ch=='C': s.stand(barrel(),cx,cy)
        elif ch=='X': s.stand(crate([q.choice([(214,90,40),(150,170,70),(226,180,70),(190,60,50)])]),cx,cy)
        elif ch=='U': s.stand(item('chest'),cx,cy,dy=-1)
        elif ch=='L': b=new(16,30); ImageDraw.Draw(b).rectangle([0,0,15,29],fill=(92,58,30),outline=WL); b.paste(shelfk(2),(0,2)); b.paste(shelfk(3 if (cx+cy)%2 else 2).crop((0,0,16,12)),(0,17)); s.stand(b,cx,cy)
        elif ch=='N': s.stand(pew(n*T-2),cx,cy,n,-2)
        elif ch=='S': s.stand(statue('anjo' if s.w<11 else 'cavaleiro'),cx,cy)
        elif ch=='A': s.stand(altar(n*T-2),cx,cy,n)
        elif ch=='J': s.stand(bars(),cx,cy)
        elif ch=='W': s.stand(woodpile(16),cx,cy)
        elif ch=='Y': s.stand(crystal(14),cx,cy)
        elif ch=='H': s.stand(throne(),cx,cy,n)
        elif ch=='M': s.stand(sack(),cx,cy)
        elif ch=='P': s.stand(plant(),cx,cy)
        elif ch=='D': s.stand(dummy(),cx,cy)
        elif ch=='V': s.lo.alpha_composite(candle(3,cx),(cx*T+2,cy*T+8))
        elif ch=='F': s.stand(cauldron(),cx,cy)
        elif ch=='i': s.stand(lantern(),cx,cy)
        elif ch=='t': s.stand(scope(),cx,cy)
        elif ch=='h': s.stand(harp(),cx,cy)
        elif ch=='G': s.stand(anvil(),cx,cy)
        elif ch=='q': s.lo.alpha_composite(coffin(),(cx*T+1,cy*T+8)); s.solid|={(cx,cy),(cx,cy+1)}
        elif ch=='p': s.lo.alpha_composite(cutout(28,24,lambda d:(d.polygon([(3,3),(10,5),(18,5),(25,2),(23,9),(26,20),(18,17),(10,17),(2,21),(5,10)],fill=(168,128,86),outline=(84,58,38)),d.line([14,7,14,15],fill=(132,96,62)))),(cx*T+2,cy*T+8))
        elif ch=='a': s.stand(icebox(),cx,cy)
        else: raise ValueError(ch)
