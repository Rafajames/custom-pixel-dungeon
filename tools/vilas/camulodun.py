"""Camulodun: cidade murada de pedra rosada, no outono."""
from pecas import *
V=Vila('Camulodun',60,58,[(178,132,50),(190,144,58),(202,156,66),(212,168,76),(222,180,90)])
PX,PY=30,24.5; random.seed(4); X0,X1,Y0,Y1=3,57,7.5,54
ORANGE=[(168,70,28),(206,100,34),(232,136,52)]; YEL=[(186,120,30),(222,160,42),(244,194,76)]; REDL=[(138,44,34),(178,62,42),(210,92,60)]; GRN=[(56,96,48),(80,126,58),(112,158,74)]
def box(x0,y0,x1,y1): return V.mask(lambda d:d.rectangle([x0*T,y0*T,x1*T,y1*T],fill=255),0,1)
V.lay(V.mask(lambda d:(d.line([(30*T,58*T),(30*T,52*T)],fill=255,width=50),d.line([(30*T,8*T),(30*T,0)],fill=255,width=50),d.line([(0,5*T),(10*T,2.5*T),(30*T,2*T)],fill=255,width=26))),V.tex([(150,110,66),(162,122,76),(174,134,86),(186,146,96)]),(128,92,54))
pav=cobble(60*T,58*T,SAND,SJ,11); V.lay(box(X0,Y0,X1,Y1),pav,SJ)
grassy=V.tex([(190,146,58),(200,156,66),(210,168,78)],5)
def lawn(*b): 
    m=V.mask(lambda d:[d.ellipse([a*T,b_*T,c*T,e*T],fill=255) for a,b_,c,e in b]); m&=box(X0,Y0,X1,Y1); V.lay(m,grassy,(156,116,52)); return m
M=lawn((3,8,27,15.5),(33.5,8,60,17),(40,10,60,20)); V.lay(V.mask(lambda d:d.rounded_rectangle([4*T,8.6*T,13.6*T,18.6*T],30,fill=255)),V.tex([(92,124,56),(102,136,62),(114,148,70),(124,160,78)]),(70,96,48)); go=None
V.lay(V.mask(lambda d:(d.line([(30*T,9*T),(30*T,20*T)],fill=255,width=64),d.line([(20*T,17.6*T),(20*T,20*T)],fill=255,width=40),d.line([(40*T,17*T),(40*T,20*T)],fill=255,width=44),d.line([(53*T,13*T),(47*T,18*T)],fill=255,width=30))),pav,SJ)
out=~box(0,Y0-2,60,Y1+1); V.tufts(500,[(160,112,40),(232,190,96),(176,90,40)],out); V.tufts(140,[(160,112,40),(232,190,96)],M)
r=rings(150,112,SAND,SJ,14); V.flat(rings(156,117,PINK,PJ,40),PX*T-156,PY*T-117); V.flat(r,PX*T-150,PY*T-112)
# canal com duas pontes
C0,C1=35.4,38.4
def canal():
    w=60*T; h=int((C1-C0)*T); im=new(w,h+10); d=ImageDraw.Draw(im); im.paste(ground(60,4,[(58,122,160),(66,134,172),(74,146,184),(84,158,196)],3).crop((0,0,w,h)),(0,8)); q=random.Random(2)
    for _ in range(150): x,y=q.randrange(w),q.randrange(16,h+6); n=q.randint(4,12); d.line([x,y,x+n,y],fill=(146,204,228))
    d.rectangle([0,0,w,7],fill=SAND[2][:3]); im.paste(bricks(w,8,SAND,SJ,11,7),(0,7)); d.line([0,0,w,0],fill=SJ); d.line([0,15,w,15],fill=(40,76,104)); d.rectangle([0,h+4,w,h+9],fill=SAND[2][:3],outline=SJ); return im
