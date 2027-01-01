"""Emain Ard: a capital branca acima das nuvens, na beira do abismo."""
from pecas import *
W_,H_=64,61
V=Vila('EmainArd',W_,H_,[(186,178,206),(196,190,216),(208,202,226),(220,216,236),(232,230,244)]); PX,PY=30,30; random.seed(6)
GRN=[(52,104,58),(76,136,68),(114,172,84)]
# mar de nuvens e abismo
Y,X=np.mgrid[0:H_*T,0:W_*T]; n=noise(W_*T,H_*T,70,3)*.5+noise(W_*T,H_*T,30,4)*.3+noise(W_*T,H_*T,11,5)*.2
def bands(v,cols): C=np.array([c+(255,) for c in cols],np.uint8); return C[np.clip((v*len(cols)).astype(int),0,len(cols)-1)]
cl=bands((n-70)/120,[(178,170,208),(190,183,216),(202,196,224),(214,209,232),(226,222,239),(238,235,246)]); warm=np.clip(1-np.hypot(X/(W_*T),Y/(H_*T)*.9)/.75,0,1)[...,None]; cl[...,:3]=np.clip(cl[...,:3]*(1+warm*np.array([.06,-.03,-.2])),0,255)
ab=bands((n-60)/130,[(22,12,40),(30,16,54),(40,20,70),(54,26,92),(72,34,118),(98,48,150)]); edge=(X/T+ (Y/T-30)*.06+ (V.n2-128)*.016)
far=edge>54; cl[far]=ab[far]; mid=(edge>52.5)&(edge<=54); cl[mid]=(cl[mid]*.5+ab[mid]*.5).astype(np.uint8); cl[...,3]=255; V.g=Image.fromarray(cl,'RGBA'); d=ImageDraw.Draw(V.g); q=random.Random(3)
def bolt(x,y,n=9):
    for _ in range(n): a=x+q.uniform(-14,14); b=y+q.uniform(10,22); d.line([x,y,a,b],fill=(150,80,220),width=3); d.line([x,y,a,b],fill=(226,186,255)); x,y=a,b
for x,y in ((58,28),(61,38),(57,46),(62,12)): bolt(x*T,y*T)
for _ in range(70): x,y=q.uniform(55,64)*T,q.uniform(0,58)*T; d.point((x,y),fill=(226,206,255))
# ilha: bordas de rocha
ISL=[(17,6),(47,6),(52,12),(53,20),(53,31),(49,35),(48,44),(45,51),(36,53),(24,53),(13,51),(8,44),(7.5,37),(3.5,33),(3,22),(6,15),(12,12)]
top=V.mask(lambda d:d.polygon([(x*T,y*T) for x,y in ISL],fill=255),.28,7)
from pecas import _cells,_paint
i_,e_=_cells(X*1.25,Y*.42,15,4); rock=np.array(_paint(i_,e_,[(176,170,178),(162,156,168),(188,182,186),(168,162,172)],2,(104,96,118),.9)); dep=np.zeros(top.shape,int); cur=top.copy()
for k in range(1,118): s=np.roll(top,k,0); s[:k]=0; lim=78+(noise(W_*T,1,13,9)[0]-128)*.34; a=s&~cur&(k<lim[None,:]); dep[a]=k; cur|=a
g=np.array(V.g); m=dep>0; kk=np.clip(1.08-dep/130,.35,1)[...,None]; g[m,:3]=np.clip(rock[...,:3]*kk*np.array([1,.96,1.06]),0,255)[m]; lo=m&~np.roll(m,-1,0); g[lo]=(70,60,92,255); pur=m&(X/T>48); g[pur,:3]=(g[pur,:3]*np.array([.74,.6,.96])).astype(np.uint8); V.g=Image.fromarray(g,'RGBA')
V.lay(top,V.tex([(92,142,70),(102,154,76),(112,166,84),(124,178,92)]),(66,104,58),(150,200,112),2)
MAR=[(222,220,222),(212,210,216),(230,228,230),(216,214,222)]; MJ=(174,170,186)
def go(d,*p,w=2.4):
    p=[(a*T,b*T) for a,b in p]; d.line(p,fill=255,width=int(w*T),joint='curve')
    for a,b in p: d.ellipse([a-w*T/2,b-w*T/2,a+w*T/2,b+w*T/2],fill=255)
