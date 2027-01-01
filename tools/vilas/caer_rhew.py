"""Caer Rhew: mineiros e caçadores nas ruínas do forte de gelo."""
from pecas import *
V=Vila('CaerRhew',58,50,[(188,206,224),(204,219,234),(218,230,241),(230,239,247),(240,246,251)])
PX,PY=28.5,26.5; random.seed(3); SL=[(104,90,76),(116,100,84),(94,80,68),(126,110,92)]
def go(d,*p,w=2.2):
    p=[(a*T,b*T) for a,b in p]; d.line(p,fill=255,width=int(w*T),joint='curve')
    for a,b in p: d.ellipse([a-w*T/2,b-w*T/2,a+w*T/2,b+w*T/2],fill=255)
def paths(d):
    d.ellipse([20.5*T,21*T,37.5*T,33*T],fill=255); go(d,(PX,20),(PX,36),(28.5,51),w=2.8); go(d,(22,25),(18,21),(8,16),(6.5,13)); go(d,(21,28),(16,30),(13,29.5)); go(d,(23,31),(19,36.5),(14,38.5),(8,40.5)); go(d,(19,36.5),(18.5,38.5))
    go(d,(36,27),(41,28.4),(51,30.5)); go(d,(35,31),(40,38.6),(46,43),(50,45)); go(d,(36,24),(41,21.5),(44,20.6),w=1.6)
cob=cobble(58*T,50*T,[(92,98,112),(84,90,104),(102,108,122),(96,102,118)],(58,64,80),10); P=V.mask(paths,.45); V.lay(P,cob,(150,172,194),(70,78,96))
# neve acumulada por cima das pedras
k=(V.n1*.6+V.n2*.4>172)&P; V.lay(k,V.tex([(204,219,234),(222,233,243),(236,243,249)],5),(176,198,216))
V.tufts(260,[(150,176,200),(168,190,210)],~P,8)
# lago
def lake(d): d.ellipse([33.5*T,8.5*T,53*T,20.5*T],fill=255); d.ellipse([30.5*T,12*T,42*T,20.3*T],fill=255); d.rectangle([40*T,-3*T,46*T,12*T],fill=255)
L=V.mask(lake,.3); ice=V.tex([(74,140,176),(80,148,184),(86,156,190),(94,164,198)],9); d=ImageDraw.Draw(ice); q=random.Random(8)
for _ in range(34):
    x,y=q.uniform(31,53)*T,q.uniform(8,20)*T; a=q.uniform(0,3.1)
    for j in range(q.randint(2,5)): n=q.uniform(8,26); X,Y=x+math.cos(a)*n,y+math.sin(a)*n*.6; d.line([x,y+1,X,Y+1],fill=(52,108,146)); d.line([x,y,X,Y],fill=(206,236,248)); x,y=X,Y; a+=q.uniform(-.8,.8)