V.flat(canal(),0,C0*T-8)
def bridge(w=4):
    W=w*T+12; h=int((C1-C0)*T)+26; im=new(W,h+6); d=ImageDraw.Draw(im); im.paste(cobble(W-12,h,[sh(c,1.05) for c in SAND],SJ,9),(6,3))
    for x in (0,W-9):
        im.paste(bricks(9,h+6,GREYSTONE,GJ,8,6),(x,0)); d.rectangle([x,0,x+8,h+5],outline=INK); d.line([x+2,1,x+2,h+4],fill=(170,172,180)); [d.rectangle([x-0,y,x+8,y+8],fill=(150,152,162),outline=INK) for y in (0,h-3)]
    return im
for x in (20,40): V.put(bridge(),x*T,C1*T+12,dz=-60)
V.at(cutout(56,20,lambda d:(d.polygon([(0,3),(55,1),(47,18),(10,19)],fill=(138,88,46),outline=(52,30,16)),d.polygon([(5,5),(50,4),(45,10),(11,11)],fill=(72,44,26)),d.line([9,14,48,13],fill=(176,118,68)),d.rectangle([21,4,25,11],fill=(160,110,62)),d.rectangle([35,4,39,11],fill=(160,110,62)))),31,37.9,dz=-60)
# muralha
def wl(x0,x1,y,s,fh=40): V.put(wall_h(int((x1-x0)*T),PINK,PJ,fh=fh,walk=12,seed=s),(x0+x1)/2*T,y*T)
wl(X0,27.2,Y0,1); wl(32.8,X1,Y0,2); wl(X0,26.8,Y1+1,3); wl(33.2,X1,Y1+1,4)
for x in (X0,X1):
    a,b=(Y0-1)*T,Y1*T; V.put(wall_v(int(b-a),PINK,PJ,18),x*T,b,dz=-900);
    pass
flag=(176,44,46)
def banner(): return cutout(13,30,lambda d:(d.polygon([(0,2),(12,2),(12,29),(6,23),(0,29)],fill=flag,outline=(96,22,28)),d.rectangle([0,0,12,2],fill=(222,178,64)),d.polygon([(6,8),(9,13),(6,18),(3,13)],fill=(236,196,84))))
def torch(): return cutout(7,16,lambda d:(d.rectangle([2,7,4,15],fill=(84,56,36)),d.polygon([(0,7),(1,2),(3,4),(4,0),(6,7)],fill=(240,120,36)),d.polygon([(2,7),(3,3),(5,7)],fill=(255,220,120))))
TW=[(X0,Y0),(X1,Y0),(X0,Y1+.8),(X1,Y1+.8),(X0,21),(X1,21),(X0,C1+8),(X1,C1+8)]
for i,(x,y) in enumerate(TW): V.at(tower(21,60,PINK,PJ,seed=i+1),x,y+.6)
for y,g in ((Y0,0),(Y1+1,1)):
    for s in (-1,1): V.at(tower(25,86,PINK,PJ,seed=5+s),30+s*3.9,y+.9); V.at(torch(),30+s*3.9,y-.6,dz=40,shadow=False); V.light(30+s*3.9,y-1,2.6,k=.3); V.at(banner(),30+s*3.9,y-2.2,dz=40,shadow=False); V.at(banner(),30+s*8,y-.5,dz=20,shadow=False)
    def gate():
        w,h=78,70; im=new(w,h); im.paste(bricks(w,h,PINK,PJ,10,7,8),(0,0)); d=ImageDraw.Draw(im); c=w//2; a=np.array(im); m=Image.new('L',im.size,0); md=ImageDraw.Draw(m); md.pieslice([c-22,16,c+21,60],180,360,fill=255); md.rectangle([c-22,38,c+21,h],fill=255); a[np.array(m)>0]=0; im=Image.fromarray(a,'RGBA'); d=ImageDraw.Draw(im); d.arc([c-24,14,c+23,62],180,360,fill=GREYSTONE[2][:3],width=3); [d.line([x,18,x,34],fill=(62,60,72),width=2) for x in range(c-16,c+18,7)]; d.line([c-20,28,c+19,28],fill=(62,60,72)); im.alpha_composite(battlement(w,PINK,8,8,6),(0,0)); return im
    V.at(gate(),30,y+.1,dz=-4)