def paths(d):
    d.ellipse([19*T,23*T,41*T,37*T],fill=255); go(d,(30,30),(33,22),(33,18),w=4); go(d,(30,34),(30,53.5),w=5.8); go(d,(14,49),(44,49),w=4.4); go(d,(24,28),(23,20),(16,17),(14,14)); go(d,(40,30),(46,32.5),(53,32.6),w=3.4); go(d,(38,27),(42,26)); go(d,(20,30),(15,28),w=1.8); go(d,(25,22),(25,16),w=1.8); go(d,(43,24),(49,20.6),w=2)
P=V.mask(paths)&top; V.lay(P,cobble(W_*T,H_*T,MAR,MJ,12),(150,146,160)); V.tufts(520,[(78,128,60),(140,190,98)],top&~P)
q=random.Random(9); d=ImageDraw.Draw(V.g)
for _ in range(330):
    x,y=q.randrange(W_*T),q.randrange(H_*T)
    if top[y,x] and not P[y,x]: c=q.choice([(250,246,250),(246,214,90),(222,120,170),(150,140,230)]); d.point([(x-1,y),(x+1,y),(x,y-1),(x,y+1)],fill=c); d.point((x,y),fill=(250,200,70))
# praça com o sol
V.flat(rings(166,106,[(200,196,206)]*4,MJ,60),PX*T-166,PY*T-104); V.flat(rings(160,100,MAR,MJ,15),PX*T-160,PY*T-100)
sun=new(300,190); d=ImageDraw.Draw(sun); c=(150,95)
for i in range(16):
    a=i*math.pi/8; R=(1.0 if i%4==0 else .78 if i%2==0 else .5); k=.63; tip=(c[0]+146*R*math.cos(a),c[1]+146*R*k*math.sin(a)); l=(c[0]+38*math.cos(a-.24),c[1]+38*k*math.sin(a-.24)); r_=(c[0]+38*math.cos(a+.24),c[1]+38*k*math.sin(a+.24)); d.polygon([l,tip,c],fill=(236,192,92)); d.polygon([r_,tip,c],fill=(206,154,58)); d.line([l,tip,r_],fill=(150,108,44))
d.ellipse([104,66,196,124],fill=(226,180,78),outline=(150,108,44)); d.ellipse([112,71,188,119],fill=MAR[0],outline=(150,108,44)); V.flat(sun,PX*T-150,PY*T-95)
# mureta com colunas
def balus(w):
    def f(d):
        d.rectangle([0,15,w,19],fill=WHITE[0][:3],outline=(126,122,142)); [ (d.ellipse([x,6,x+4,15],fill=WHITE[2][:3],outline=(140,136,156))) for x in range(2,w-5,7)]; d.rectangle([0,1,w,6],fill=WHITE[2][:3],outline=(126,122,142)); d.line([1,2,w-1,2],fill=(246,246,250))
    return cutout(w,20,f)
def balv(h):
    def f(d): d.rectangle([0,0,7,h-1],fill=WHITE[2][:3],outline=(126,122,142)); d.line([2,0,2,h],fill=(248,248,252)); [d.line([1,y,6,y],fill=(190,188,200)) for y in range(0,h,9)]
    return cutout(8,h,f)
PIL=lambda x,y:V.at(pillar(WHITE,32),x,y+.15,dz=3)
def run(*p):
    for (a,b),(c_,e) in zip(p,p[1:]):
        if b==e: V.put(balus(int(abs(c_-a)*T)),(a+c_)/2*T,b*T)
        else: V.put(balv(int(abs(e-b)*T)),a*T,max(b,e)*T,dz=-30)
    for a,b in p: PIL(a,b)