for _ in range(60): x,y=q.uniform(31,53)*T,q.uniform(3,20)*T; n=q.randint(4,12); d.line([x,y,x+n,y-n//2],fill=(132,194,220))
V.lay(L,ice,(58,104,136),(226,241,250),4)
V.flat(cutout(30,18,lambda d:(d.ellipse([0,0,29,17],fill=(222,238,248)),d.ellipse([3,2,26,14],fill=(18,42,62)),d.line([8,8,20,8],fill=(52,92,118)))),47.2*T,18.2*T)
# aurora refletida no gelo
a=np.array(V.g).astype(float); Y,X=np.mgrid[0:50*T,0:58*T]
for off,c in ((0,(70,255,170)),(46,(120,110,255))): w=np.clip(1-np.abs(Y-X*.35+190-off+22*np.sin(X/38))/26,0,1)*.24; w=np.ceil(w*16)/16*L; a[...,:3]=a[...,:3]*(1-w[...,None])+np.array(c)*w[...,None]
V.g=Image.fromarray(a.astype(np.uint8),'RGBA')
ROCK=[(78,84,98),(88,94,110),(68,74,88),(98,104,120)]
def crag(w,h,seed,hole=None):
    """paredão de rocha com neve nos degraus"""
    n=noise(w,h,22,seed)*.55+noise(w,h,8,seed+1)*.3+noise(w,h,3,seed+2)*.15; x=np.arange(w); e=np.minimum(x,w-1-x)/(w*.16); top=(1-np.clip(e,0,1)**.5)*h*.5+np.repeat(np.random.RandomState(seed).randint(0,14,w//9+2),9)[:w]; y=np.arange(h)[:,None]; m=y>top[None,:]
    yy,xx=np.mgrid[0:h,0:w]; i,ed=_cells(xx*1.0,yy*.62+n*.1,17,seed); im=_paint(i,ed,ROCK,seed,(44,48,62),1.0); a=np.array(im); a[...,:3]=np.clip(a[...,:3]*(.72+.5*(n/255))[...,None],0,255)
    upper=np.roll(ed<1.0,2,0)&(n>150)&(np.roll(i,-3,0)!=i); s=(y-top[None,:]<9+n/22)|np.roll(upper,1,0)|upper; a[s&m]=SNOW[0]+(255,); lo=s&~np.roll(s,-1,0)&m; a[lo]=(166,190,212,255); a[~m]=0; im=Image.fromarray(a,'RGBA'); d=ImageDraw.Draw(im); d.line([0,h-1,w,h-1],fill=(40,44,58)); return im
from pecas import _cells,_paint
# serra ao norte e a escada que entra na montanha
for x0,x1,y,hh,s in ((0,15,7.6,118,3),(14,24,4.6,70,7),(23,41,3.9,60,9),(46,58,4.2,66,12)): V.put(crag(int((x1-x0)*T),hh,s),(x0+x1)/2*T,y*T,dz=-40)
V.put(crag(70,150,21),1*T,20*T,dz=-200)
def arch(w=86,h=92):
    im=new(w,h); b=bricks(w,h,ICESTONE,IJ,11,7,6); im.paste(b,(0,0)); d=ImageDraw.Draw(im); c=w//2; d.pieslice([c-28,14,c+27,70],180,360,fill=(128,142,160),outline=INK); d.rectangle([c-28,42,c+27,h],fill=(128,142,160)); d.pieslice([c-22,20,c+21,66],180,360,fill=(20,24,38)); d.rectangle([c-22,42,c+21,h],fill=(20,24,38)); d.line([0,0,0,h],fill=INK); d.line([w-1,0,w-1,h],fill=INK); d.rectangle([0,0,w,4],fill=SNOW[0]); d.line([0,5,w,5],fill=(168,192,212)); im.alpha_composite(battlement(w,ICESTONE,8,9,6),(0,0)); icicles(im,4,6); im.alpha_composite(stairs(44,4,ICESTONE,dark=.5,rail=False),(c-22,h-24)); return im
V.at(arch(),6.5,8.2); V.at(stairs(64,13,ICESTONE),6.5,13.1,dz=10)
def wl(x0,x1,y,b,s,fh=38): V.put(wall_h(int((x1-x0)*T),ICESTONE,IJ,fh=fh,broken=b,snow=True,seed=s),(x0+x1)/2*T,y*T)
wl(21,33.4,7.4,26,2); wl(13,21,7.4,18,4); wl(47,58,7,24,5); V.at(tower(28,82,ICESTONE,IJ,snow=True,seed=3),24.6,8.4); V.at(tower(28,84,ICESTONE,IJ,snow=True,seed=4),48.6,8)
wl(0,24.6,48,16,6,30); wl(32.4,40,48,16,7,30)
def gate():
    w,h=128,88; im=new(w,h); im.paste(bricks(w,h-8,ICESTONE,IJ,11,7,9),(0,8)); d=ImageDraw.Draw(im); c=w//2; a=np.array(im); m=Image.new('L',im.size,0); md=ImageDraw.Draw(m); md.pieslice([c-25,28,c+24,78],180,360,fill=255); md.rectangle([c-25,52,c+24,h],fill=255); a[np.array(m)>0]=0; im=Image.fromarray(a,'RGBA'); d=ImageDraw.Draw(im); d.arc([c-26,27,c+25,79],180,360,fill=(150,166,184),width=3); d.line([c-26,52,c-26,h],fill=(150,166,184),width=2); d.line([c+25,52,c+25,h],fill=(150,166,184),width=2)
    for x in (0,w-34): d.rectangle([x,6,x+33,h-1],outline=INK)
    im.alpha_composite(battlement(w,ICESTONE,9,10,7),(0,0)); d=ImageDraw.Draw(im); d.rectangle([0,9,w,13],fill=SNOW[0]); d.line([0,14,w,14],fill=(168,192,212)); icicles(im,7,15)
    for s in (0,1): x=c-24 if s==0 else c+14; d.rectangle([x,48,x+9,h-2],fill=(116,78,42),outline=(44,28,16)); d.line([x,58,x+9,58],fill=(70,74,86),width=2); d.line([x,74,x+9,74],fill=(70,74,86),width=2)
    return im
V.at(gate(),28.5,48.4)
# casas
V.at(forge(11,7,GREYSTONE,SLATE,'telha',snow=.45,big=True),18.5,19.4); V.light(18.5,18,8.5,(255,140,50),.6); V.at(anvil(),20.6,20.1); V.at(crate(),13.9,19.8); V.at(barrel(),23.9,19.6)
sword=cutout(9,20,lambda d:(d.line([4,0,4,4],fill=(112,74,42),width=2),d.rectangle([1,5,8,6],fill=(206,170,80)),d.rectangle([3,7,5,19],fill=(196,206,220),outline=(84,92,112))))
pile=cutout(64,16,lambda d:(d.ellipse([0,2,63,26],fill=SNOW[0]),d.arc([0,2,63,26],180,360,fill=(170,194,214))))
V.at(pile,25.6,23.4); [V.at(sword,23.9+i*.85,22.9-(.25 if i%2 else 0),dz=12,shadow=False) for i in range(5)]
def longhouse():
    im=house(12,7,'h','tabua',pal=WOODR,mat='tabua',fh=34,chim=0,snow=.34,seed=21,winh=10); W=im.width; o=new(W+28,im.height+12); o.alpha_composite(im,(14,12)); d=ImageDraw.Draw(o)
    for s in (0,1):
        X=(lambda x:x) if s==0 else (lambda x:o.width-1-x); P=[(18,44),(12,34),(10,22),(4,18),(3,12),(9,10),(12,5),(15,10),(18,18),(22,30)]; d.polygon([(X(x),y) for x,y in P],fill=(128,86,46),outline=(48,30,18)); d.rectangle(sorted([X(8),X(9)])[:1]+[13]+sorted([X(8),X(9)])[1:]+[14],fill=(255,200,90))
    c=o.width//2
    for x in (c-26,c+18): d.rectangle([x,o.height-34,x+5,o.height-1],fill=(138,94,52),outline=(48,30,18)); [d.point((x+2,y),fill=(206,160,92)) for y in range(o.height-30,o.height-3,4)]
    return o
V.at(longhouse(),11.5,29.3); V.light(11.5,28.8,6,k=.5); V.at(lantern(),19,29.6); V.light(19,28.6,3)
def kennel(): return house(3,2,'v','tabua',pal=WOODR,mat='tabua',fh=17,chim=0,door=False,wins=False,snow=.75,lit=DARKW,seed=5)
for x in (3.2,7): k_=kennel(); d=ImageDraw.Draw(k_); c=k_.width//2; d.pieslice([c-8,k_.height-18,c+7,k_.height-2],180,360,fill=(28,20,18)); d.rectangle([c-8,k_.height-10,c+7,k_.height],fill=(28,20,18)); V.at(k_,x,34.3)
sled=cutout(38,20,lambda d:(d.line([0,17,32,17],fill=(112,76,42),width=2),d.arc([26,7,37,18],270,90,fill=(112,76,42),width=2),d.rectangle([2,8,29,12],fill=(146,100,56),outline=(52,34,20)),[d.line([x,12,x,17],fill=(92,60,34)) for x in (5,15,26)]))
V.at(sled,10.4,34.4); 
for x,y in ((5.3,35.6),(5.3,31)): V.at(fence_h(170,snow=True),5.7,35.9) if y>33 else None
def green_h():
    w,h=78,84; im=new(w,h); d=ImageDraw.Draw(im); q=random.Random(6); d.polygon([(4,30),(16,2),(w-5,2),(w-1,30),(w-1,h-1),(4,h-1)],fill=(58,110,84)); 
    for _ in range(190): x,y=q.randint(6,w-7),q.randint(8,h-8); c=q.choice([(74,152,84),(104,192,98),(50,118,76),(140,214,116),(230,120,140),(248,214,110)]); d.ellipse([x-3,y-2,x+2,y+2],fill=c)
    o=Image.new('RGBA',im.size,(190,236,226,0)); od=ImageDraw.Draw(o); od.polygon([(4,30),(16,2),(w-5,2),(w-1,30)],fill=(214,246,240,110)); od.rectangle([4,30,w-1,h-1],fill=(196,240,230,62)); im.alpha_composite(o); d=ImageDraw.Draw(im)
    for i in range(6): x=4+i*(w-5)//5; d.line([x,30,16+i*(w-21)//5,2],fill=(224,240,240)); d.line([x,30,x,h-1],fill=(224,240,240)); d.line([x+1,30,x+1,h-1],fill=(74,110,112))
    for y in (2,16,30,48,66): d.line([4 if y>=30 else 16-int(12*(y-2)/28),y,w-1,y],fill=(224,240,240)); d.line([5,y+1,w-1,y+1],fill=(74,110,112))
    d.rectangle([4,h-9,w-1,h-1],fill=(118,120,128),outline=INK); d.polygon([(16,2),(w-5,2),(w-4,6),(50,8),(30,6),(15,9)],fill=SNOW[0]); return im
V.at(house(6,6,'v','tabua',pal=WOODR,mat='tabua',chim=.72,snow=.5,seed=23),6.5,42.6); V.at(green_h(),12.2,42.6); V.light(12.2,40.5,5,(140,255,150),.4); V.light(6.5,42,3.4)
for x in (3,10.2): V.at(crate([(90,170,84),(116,196,100)]),x,43.2)
V.at(house(7,6,'h','liso',[(196,186,166)],WOODR,chim=.72,snow=.92,seed=25),20.6,40.2); V.light(20.6,39.6,4); V.at(woodpile(30),16,40.8)
def hunter():
    im=house(9,6,'h','toras',pal=WOODR,mat='tabua',chim=0,snow=.3,seed=27); d=ImageDraw.Draw(im); H=im.height; c=(9//2)*T+8+4
    d.polygon([(28,48),(38,42),(52,44),(64,42),(70,52),(60,60),(58,72),(48,64),(38,74),(36,60)],fill=(168,128,86),outline=(84,58,38)); d.line([48,48,48,62],fill=(132,96,62)); y=H-30
    for s in (-1,1): d.line([(c,y+4),(c+s*8,y-1),(c+s*13,y-10)],fill=(226,212,180),width=2); d.line([c+s*8,y-1,c+s*6,y-9],fill=(226,212,180)); d.line([c+s*11,y-5,c+s*17,y-7],fill=(226,212,180))
    d.ellipse([c-4,y,c+3,y+7],fill=(240,230,204),outline=(110,92,70)); return im
V.at(hunter(),43,27.8); V.light(43,27.4,4.5,k=.45)
def rack(c=(150,106,66)): return cutout(30,30,lambda d:(d.line([2,2,2,29],fill=(112,76,42),width=2),d.line([27,2,27,29],fill=(112,76,42),width=2),d.line([0,4,29,4],fill=(140,96,54),width=2),d.polygon([(7,6),(23,6),(26,12),(21,17),(24,25),(15,22),(6,25),(9,16),(4,12)],fill=c,outline=(74,48,30)),d.line([15,8,15,20],fill=sh(c,.8)[:3])))
V.at(rack(),49.3,28.4); V.at(rack((176,150,120)),51,27.2); V.at(cutout(34,28,lambda d:(d.line([2,4,2,27],fill=(112,76,42),width=2),d.line([31,4,31,27],fill=(112,76,42),width=2),d.line([0,5,33,5],fill=(140,96,54),width=2),[d.polygon([(x,6),(x+4,14),(x+1,19),(x-3,14)],fill=(168,58,48),outline=(84,26,26)) for x in (8,17,26)])),37.2,28.3)
V.at(house(6,6,'h','pedra',GREYSTONE,WOODR,chim=.3,snow=.92,seed=29),53,34.2); V.light(53,33.8,3.6); V.at(woodpile(24),56.6,35)
def shop():
    im=house(8,7,'v','taipa',pal=VIOLET,chim=.76,snow=.16,seed=31,beam=(78,54,62),doorc=(100,62,120),arch=True); g=crystal(30); im.alpha_composite(g,(im.width//2-38,im.height-66)); im.alpha_composite(g,(im.width//2+6,im.height-66)); return im
V.at(shop(),39.5,39.6); V.light(39.5,38.6,5,(150,180,255),.5); V.at(crystal(24),34.8,40); V.at(barrel(),44.2,39.8); V.at(barrel(),44.9,40.3)
def bigsled():
    im=new(54,40); im.alpha_composite(sled.resize((54,24),0),(0,16)); [im.alpha_composite(crate().resize((15,14),0),(x,y)) for x,y in ((3,14),(17,14),(31,14),(10,3),(24,3))]; return im
V.at(bigsled(),34.6,43.8)
# mina e caverna de lava
V.put(crag(14*T,104,41),51.4*T,45.6*T,dz=-30); V.put(crag(int(9.5*T),96,43),53.4*T,49.8*T,dz=-10)
def cave():
    im=new(84,62); d=ImageDraw.Draw(im); q=random.Random(5)
    for k,c in ((0,(40,42,54)),(5,(70,34,30)),(10,(132,50,26)),(16,(206,90,32)),(23,(250,160,60))): d.pieslice([k,k,83-k,120-k],180,360,fill=c)
    im.alpha_composite(stairs(50,4,[(120,70,56)]*4,up=False,dark=.0,rail=False),(17,38)); return im
V.at(cave(),53.4,49.7,dz=10); V.light(53.4,48,6.5,(255,120,40),.6)
def mine(): return cutout(54,50,lambda d:(d.rectangle([7,10,46,49],fill=(18,16,22)),d.rectangle([2,6,9,49],fill=(128,86,46),outline=(44,28,16)),d.rectangle([44,6,51,49],fill=(128,86,46),outline=(44,28,16)),d.rectangle([0,0,53,9],fill=(150,102,56),outline=(44,28,16)),d.line([1,2,52,2],fill=(184,134,80)),d.ellipse([22,12,31,21],fill=(255,206,96))))
V.at(mine(),48.2,45.5,dz=10); V.light(48.2,44.4,3.4,k=.5)
def rails(x0,y0,x1,y1,n=14):
    d=ImageDraw.Draw(V.g)
    for i in range(n): t=i/n; x,y=(x0+(x1-x0)*t)*T,(y0+(y1-y0)*t)*T; d.rectangle([x-3,y-6,x,y+6],fill=(104,70,40))
    for o in (-4,3): d.line([x0*T,y0*T+o+1,x1*T,y1*T+o+1],fill=(50,54,66),width=2); d.line([x0*T,y0*T+o,x1*T,y1*T+o],fill=(164,172,186))
rails(41.5,46.6,48.2,45.2,16); V.at(cart([(90,200,240),(232,90,120),(130,220,120),(246,206,96),(190,130,240)]),44.4,46.4)
pick=cutout(20,20,lambda d:(d.line([4,18,15,5],fill=(140,98,56),width=2),d.arc([4,0,19,16],215,350,fill=(168,176,190),width=3))); V.at(pick,51,45.9,dz=20)
# píer, cabana do pescador e barco
V.at(cutout(76,26,lambda d:([d.rectangle([x,12,x+3,25],fill=(92,60,34),outline=(40,26,16)) for x in (2,26,50,70)],d.rectangle([0,0,75,13],fill=(140,96,54),outline=(50,32,18)),[d.line([x,1,x,12],fill=(96,62,34)) for x in range(6,75,7)],d.rectangle([0,0,75,2],fill=SNOW[0]))),49,16.6)
V.at(house(6,5,'h','tabua',pal=WOODR,mat='tabua',chim=.3,snow=.8,seed=33,fh=26),54,15.4); V.light(54,15,3.4)
V.at(cutout(36,24,lambda d:(d.line([2,0,2,23],fill=(112,76,42),width=2),d.line([33,0,33,23],fill=(112,76,42),width=2),d.line([0,3,35,3],fill=(150,106,62)),[d.ellipse([x-2,4,x+2,15],fill=(150,176,196),outline=(70,92,112)) for x in (8,15,22,28)])),55.3,18.2)
V.at(cutout(58,22,lambda d:(d.polygon([(0,2),(57,0),(48,18),(10,19)],fill=(122,80,44),outline=(46,28,16)),d.polygon([(5,4),(52,3),(46,8),(11,9)],fill=(66,42,26)),d.line([8,13,50,12],fill=(160,110,64)),d.rectangle([22,3,26,9],fill=(150,104,60)),d.rectangle([36,3,40,9],fill=(150,104,60)),d.polygon([(4,18),(54,17),(58,21),(0,21)],fill=(206,234,246)))),41.5,13.8)
# praça
V.at(portal().crop((0,0,32,34)),PX,21.6); V.light(PX,20.8,6,(170,90,255),.5); V.at(board(True),33.2,22.8)
V.at(campfire(),26.6,28.6); V.light(26.6,27.6,7,(255,150,60),.6)
def bigking():
    s=statue('rei',[(146,164,186),(132,150,172),(160,178,198),(140,158,180)]).resize((36,57),0); blotch(s,SNOW,.08,3,5); o=new(48,76); d=ImageDraw.Draw(o); d.rectangle([2,54,45,75],fill=(112,120,138),outline=INK); d.rectangle([0,50,47,57],fill=(138,148,166),outline=INK); d.rectangle([0,49,47,51],fill=SNOW[0]); o.alpha_composite(s,(6,0)); icicles(o,3,57); return o
V.at(bigking(),32.4,28.8)
def snowman(): return cutout(24,30,lambda d:(d.ellipse([4,13,19,29],fill=SNOW[0],outline=(150,176,200)),d.ellipse([6,2,17,14],fill=SNOW[0],outline=(150,176,200)),d.point([(9,6),(13,6),(11,18),(11,22)],fill=(30,30,40)),d.line([11,8,16,9],fill=(238,130,40),width=2),d.line([18,18,23,11],fill=(150,104,58)),d.line([20,12,23,15],fill=(150,104,58)),d.line([4,18,0,14],fill=(104,70,42))))
V.at(snowman(),25.6,35.6)
for i,(x,y,h) in enumerate(((11.6,11.4,30),(2.8,15,26),(21.5,10.2,26),(28.6,9.6,24),(51.8,9.4,28),(38.9,50,22),(4,50,20),(55.6,39.6,20),(33.4,8.6,20))): V.at(crystal(h,seed=i+2),x,y); V.light(x,y-.6,2.4,(110,200,255),.35)
for i,(x,y,h) in enumerate(q for q in ((2.2,22.4,50),(4.4,24.2,44),(1.5,39,46),(2.4,45,40),(16.6,45.6,36),(23,44.8,34),(33.6,45.8,0),(55.5,24.2,48),(57,27,40),(45.8,34.2,40),(1.6,50,34),(6,50,30),(11,50,34),(15.6,50,30),(21,50,32),(36.4,50,32),(41.5,50,42),(24.6,13,36),(38.6,24.2,34),(1,28.4,40)) if q[2]): V.at(pine(i+1,h),x,y)
# moradores
V.at(person('james_v_woman',[(pink,(150,92,48)),(hairy,(226,112,44))],lambda d:(d.line([18,18,20,13],fill=(150,106,60)),d.rectangle([18,10,23,13],fill=(164,170,184)))),22.4,20.8)
V.at(person('james_v_man',None,lambda d:(d.line([20,8,20,24],fill=(150,106,60)),d.polygon([(19,8),(20,4),(21,8)],fill=(206,212,224)),d.rectangle([7,16,16,17],fill=(186,166,140)))),40.6,29.2)
V.at(person('james_v_woman',None,lambda d:(d.rectangle([17,18,22,22],fill=(160,112,62)),d.rectangle([17,16,21,18],fill=(96,176,84)))),10,44.2)
V.at(person('james_v_farmer',[(lambda r,g,b:(r>190)&(g>190)&(b<140),(255,214,110))],lambda d:(d.line([18,20,22,11],fill=(140,98,56)),d.arc([16,7,25,15],200,340,fill=(176,184,198),width=2))),42,45)
V.at(person('james_v_fisher',None,lambda d:(d.line([18,17,23,9],fill=(150,106,60)),d.line([23,9,25,20],fill=(230,240,246)))),46.6,19.6)
V.at(person('james_v_girl'),27,35.7); V.at(_sheet('james_merchant_2').crop((0,0,16,16)),42.6,41)
V.at(person('james_v_dog',[(lambda r,g,b:r>g+12,(190,140,92))]),33.2,37.4); V.at(person('james_v_dog',[(lambda r,g,b:r>g+12,(196,200,210))]),5.3,35)