V.put(stairs(70,7,SAND),30*T,4.6*T,dz=-90)
V.at(cutout(56,34,lambda d:(d.rectangle([0,0,55,33],fill=(136,92,50),outline=(52,32,18)),[d.line([1,y,54,y],fill=(92,60,32)) for y in range(5,33,6)],d.line([2,0,2,33],fill=(190,190,200)),d.line([53,0,53,33],fill=(190,190,200)))),30,57.3,dz=-40)
V.lay(V.mask(lambda d:(d.rectangle([2*T,55.4*T,28*T,56.3*T],fill=255),d.rectangle([32*T,55.4*T,58*T,56.3*T],fill=255)),.1,3),V.tex([(58,122,140),(70,136,152),(82,150,164)]),(96,84,48))
# quartel
def barracks():
    w=11*T; im=new(w+40,142); H=142; im.paste(bricks(w,80,PINK,PJ,11,7,3),(20,H-80)); im.paste((150,106,104,255),(20,H-116,20+w,H-80)); d=ImageDraw.Draw(im); d.rectangle([30,H-110,w+10,H-88],fill=(112,80,82),outline=INK); d.rectangle([20,H-116,w+20,H],outline=INK); im.alpha_composite(battlement(w,PINK,8,9,7),(20,H-126)); im.alpha_composite(battlement(w,PINK,8,9,7),(20,H-88)); d=ImageDraw.Draw(im); t=tower(17,84,PINK,PJ,seed=8); [im.alpha_composite(t,(x,H-t.height)) for x in (0,w+40-t.width)]; d=ImageDraw.Draw(im); c=im.width//2
    doorway(d,c,H-1,15,30,(112,68,36),True); d.polygon([(c-9,H-76),(c+9,H-76),(c+9,H-66),(c,H-54),(c-9,H-66)],fill=(150,158,176),outline=INK); d.line([c,H-75,c,H-56],fill=(196,48,50),width=3); d.line([c-8,H-69,c+8,H-69],fill=(196,48,50),width=3)
    for x in (c-46,c+38): window(d,x,H-34,8,12)
    return im