run((26.6,53.2),(13.5,53.2),(13.5,51.4),(8.6,51.4),(8.6,38),(4.2,38),(4.2,22),(6.4,22),(6.4,15.6)); run((33.4,53.2),(44,53.2),(44,51.4),(47.6,51.4),(47.6,36)); run((52.9,30.4),(52.9,13))
V.put(stairs(104,22,WHITE,side=8),30*T,61*T,dz=-10)
# caverna que desce
def cavern():
    w,h=164,150; i,ed=_cells(*[z.astype(float) for z in np.meshgrid(np.arange(w)*1.0,np.arange(h)*.8)],19,6); im=_paint(i,ed,[(186,180,184),(172,166,174),(198,192,194),(178,172,180)],3,(116,108,126),1.0); a=np.array(im); x=np.arange(w); tp=6+(abs(x-w*.48)/(w*.5))**2*92+np.repeat(np.random.RandomState(2).randint(0,13,w//9+2),9)[:w]; yy=np.arange(h)[:,None]; a[...,:3]=np.clip(a[...,:3]*(1.14-.42*(x/w))[None,:,None],0,255); a[yy<tp[None,:]]=0; im=Image.fromarray(a,'RGBA'); blotch(im,[(96,148,74),(114,168,86)],.1,4,9); d=ImageDraw.Draw(im); c=82; d.pieslice([c-32,h-106,c+31,h-42],180,360,fill=WHITE[2][:3],outline=INK); d.rectangle([c-32,h-74,c+31,h],fill=WHITE[0][:3]); d.pieslice([c-24,h-98,c+23,h-50],180,360,fill=(18,14,28)); d.rectangle([c-24,h-74,c+23,h],fill=(18,14,28)); im.alpha_composite(stairs(60,10,WHITE,up=False,dark=.82),(c-30,h-60)); return im
V.at(cavern(),13.2,15.2)
# castelo
def castle():
    W=300; H=326; im=new(W,H); c=W//2; B=H-26
    im.paste(bricks(W,40,WHITE,WJ,13,8,2),(0,H-40)); d=ImageDraw.Draw(im); d.rectangle([0,H-44,W-1,H-38],fill=WHITE[2][:3],outline=INK); d.line([0,H-1,W,H-1],fill=INK)
    def tw(r,h,x,y): t=tower(r,h,WHITE,WJ,cone=NAVY,flag=(64,104,186),seed=x,lit=True); im.alpha_composite(t,(x-t.width//2,y-t.height))
    tw(17,120,70,B-60); tw(17,120,W-70,B-60)
    b=house(7,7,'h','pedra',WHITE,NAVY,fh=54,chim=0,door=False,wins=False,foot=WHITE,seed=3); im.alpha_composite(b,(c-b.width//2,B-b.height-50)); tw(22,150,c,B-76); 
    for s in (-1,1):
        b=house(6,6,'h','pedra',WHITE,NAVY,fh=52,chim=0,door=False,wins=False,seed=5+s); im.alpha_composite(b,(c+s*88-b.width//2,B-b.height-8)); d=ImageDraw.Draw(im)
        for k in (-1,0,1): x=c+s*88+k*26-5; y=B-46; d.pieslice([x-1,y-7,x+10,y+7],180,360,fill=INK); d.rectangle([x-1,y,x+10,y+22],fill=INK); [d.rectangle([x+1+u*4,y-3+v*5,x+4+u*4,y+1+v*5],fill=[(70,120,210),(236,190,80),(200,70,90),(110,190,220)][(u+v*2+k)%4]) for u in (0,1) for v in range(5)]
    f=house(7,8,'v','pedra',WHITE,NAVY,fh=58,chim=0,door=False,wins=False,lit=(WHITE[0][:3],WHITE[2][:3]),foot=WHITE,seed=9); im.alpha_composite(f,(c-f.width//2,B-f.height)); d=ImageDraw.Draw(im); y=B-76; d.ellipse([c-17,y-17,c+16,y+16],fill=(222,178,64),outline=INK); cols=[(70,120,210),(236,190,80),(200,70,90),(110,190,220)]; [d.pieslice([c-14,y-14,c+13,y+13],k*30,k*30+30,fill=cols[k%4],outline=(60,54,80)) for k in range(12)]; d.ellipse([c-5,y-5,c+4,y+4],fill=(255,240,180),outline=(60,54,80))
    d.pieslice([c-25,B-58,c+24,B-10],180,360,fill=(222,178,64),outline=INK); d.rectangle([c-25,B-34,c+24,B],fill=(222,178,64)); doorway(d,c,B-1,21,34,(118,74,40),True); d.line([c,B-52,c,B],fill=(60,36,20)); 
    for s in (-1,1): x=c+s*42-6; d.polygon([(x,B-52),(x+12,B-52),(x+12,B-14),(x+6,B-20),(x,B-14)],fill=(58,92,166),outline=(28,44,88)); d.rectangle([x,B-54,x+12,B-51],fill=(222,178,64)); d.ellipse([x+3,B-42,x+9,B-34],fill=(240,202,96))
    tw(20,96,22,B+14); tw(20,96,W-22,B+14); d=ImageDraw.Draw(im); st=stairs(84,9,WHITE,side=9); im.alpha_composite(st,(c-42,H-54)); d.rectangle([c-17,H-54,c+16,H],fill=(52,84,158)); [d.line([c-17,y,c+16,y],fill=(38,64,128)) for y in range(H-50,H,6)]; [d.line([x,H-54,x,H],fill=(226,182,74)) for x in (c-16,c+15)]; return im
V.at(castle(),34,22.4); V.light(34,20.6,5,k=.2)
V.at(tower(21,128,WHITE,WJ,cone=NAVY,flag=(64,104,186),seed=77,lit=True),22.6,16.4)
d2=cutout(30,80,lambda d:[d.pieslice([x,y,x+5,y+7],180,360,fill=(40,36,54)) or d.rectangle([x,y+3,x+5,y+7],fill=(40,36,54)) or d.line([x-1,y+8,x+6,y+8],fill=(150,144,164)) for x in (3,12,21) for y in (2,20,38,56)]); V.at(d2,22.6,14.2,dz=60,shadow=False)
# bosque sagrado
V.at(leafball(168,126,GRN,9,(104,76,48),40,34),10.6,27.4)
def treehouse(): 
    im=house(3,3,'v','tabua',pal=[(74,124,56),(88,140,62),(64,110,50),(104,158,74)],mat='palha',chim=0,fh=26,door=True,wins=False,seed=3,doorc=(140,90,46),arch=False); return im
V.at(treehouse(),11.3,28.2,dz=20); V.light(11.3,27.6,3,k=.3)
V.lay(V.mask(lambda d:d.ellipse([7.6*T,31.4*T,13.4*T,34.6*T],fill=255),.2,5),V.tex([(70,160,186),(86,178,202),(104,196,216)]),(70,92,86),(206,240,246),2)
def menhir(k):
    c=(120,255,150)
    def f(d):
        d.polygon([(2,33),(3,8),(8,1),(14,4),(17,33)],fill=(150,152,164),outline=(70,72,86)); d.line([5,9,4,31],fill=(190,192,202)); d.polygon([(13,6),(14,5),(16,32),(13,32)],fill=(118,120,134))
        [d.ellipse([6,10,12,16],outline=c),d.line([9,8,9,24],fill=c)] if k%3==0 else [d.line([6,10,11,14],fill=c),d.line([11,14,6,18],fill=c),d.line([6,18,11,22],fill=c)] if k%3==1 else [d.line([9,9,9,23],fill=c),d.line([9,9,12,13],fill=c),d.line([9,16,6,20],fill=c)]
    return cutout(19,34,f)
for k in range(9):
    a=k/9*6.283+.35; x,y=10.5+5.3*math.cos(a),33.2+3.7*math.sin(a)
    V.at(menhir(k),x,y+.7); V.light(x,y-.4,1.9,(100,255,150),.3)
# casa do bardo, redonda
def bard():
    w=118; h=128; im=new(w,h); t=tower(46,38,WHITE,WJ,cone=NAVY,seed=4,slit=False); a=t; hh=a.height; top_=a.crop((0,0,a.width,106)).resize((a.width,62),0); im.alpha_composite(a.crop((0,106,a.width,hh)),(w//2-a.width//2,h-(hh-106))); im.alpha_composite(top_,(w//2-a.width//2,h-(hh-106)-62)); d=ImageDraw.Draw(im); c=w//2; doorway(d,c,h-4,10,24,(126,78,40),True); window(d,c-34,h-34,9,11); window(d,c+25,h-34,9,11); return im
V.at(cutout(150,62,lambda d:(d.ellipse([0,6,149,61],fill=WHITE[0][:3],outline=INK),d.ellipse([0,0,149,54],fill=WHITE[2][:3],outline=(140,136,156)))),18.8,25.6,dz=-60); V.at(bard(),18.6,24)
V.at(cutout(22,32,lambda d:(d.line([3,30,16,30],fill=(206,154,58),width=3),d.arc([2,0,24,30],120,250,fill=(226,180,78),width=3),d.line([4,4,18,8],fill=(226,180,78),width=3),d.line([18,8,16,30],fill=(206,154,58),width=2),[d.line([x,6+x//4,x,28],fill=(250,244,226)) for x in (7,10,13)])),22.6,25.3)
# observatório e pátio de treino
def obs():
    w=104; im=new(w,138); t=tower(40,40,WHITE,WJ,seed=6,slit=False,mer=False); im.alpha_composite(t,(w//2-t.width//2,138-t.height)); b=new(84,48); roof(b,[(42+41*math.cos(a),47+46*math.sin(a)) for a in np.linspace(math.pi,2*math.pi,24)],NAVY,'tabua',1.0); a=np.array(b); a[...,:3]=np.clip(a[...,:3]*(1.25-.6*(np.arange(84)/84))[None,:,None],0,255); b=Image.fromarray(a,'RGBA'); y=138-t.height+33; im.alpha_composite(b,(w//2-42,y-48)); d=ImageDraw.Draw(im); c=w//2; d.arc([c-42,y-48,c+41,y+44],180,360,fill=INK); d.rectangle([c-44,y-3,c+43,y+2],fill=(226,180,78),outline=INK); d.polygon([(c+2,y-46),(c+12,y-45),(c+18,y-8),(c+6,y-8)],fill=(20,18,36),outline=(226,180,78)); d.line([c+8,y-26,c+40,y-50],fill=INK,width=12); d.line([c+8,y-26,c+40,y-50],fill=(206,154,58),width=9); d.line([c+8,y-28,c+38,y-51],fill=(246,212,120),width=2); d.line([c+35,y-52,c+42,y-43],fill=(160,112,40),width=4); doorway(d,c,136,9,24,(126,78,40),True); window(d,c-28,106,8,11); window(d,c+21,106,8,11); return im
V.at(obs(),49.4,20.6)
V.lay(V.mask(lambda d:d.rounded_rectangle([42.4*T,23.6*T,52*T,29.6*T],12,fill=255),.1,3),V.tex([(206,178,126),(214,188,136),(222,198,148),(230,208,160)]),(158,130,86))
def shed():
    im=house(6,3,'h','pedra',WHITE,NAVY,fh=34,chim=0,door=False,wins=False,seed=4); d=ImageDraw.Draw(im); H=im.height; d.rectangle([8,H-30,im.width-9,H],fill=(70,58,58)); [d.rectangle([x,H-31,x+4,H-1],fill=(150,106,60),outline=INK) for x in (4,im.width//2-2,im.width-9)]
    for i,x in enumerate((20,32,62,76)): d.polygon([(x,H-22),(x+9,H-22),(x+9,H-14),(x+4,H-8),(x,H-14)],fill=((60,96,170),(180,54,60),(206,154,58),(80,130,90))[i],outline=INK)
    return im
V.at(shed(),45.2,24.7); V.at(wall_h(60,WHITE,WJ,fh=14,walk=4,seed=3),50.4,24.3); V.at(wall_h(70,WHITE,WJ,fh=14,walk=4,seed=4),50,30.5); V.at(wall_h(22,WHITE,WJ,fh=14,walk=4,seed=5),43,30.5)
tgt=cutout(18,26,lambda d:(d.line([3,25,8,12],fill=(112,76,42),width=2),d.line([15,25,10,12],fill=(112,76,42),width=2),d.ellipse([0,0,17,17],fill=(240,236,226),outline=INK),d.ellipse([3,3,14,14],fill=(196,48,50)),d.ellipse([6,6,11,11],fill=(240,236,226)),d.point((8,8),fill=(196,48,50)))); V.at(tgt,50.6,26); V.at(tgt,51.9,26.6)
rk=cutout(34,24,lambda d:([d.line([x,3,x,23],fill=(150,106,60),width=2) for x in (5,12,26)],[d.polygon([(x-2,4),(x,0),(x+2,4)],fill=(200,206,220)) for x in (5,12,26)],d.line([19,2,19,16],fill=(206,212,224),width=2),d.line([16,15,22,15],fill=(206,154,58)),d.rectangle([0,13,33,16],fill=(112,74,40),outline=(50,32,18)))); V.at(rk,44.2,28.2); V.at(rk,41.6,31.4)
# portal, quadro, poço, estátuas
V.at(portal().crop((0,0,32,34)),39.6,24); V.light(39.6,23.2,5,(170,90,255),.35); V.at(board(),41.9,26.2); V.at(well(WHITE,21),PX,31.9)
for x,y in ((25.2,27.4),(34.8,27.4),(25.2,35.4),(34.8,35.4)): V.at(statue('cavaleiro',GREYSTONE),x,y)
# casas do sul
def vines(im,s):
    d=ImageDraw.Draw(im); q=random.Random(s); H=im.height
    for _ in range(5):
        x=q.randrange(6,im.width-8)
        for y in range(H-q.randint(46,60),H-q.randint(4,26),2): x+=q.choice([-1,0,1]); d.ellipse([x-1,y,x+2,y+2],fill=q.choice(GRN)); (d.point((x+1,y),fill=q.choice([(236,110,150),(250,240,246)])) if q.random()<.25 else 0)
    return im
def balcony(im,x0,x1,y): d=ImageDraw.Draw(im); d.rectangle([x0,y,x1,y+4],fill=(150,106,60),outline=INK); d.rectangle([x0,y-9,x1,y-7],fill=(170,124,74),outline=INK); [d.line([x,y-7,x,y],fill=(150,106,60)) for x in range(x0+2,x1,4)]; return im
a_=vines(house(7,6,'v','taipa',[(232,226,220)],NAVY,floors=2,fh=26,chim=.74,seed=41),3); V.at(balcony(a_,34,86,a_.height-26),12.6,47.6)
b_=vines(house(9,6,'h','taipa',[(232,226,220)],NAVY,floors=2,fh=27,chim=.25,dorm=2,seed=42),8); V.at(balcony(b_,20,130,b_.height-26),21.4,46.6); V.light(21.4,46,4.6,k=.22); [V.at(barrel(),x,y) for x,y in ((16.9,47.5),(17.6,48),(25.9,47))]; V.at(awall_sign(),26.8,45.2,dz=40,shadow=False); V.at(bench_table(),20.2,50.2); V.at(bench_table(),24.4,50.9)
c_=vines(house(7,6,'h','pedra',WHITE,NAVY,floors=1,fh=34,chim=.7,dorm=1,seed=43),12); V.at(c_,37.9,41.6)
c3=vines(house(6,6,'h','liso',[(232,226,220)],NAVY,floors=2,fh=26,chim=.3,seed=44),15); V.at(c3,44.6,42)
def shop():
    im=house(8,6,'h','liso',[(236,228,210)],GOLD,fh=36,chim=0,seed=45,wins=False,foot=WHITE,doorc=(110,70,40),arch=True,beam=(206,154,58)); d=ImageDraw.Draw(im); H=im.height; c=im.width//2+8; d.ellipse([c-20,H-58,c+3,H-36],fill=(244,206,104),outline=INK); d.ellipse([c-15,H-53,c-2,H-41],fill=(206,154,58),outline=(120,84,30)); 
    for x in (12,im.width-46): 
        d.pieslice([x,H-34,x+34,H-10],180,360,fill=(112,82,48),outline=INK); d.rectangle([x,H-22,x+34,H-6],fill=(112,82,48),outline=INK); d.pieslice([x+3,H-31,x+31,H-12],180,360,fill=(122,150,186)); d.rectangle([x+3,H-22,x+31,H-9],fill=(122,150,186)); [d.ellipse([x+5+i*7,H-16,x+10+i*7,H-10],fill=k,outline=INK) for i,k in enumerate(((240,200,80),(220,70,80),(110,210,230),(150,220,120)))]
    return im
V.at(shop(),40,50.4); V.light(40,49.6,5,(255,200,90),.3)
chest=load('sprites/items/chest.png') if os.path.exists(A+'sprites/items/chest.png') else crate(); V.at(chest,44.9,50.6); V.at(chest,35.2,50.6); V.at(lantern(),34.3,51.6); V.at(lantern(),46.2,50.8)
for x,y in ((26.5,39.4),(33.5,39.4),(26.5,52),(33.5,52)): V.at(lantern(),x,y); V.light(x,y-1,2,k=.2)
# ponte quebrada sobre o abismo
def bridge(w,h=46,cutr=True,s=1):
    im=new(w,h+70); im.paste(cobble(w,h,MAR,MJ,11,s),(0,10)); im.paste(bricks(w,58,WHITE,WJ,12,7,s),(0,h+10)); d=ImageDraw.Draw(im); a=np.array(im); xx,yy=np.meshgrid(np.arange(w),np.arange(im.height)); hole=(((xx%58)-29)**2/21**2+(yy-(h+62))**2/38**2<1)&(yy>h+14); a[hole]=0; a[h+10:,:,:3]=(a[h+10:,:,:3]*np.array([.8,.72,.92])).astype(np.uint8); rs=np.repeat(np.random.RandomState(s).randint(0,22,im.height//7+2),7)[:im.height]
    if cutr: a[xx>=(w-rs)[:,None]]=0
    else: a[xx<rs[:,None]]=0
    im=Image.fromarray(a,'RGBA'); b=balus(w-24); im.alpha_composite(b,(0 if cutr else 24,0)); im.alpha_composite(b,(0 if cutr else 24,h-8)); return im
V.put(bridge(92),55.6*T,38.2*T,dz=-150,shadow=False); V.put(bridge(56,cutr=False,s=3),62.4*T,39.4*T,dz=-150,shadow=False)
def floatrock(w,s):
    h=int(w*.9); i,ed=_cells(*[z.astype(float) for z in np.meshgrid(np.arange(w),np.arange(h))],12,s); a=np.array(_paint(i,ed,[(150,140,164),(136,126,152),(162,152,174),(142,132,158)],s,(84,72,108))); xx,yy=np.meshgrid(np.arange(w),np.arange(h)); lim=(w/2)*(1-np.clip(yy/h-.22,0,1)**1.1*1.22)+np.repeat(np.random.RandomState(s).randint(-3,3,h//4+2),4)[:h][:,None]; t=np.hypot((xx-w/2)/(w/2),(yy-h*.22)/(h*.22)); ok=np.where(yy<h*.22,t<1,abs(xx-w/2)<lim); a[~ok]=0; im=Image.fromarray(a,'RGBA'); d=ImageDraw.Draw(im); d.ellipse([1,1,w-2,h*.42],fill=(206,200,216),outline=(110,100,134)); d.line([w*.3,h*.1,w*.45,h*.32],fill=(150,142,166)); d.line([w*.6,h*.08,w*.72,h*.3],fill=(150,142,166)); return im
for i,(x,y,w) in enumerate(((58.6,37.6,26),(56,26,22),(60.4,22,34),(57.4,15,18),(61.6,10.4,26),(56.4,46,34),(61,50,24),(54,53.6,20),(59,55.6,36),(50.6,54.4,16),(60.2,31,14))): V.at(floatrock(w,i+1),x,y,shadow=False)
# árvores e ciprestes
def cyp(h): 
    def f(d): d.rectangle([6,h-6,8,h-1],fill=(92,62,38)); d.ellipse([0,0,14,h-4],fill=GRN[0],outline=(28,60,36)); d.ellipse([1,2,10,h-8],fill=(60,116,62)); [d.line([3+i%4,y,6+i%4,y-2],fill=GRN[1]) for i,y in enumerate(range(8,h-8,5))]
    return cutout(15,h,f)
for x,y,h in ((23.4,21,44),(44.6,22.3,40),(26.2,21.8,34),(42.4,19,0),(27.4,42.4,40),(32.9,42.3,40),(8,43,38),(16.2,37.6,34),(46.9,48.6,32)): 
    if h: V.at(cyp(h),x,y)
for i,(x,y,w) in enumerate(((7,20,46),(18.8,16.3,36),(46.8,11.6,44),(51.6,13.4,40),(5.6,37.4,30),(17.8,38.4,34),(41.8,36.8,30),(10,40.2,34))): V.at(leafball(w,int(w*.85),GRN,i+20,th=11),x,y)
# moradores e pombas
V.at(person('james_v_elder',[(blue,(70,104,190))],lambda d:(d.polygon([(9,10),(9,6),(11,8),(13,5),(15,8),(17,6),(17,10)],fill=(244,200,76)),d.rectangle([8,17,15,18],fill=(244,244,248)),d.line([20,10,20,24],fill=(226,180,78)),d.ellipse([19,7,21,10],fill=(110,210,240)))),34,21.2,dz=60)
V.at(person('james_v_runist',None,lambda d:(d.line([21,7,21,24],fill=(122,84,48)),d.ellipse([19,3,23,8],fill=(96,160,74)))),10.4,36)
V.at(person('james_v_woman',[(pink,(132,44,66))],lambda d:(d.rectangle([10,17,15,19],fill=(176,182,198)),d.line([20,4,20,24],fill=(150,106,60)),d.polygon([(18,6),(20,0),(22,6)],fill=(214,220,232)))),47.2,27.4)
V.at(person('james_v_man',[(green,(58,142,88))],lambda d:(d.ellipse([16,17,21,22],fill=(190,130,66),outline=(84,52,26)),d.line([20,17,24,12],fill=(112,74,40)),d.polygon([(8,10),(18,10),(13,6)],fill=(44,104,66)),d.line([16,8,19,3],fill=(232,80,70)))),27.2,31.6)
V.at(person('james_v_farmer'),11,49.9); V.at(person('james_v_girl'),35.6,31.6); V.at(_sheet('james_merchant_3').crop((0,0,16,16)),38,51.7)
dove=cutout(9,8,lambda d:(d.polygon([(0,5),(4,3),(7,1),(8,3),(6,6),(3,6)],fill=(250,250,252),outline=(160,160,178)),d.point((8,2),fill=(230,150,60)))); fly=cutout(11,9,lambda d:(d.polygon([(0,1),(5,5),(10,0),(8,6),(3,7)],fill=(252,252,254),outline=(160,160,178))))
for i,(x,y) in enumerate(((37.2,31),(37.9,32),(38.6,30.9),(37.3,32.8),(39.2,32.2),(25.4,10),(19.4,8.8),(26,7),(20,12.6),(25.2,12.6),(24.6,4.6),(18.6,5.6))): V.at(dove if i<5 else fly,x,y,dz=0 if i<5 else 400,shadow=i<5)