V.at(barracks(),20,18); V.at(banner(),15.9,15.8,dz=40,shadow=False); V.at(banner(),24.1,15.8,dz=40,shadow=False)
V.at(cutout(40,30,lambda d:([d.line([x,2+(x%3),x+2,29],fill=(150,106,60),width=2) for x in range(4,36,7)],[d.polygon([(x-2,5),(x,0),(x+2,5)],fill=(200,206,220),outline=(90,94,110)) for x in range(4,36,7)],d.rectangle([0,16,39,19],fill=(112,74,40),outline=(50,32,18)))),14.6,19)
dummy=cutout(20,28,lambda d:(d.line([10,12,10,27],fill=(112,76,42),width=2),d.ellipse([5,8,14,20],fill=(206,170,98),outline=(104,76,36)),d.ellipse([6,0,13,8],fill=(216,182,112),outline=(104,76,36)),d.line([1,11,18,11],fill=(150,106,60),width=2),d.ellipse([8,12,11,15],fill=(196,48,50))))
V.at(dummy,26.1,18); V.at(dummy,27.6,17.4)
# biblioteca
def library():
    w=11*T; W=w+8; H=200; im=new(W,H); ST=WHITE; fh=84; im.paste(bricks(w,fh,[(214,206,192),(204,196,182),(222,214,200),(210,202,188)],(160,148,134),12,7,4),(4,H-fh)); c=W//2
    roof(im,[(8,H-fh-34),(W-9,H-fh-34),(W-1,H-fh),(0,H-fh)],COPPER,'tabua',.95); d=ImageDraw.Draw(im); d.polygon([(8,H-fh-34),(W-9,H-fh-34),(W-1,H-fh),(0,H-fh)],outline=(36,72,62)); d.rectangle([0,H-fh-2,W-1,H-fh+3],fill=ST[2][:3],outline=INK)
    d.rectangle([c-36,H-fh-58,c+35,H-fh-24],fill=(210,202,188),outline=INK); [window(d,x,H-fh-50,8,16) for x in range(c-29,c+26,14)]; d.rectangle([c-39,H-fh-61,c+38,H-fh-56],fill=ST[2][:3],outline=INK)
    b=new(78,46); roof(b,[(39+38*math.cos(a),45+44*math.sin(a)) for a in np.linspace(math.pi,2*math.pi,24)],COPPER,'tabua',1.05); a=np.array(b); xx=np.arange(78); a[...,:3]=np.clip(a[...,:3]*(1.15-.5*(xx/78)**1.4)[None,:,None],0,255); b=Image.fromarray(a,'RGBA'); im.alpha_composite(b,(c-39,H-fh-104)); d=ImageDraw.Draw(im); d.arc([c-39,H-fh-104,c+38,H-fh-16],180,360,fill=(36,72,62)); d.rectangle([c-4,H-fh-112,c+3,H-fh-102],fill=ST[2][:3],outline=INK); d.line([c,H-fh-116,c,H-fh-112],fill=(222,178,64),width=2)
    d.polygon([(c-46,H-62),(c,H-88),(c+45,H-62)],fill=ST[2][:3],outline=INK); d.polygon([(c-34,H-65),(c,H-83),(c+33,H-65)],fill=ST[0][:3],outline=WJ); d.ellipse([c-6,H-79,c+5,H-65],fill=GREYSTONE[2][:3],outline=INK); d.point([(c-3,H-75),(c+2,H-75)],fill=INK); d.point((c,H-73),fill=(222,178,64)); d.rectangle([c-46,H-62,c+45,H-57],fill=ST[2][:3],outline=INK)
    d.rectangle([c-40,H-57,c+39,H-6],fill=(150,138,130)); doorway(d,c,H-7,11,34,(112,68,36))
    for x in (c-42,c-24,c+16,c+34): d.rectangle([x,H-57,x+8,H-7],fill=ST[2][:3],outline=INK); d.line([x+2,H-55,x+2,H-8],fill=(244,242,246)); d.line([x+6,H-55,x+6,H-8],fill=WJ); d.rectangle([x-1,H-11,x+9,H-7],fill=ST[0][:3],outline=INK)
    d.rectangle([c-48,H-7,c+47,H-4],fill=ST[2][:3],outline=INK); d.rectangle([c-52,H-4,c+51,H-1],fill=ST[0][:3],outline=INK)
    q=random.Random(5)
    for x in (10,28,W-44,W-26):
        d.pieslice([x-1,H-66,x+16,H-48],180,360,fill=INK); d.rectangle([x-1,H-57,x+16,H-20],fill=INK); d.pieslice([x+1,H-64,x+14,H-50],180,360,fill=LIT[1]); d.rectangle([x+1,H-57,x+14,H-22],fill=LIT[0])
        for y in (H-44,H-34,H-24): d.line([x+1,y+1,x+14,y+1],fill=(84,52,24)); [d.line([i,y-q.randint(4,6),i,y],fill=q.choice([(150,44,44),(44,84,140),(64,120,70),(120,70,140)])) for i in range(x+2,x+14,2)]
    return im
V.at(library(),41,18); V.light(41,17,5,k=.22)
# canto antigo
V.at(leafball(118,92,GRN,7,(98,72,46),30,16),8.3,16); V.at(cutout(60,16,lambda d:[d.line([i,0,i+(-1)**i,4+i*7%11],fill=(96,138,66)) for i in range(2,58,3)]),8.3,13,dz=70,shadow=False)
V.at(wall_h(52,SAND,SJ,fh=12,walk=4,seed=3),12.6,19.4)
# torre do subsolo
def deep(): 
    im=new(96,110); im.alpha_composite(tower(30,78,PINK,PJ,seed=3,slit=False),(15,0)); d=ImageDraw.Draw(im); c=48; y=im.height-6; d.pieslice([c-17,y-48,c+16,y-14],180,360,fill=(20,18,26),outline=GREYSTONE[2][:3],width=3); d.rectangle([c-15,y-31,c+14,y],fill=(20,18,26)); im.alpha_composite(stairs(34,5,SAND,up=False,dark=.0),(c-17,y-26)); return im
V.at(deep(),52.6,14.4)
# portal, fonte, quadro
V.at(portal().crop((0,0,32,34)),PX,18.7); V.light(PX,18,5,(170,90,255),.35); V.at(board(),33.8,19.6); V.at(fountain(40),PX,27.4)
for x,y in ((24.2,23.4),(35.8,23.4),(24.2,29.2),(35.8,29.2)): V.at(statue('rei',WHITE),x,y)
# casas
def flowers(im,y,n=3):
    d=ImageDraw.Draw(im); q=random.Random(im.width+y)
    for i in range(n): x=int(im.width*(i+.5)/n)-8; d.rectangle([x,y,x+15,y+3],fill=(120,80,44),outline=(56,36,20)); [d.rectangle([x+j,y-2,x+j+1,y-1],fill=q.choice([(214,56,60),(240,150,60),(86,140,64),(244,212,90)])) for j in range(1,15,2)]
    return im
def tall(c,p,s): im=house(5,6,'h','liso',[c],p,floors=3,fh=28,chim=.7 if s%2 else .2,seed=s,foot=SAND); return flowers(flowers(im,im.height-38),im.height-66)
V.at(tall((226,214,188),CLAY,31),6.9,30.6); V.at(tall((222,176,110),CLAY,32),12.3,29.8); V.at(tall((134,168,120),CLAY,33),48.2,29.8); V.at(tall((208,110,78),CLAY,34),53.6,30.6)
def bakery():
    im=house(7,6,'h','taipa',pal=WOODR,chim=0,dorm=1,seed=35); o=new(im.width+38,im.height+30); o.alpha_composite(im,(38,30)); H=o.height; b=bricks(34,54,CLAY,(104,48,30),8,5,4); d=ImageDraw.Draw(o); o.paste(bricks(15,104,CLAY,(104,48,30),7,5,6),(13,H-142)); d.rectangle([13,H-142,28,H-40],outline=INK); d.rectangle([11,H-144,30,H-139],fill=(206,120,82),outline=INK); m=Image.new('L',b.size,0); ImageDraw.Draw(m).rounded_rectangle([0,0,33,70],14,fill=255); o.paste(b,(4,H-54),m); d.pieslice([10,H-32,31,H-6],180,360,fill=(44,24,20),outline=(226,160,110)); d.rectangle([11,H-20,30,H-10],fill=(44,24,20)); d.polygon([(13,H-10),(16,H-20),(20,H-25),(24,H-18),(28,H-10)],fill=(244,150,50)); d.polygon([(17,H-10),(20,H-18),(24,H-10)],fill=(255,226,130)); return o
V.at(bakery(),18.8,30); V.light(15.9,29.4,2.8,k=.35); V.at(awning(48,(206,92,48),h=12),21.3,28.9,dz=40,shadow=False); V.at(crate([(222,170,90),(206,146,70)]),22,30.5); V.at(woodpile(24),15.6,31.2)
def clock():
    w,h=62,150; im=new(w+70,h+30); x0=8; H=im.height; im.paste(bricks(w,h-14,SAND,SJ,10,6,7),(x0,H-h+14)); a=np.array(im); q=random.Random(3); X=x0
    while X<x0+w: n=q.randint(5,10); k=q.randint(0,20); a[:H-h+14+k,X:X+n]=0; X+=n
    im=Image.fromarray(a,'RGBA'); d=ImageDraw.Draw(im); d.line([x0,H-h+24,x0,H],fill=INK); d.line([x0+w-1,H-h+30,x0+w-1,H],fill=INK); c=x0+w//2; y=H-104; d.ellipse([c-20,y-20,c+19,y+19],fill=(112,82,48),outline=INK); d.ellipse([c-16,y-16,c+15,y+15],fill=(244,238,220),outline=(80,58,34)); [d.rectangle([c+13*math.cos(t)-1,y+13*math.sin(t)-1,c+13*math.cos(t),y+13*math.sin(t)],fill=(80,58,34)) for t in np.arange(0,6.28,math.pi/6)]; d.line([c,y,c,y-11],fill=INK,width=2); d.line([c,y,c+8,y+3],fill=INK,width=2); d.rectangle([x0-2,H-76,x0+w+1,H-71],fill=SAND[2][:3],outline=INK); doorway(d,c,H-1,9,24,(112,68,36),True); window(d,c-22,H-56,8,12); window(d,c+13,H-56,8,12)
    wd,wl_=(158,110,60),(64,42,22)
    for x in (0,x0+w-14,x0+w+12): d.rectangle([x,H-136 if x else H-112,x+3,H-1],fill=wd,outline=wl_)
    for yy in (H-36,H-72,H-108): d.rectangle([x0+w-16,yy,x0+w+18,yy+4],fill=(182,132,76),outline=wl_)
    for yy in (H-36,H-72): d.line([x0+w-12,yy,x0+w+12,yy-32],fill=wd,width=2)
    d.rectangle([0,H-40,12,H-37],fill=(182,132,76),outline=wl_); d.rectangle([0,H-80,12,H-77],fill=(182,132,76),outline=wl_)
    b=x0+w+2; d.rectangle([b-2,H-170,b+3,H-108],fill=wd,outline=wl_); d.line([b-22,H-158,b+50,H-176],fill=wl_,width=6); d.line([b-22,H-158,b+50,H-176],fill=wd,width=4); d.line([b,H-150,b+30,H-170],fill=wd,width=2); d.line([b+48,H-174,b+48,H-132],fill=(214,200,170)); d.rectangle([b+39,H-132,b+56,H-120],fill=SAND[2][:3],outline=INK); return im
V.at(clock(),42.4,31); 
blk=cutout(40,26,lambda d:[(d.rectangle([x,y,x+13,y+10],fill=SAND[2][:3],outline=INK),d.line([x+1,y+1,x+12,y+1],fill=(236,226,202))) for x,y in ((6,4),(20,4),(0,15),(13,15),(26,15))]); V.at(blk,46,32.5); V.at(cart([(206,190,160),(180,164,136)]),37.2,31.8)
V.at(stall((206,70,52),[(210,60,50),(244,190,70),(120,170,70)]),26.4,34.4); V.at(stall((232,140,52),[(90,120,190),(180,70,130),(240,220,180)]),30,34.6); V.at(stall((58,142,140),[(222,120,50),(206,60,54),(150,110,70)]),33.6,34.4)
jar=cutout(11,15,lambda d:(d.ellipse([0,4,10,14],fill=(190,98,58),outline=(92,42,26)),d.rectangle([3,1,7,5],fill=(206,112,68),outline=(92,42,26)),d.line([2,7,2,11],fill=(230,150,104)))); V.at(jar,35.6,34.6); V.at(jar,28.1,34.7)
# mansão com jardim
def mansion():
    im=house(10,7,'h','liso',[(226,176,170)],CLAY,floors=2,fh=36,chim=.82,dorm=2,seed=36,foot=WHITE,winh=12,doorc=(150,96,46),arch=True); H=im.height; c=im.width//2+8; d=ImageDraw.Draw(im)
    d.rectangle([4,H-40,im.width-5,H-37],fill=WHITE[2][:3],outline=(150,112,110)); [d.rectangle([x,H-72,x+4,H-6],fill=WHITE[2][:3],outline=(150,112,110)) for x in (4,im.width-9)]
    d.rectangle([c-30,H-42,c+29,H-36],fill=WHITE[2][:3],outline=INK); [d.rectangle([x,H-36,x+4,H-1],fill=WHITE[2][:3],outline=INK) for x in (c-28,c+23)]; d.rectangle([c-30,H-54,c+29,H-52],fill=WHITE[2][:3],outline=INK); [d.line([x,H-52,x,H-42],fill=WHITE[2][:3],width=2) for x in range(c-28,c+29,6)]; return im
V.at(mansion(),11,48.6); V.light(11,47,4,k=.2)
V.lay(V.mask(lambda d:d.rounded_rectangle([4.5*T,48.2*T,19*T,51*T],10,fill=255),.15,4),V.tex([(92,132,58),(104,146,66),(118,160,76)]),(70,100,48)); 
hedge=lambda w:(lambda im:(im.paste(leafball(w,20,GRN,w,th=0).crop((0,0,w,20)),(0,0)),im)[1])(new(w,20))
def hed(w,h=15):
    im=new(w,h); d=ImageDraw.Draw(im); q=random.Random(w); d.rounded_rectangle([0,0,w-1,h-1],4,fill=GRN[0],outline=(30,58,30)); [d.ellipse([x,y,x+4,y+3],fill=q.choice(GRN[1:])) for x in range(2,w-6,4) for y in range(1,h-6,3)]; [d.rectangle([x,y,x+1,y+1],fill=(224,70,90)) for x,y in ((q.randrange(3,w-4),q.randrange(2,h-5)) for _ in range(w//9))]; return im
V.at(hed(60),6.6,51); V.at(hed(46),17.2,45); V.at(hed(30),18.6,51.2); V.at(hed(44),17.2,42)
gg=cutout(44,36,lambda d:(d.rectangle([0,4,6,35],fill=WHITE[2][:3],outline=INK),d.rectangle([37,4,43,35],fill=WHITE[2][:3],outline=INK),d.ellipse([0,0,6,5],fill=(222,178,64),outline=INK),d.ellipse([37,0,43,5],fill=(222,178,64),outline=INK),[d.line([x,8+abs(22-x)//3,x,34],fill=(226,180,66)) for x in range(9,36,4)],d.line([7,18,36,18],fill=(226,180,66)),d.line([7,30,36,30],fill=(226,180,66)),d.arc([8,6,35,28],180,360,fill=(246,208,98)))); V.at(gg,18.4,47.4)
# taverna e loja
tv=house(10,7,'h','taipa',pal=CLAY,floors=2,fh=27,chim=.3,dorm=2,seed=37); V.at(tv,40,49.2); V.light(40,48.6,5,k=.25); V.at(awall_sign(),34.3,47.8,dz=60,shadow=False)
V.at(bench_table(),36.6,51.2); V.at(bench_table(),41.6,51.3); [V.at(barrel(),x,y) for x,y in ((45.9,49.2),(46.5,49.8),(45.4,49.9))]
def shop():
    im=house(8,6,'h','liso',[(214,200,178)],VIOLET,chim=.76,dorm=2,seed=38,wins=False,doorx=6,doorc=(108,66,128),arch=True); d=ImageDraw.Draw(im); H=im.height; d.rectangle([14,H-27,84,H-6],fill=(84,54,34),outline=INK); d.rectangle([17,H-24,81,H-9],fill=(92,110,140)); d.polygon([(20,H-9),(32,H-24),(40,H-24),(28,H-9)],fill=(130,150,178))
    for i,x in enumerate(range(20,78,9)): c=((220,60,70),(90,200,230),(240,200,80),(120,210,110))[i%4]; d.ellipse([x,H-17,x+6,H-10],fill=c,outline=INK); d.rectangle([x+2,H-20,x+4,H-17],fill=(226,232,240))
    return im
V.at(shop(),51.5,48.6); V.light(51.5,47.6,4.4,(200,170,255),.25); V.at(crystal(18,((110,60,170),(170,120,230),(230,206,255))),55.1,49.6); V.at(barrel(),47,48.7)
V.at(lantern(),27.2,33.6) ; [V.at(lantern(),x,y) for x,y in ((24.4,41.4),(35.6,41.4),(24.4,47.6),(35.2,45.6))]
# árvores de fora e de dentro
for i,(x,y,w,c) in enumerate(((2,3,60,ORANGE),(7.5,1.9,46,YEL),(13.4,4.2,58,REDL),(20,3.4,44,YEL),(24.5,2.2,0,YEL),(37.5,3.4,50,ORANGE),(44,2.6,56,YEL),(49.6,4,48,REDL),(55,3.2,58,ORANGE),(.9,14,46,YEL),(.8,27,44,REDL),(59.2,15,46,ORANGE),(59.2,28,44,YEL),(.9,44,48,ORANGE),(59.2,44,46,REDL),(2,57.7,46,YEL),(8,58,40,REDL),(15,57.9,46,ORANGE),(22.6,58,38,YEL),(37.5,58,42,REDL),(44,57.8,46,YEL),(51,58,42,ORANGE),(57.6,57.7,46,REDL),(33.9,13.4,40,ORANGE),(25.9,12.4,38,YEL),(48.8,20.4,44,REDL),(55,20.6,40,YEL),(5,39.9,0,GRN))): 
    if w: V.at(leafball(w,int(w*.84),c,i+2,th=14),x,y)
# moradores
V.at(person('james_v_smith',[(leather,(150,160,182))],lambda d:(d.polygon([(6,16),(9,16),(9,24),(5,24)],fill=(190,44,48)),d.line([9,22,14,22],fill=(70,76,92)))),22.6,19.5)
V.at(person('james_v_woman',None,lambda d:([d.rectangle([17,18-i*2,22,19-i*2],fill=c) for i,c in enumerate(((150,44,44),(44,84,140),(64,120,70)))],d.point([(13,16),(16,16)],fill=(230,236,244)))),37,19.4)
V.at(person('james_v_baker',[(lambda r,g,b:(r>180)&(g<90),(190,40,52))],lambda d:(d.rectangle([9,7,13,9],fill=(240,206,90)),d.polygon([(17,15),(22,13),(21,19)],fill=(232,206,150),outline=(150,60,60)))),13.2,50.4)
V.at(person('james_v_farmer',None,lambda d:(d.rectangle([10,19,15,23],fill=(222,210,184)),[d.rectangle([x,17,x+2,20],fill=(226,182,86),outline=(110,76,30)) for x in (4,19)])),33.8,50.2)
V.at(person('james_v_man',None,lambda d:(d.rectangle([10,18,15,21],fill=(168,176,192)),d.line([20,6,20,24],fill=(150,106,60)),d.polygon([(19,7),(20,2),(21,7)],fill=(206,212,224)))),26.6,22.4)
V.at(person('james_v_elder',[(blue,(104,130,92)),(white,(206,214,196))],lambda d:(d.line([20,8,20,24],fill=(112,80,48)),d.line([20,8,22,6],fill=(112,80,48)),d.point([(10,11),(13,10),(9,13)],fill=(92,140,64)))),10.6,18)
V.at(person('james_v_boy',None,lambda d:d.line([17,19,22,14],fill=(190,146,90),width=2)),25.6,31.6); V.at(person('james_v_girl',None,lambda d:d.point((20,14),fill=(120,120,130))),34.4,27); V.at(_sheet('james_merchant_2').crop((0,0,16,16)),51,50.4)
