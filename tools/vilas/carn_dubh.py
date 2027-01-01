"""Carn Dubh: vila do cemitério nas ruínas da prisão (arte do James em /mnt/project-files/vilas-novas/artes)."""
import sys; from pecas import *; MOSS=[(58,76,42),(68,86,48),(52,68,38)]
V=Vila('CarnDubh',58,50,[(38,46,40),(43,52,44),(48,58,47),(54,65,51),(61,73,56)])
random.seed(5); PX,PY=28.5,26.5
def go(d,*p,w=2.2):
    p=[(a*T,b*T) for a,b in p]; d.line(p,fill=255,width=int(w*T),joint='curve')
    for a,b in p: d.ellipse([a-w*T/2,b-w*T/2,a+w*T/2,b+w*T/2],fill=255)
def paths(d):
    d.ellipse([(PX-9)*T,(PY-6.2)*T,(PX+9)*T,(PY+6.6)*T],fill=255)
    go(d,(PX,PY),(28.5,40),(28.5,51),w=3); go(d,(20,25),(14,20.5),(6,13),w=2); go(d,(20,27),(8,28.5)); go(d,(21,31),(13,35),(10,42)); go(d,(28,36),(21,41.5),(14,42.5)); go(d,(29,40),(37,42),(48,43.5),(53,45))
    go(d,(36,28),(41,33.3),(50.5,36)); go(d,(36,24),(40,20),(40,17),w=2); go(d,(40,20.5),(50,25)); go(d,(25,21),(24,14),w=1.6); go(d,(40,17),(44,11),(50,10),w=1.6)
P=V.mask(paths); V.lay(P,V.tex([(58,49,43),(66,56,48),(74,63,53),(82,70,59),(91,79,66)]),(36,32,30),(48,40,36))
V.tufts(900,[(64,84,50),(74,96,56),(52,70,46)],~P)
# praça
r=rings(132,92,BLACKSTONE,BJ,13); V.flat(r.resize((276,194),0).convert('L').convert('RGBA') if 0 else rings(138,98,[sh(c,.72) for c in BLACKSTONE],INK+(255,),60),PX*T-138,PY*T-92); V.flat(r,PX*T-132,PY*T-94)
# muralha quebrada da prisão
def wl(x0,x1,y,b,s,fh=44): V.put(wall_h(int((x1-x0)*T),BLACKSTONE,BJ,fh=fh,broken=b,moss=MOSS,seed=s),(x0+x1)/2*T,y*T)
wl(0,11,6.5,26,2); wl(11,30,6.5,24,3); V.at(tower(25,78,BLACKSTONE,BJ,moss=MOSS),11.5,7.3); V.at(tower(25,80,BLACKSTONE,BJ,broken=True,moss=MOSS,seed=4),30,7.3)
for x in (16.5,24): 
    g=cutout(22,26,lambda d:(d.pieslice([0,0,21,24],180,360,fill=(20,22,32),outline=INK),d.rectangle([0,12,21,25],fill=(20,22,32)),[d.line([i,1,i,25],fill=(92,94,106)) for i in (5,10,15)],d.line([0,13,21,13],fill=(92,94,106)))); V.at(g,x,5.9,dz=20,shadow=False)
def chain(h): return cutout(5,h,lambda d:[d.ellipse([1,y,3,y+4],outline=(128,126,128)) for y in range(0,h-3,4)])
V.at(chain(22),20,6,dz=20,shadow=False); V.at(chain(16),21,5.6,dz=20,shadow=False)
for (y0,y1,s) in ((6,40,3),):
    V.put(wall_v(int((y1-y0)*T),BLACKSTONE,BJ,broken=True,seed=s),7,y1*T,dz=-900); V.put(wall_v(int((43-23)*T),BLACKSTONE,BJ,broken=True,seed=8),57.5*T,43*T,dz=-900)
wl(0,25.6,48,18,6,30); wl(31.4,58,48,18,7,30)
V.at(stairs(56,17,BLACKSTONE),5,12.9); V.put(stairs(60,10,BLACKSTONE,up=False,dark=.75),53.5*T,47.9*T,dz=30)
# portão do sul
for s in (-1,1):
    V.at(pillar(BLACKSTONE,58),28.5+s*2.95,48.3)
    g=new(20,50); d=ImageDraw.Draw(g)
    for i in range(0,20,4): y=(i if s<0 else 19-i)//2; d.line([i,y+3,i,49-(19-i if s<0 else i)//3],fill=(104,106,120)); d.line([i+1,y+4,i+1,48-(19-i if s<0 else i)//3],fill=(48,50,60)); d.point((i,y+1),fill=(150,152,164))
    d.line([0,12,19,12],fill=(104,106,120),width=2); d.line([0,36,19,36],fill=(104,106,120),width=2); V.at(g,28.5+s*2.1,48.6)
# cemitério
CX0,CX1,CY0,CY1=32.5,57.3,4.2,19.2
for y in (CY0,CY1):
    for a,b in (((CX0,CX1),) if y==CY0 else ((CX0,38.4),(41.8,CX1))): V.put(iron_h(int((b-a)*T)),(a+b)/2*T,y*T+(4 if y==CY1 else 0))
    for x in np.arange(CX0,CX1+.1,(CX1-CX0)/5): 
        if not(y==CY1 and 38<x<42): V.at(pillar(BLACKSTONE,30),x,y+.3)
for x in (38.3,41.9): V.at(pillar(BLACKSTONE,42),x,CY1+.4)
for x in (CX0,CX1):
    im=new(4,int((CY1-CY0)*T)); d=ImageDraw.Draw(im); d.rectangle([1,0,2,im.height],fill=(92,94,108))
    for y in range(0,im.height,5): d.line([0,y,3,y],fill=(44,46,56))
    V.put(im,x*T,CY1*T,dz=-200)
def mausoleum():
    im=house(5,4,'v','pedra',GREYSTONE,pal=[(66,92,78),(74,102,86),(58,82,70),(84,114,96)],fh=34,chim=0,door=False,wins=False,lit=DARKW); d=ImageDraw.Draw(im); H=im.height; c=im.width//2
    d.pieslice([c-10,H-32,c+9,H-12],180,360,fill=(18,16,24),outline=INK); d.rectangle([c-10,H-22,c+9,H],fill=(18,16,24)); 
    for x in (8,20,im.width-25,im.width-13): d.rectangle([x,H-34,x+5,H-1],fill=GREYSTONE[2][:3],outline=GJ); d.line([x+1,H-33,x+1,H-2],fill=(170,172,180))
    d.line([c,0,c,8],fill=(160,162,172),width=2); d.line([c-4,3,c+4,3],fill=(160,162,172)); return im
V.at(mausoleum(),52.6,9.6); V.at(statue('anjo',GREYSTONE),47.3,9.6); V.at(statue('anjo',GREYSTONE),35,8)
G=[(37.3,8),(39.3,7.6),(41.5,8.2),(43.6,7.5),(34.6,12),(36.6,12.3),(38.6,12),(46,13),(48.5,12.6),(54.6,13),(56,12.2),(34.4,15.8),(36.4,16),(45.3,16.6),(47.4,16.8),(51.5,16.4),(53.6,16.8),(55.6,16.2),(50.6,13.2),(38,15.6)]
for i,(x,y) in enumerate(G):
    V.at(grave([0,2,0,1,3][i%5],GREYSTONE if i%3 else BLACKSTONE),x,y)
    if i%2==0: V.flat(cutout(18,22,lambda d:d.rounded_rectangle([0,0,17,20],4,fill=(66,55,44),outline=(40,36,32))),x*T-9,y*T+2)
for x,y in ((42.4,12.3),(49.4,18.3)): V.flat(openpit(),x*T-10,y*T-26)
V.flat(openpit(),51*T,11.2*T)
for i,(x,y) in enumerate(((46,10),(48.6,10),(50.3,9.9),(55.2,9.9),(43,9.2),(37,16.2),(54.7,17.3),(23.3,15),(28,15.2),(21.8,14.4),(29.3,14),(25.6,15.8))): V.at(candle(2+i%2,i),x,y); V.light(x,y-.4,2.4)
tall=cutout(16,11,lambda d:[d.line([x,10,x+(-1)**x*2,2+x*5%5],fill=((74,98,50),(92,120,58),(58,80,44))[x%3]) for x in range(0,16,2)])
for x in np.arange(33.2,57,.9): 
    if not 37.6<x<42.6: V.at(tall,x,CY1-.15,shadow=False)
for x in np.arange(33.2,57,1.7): V.at(tall,x,5.2,shadow=False)
# cairn
def cairn():
    im=new(112,104); q=random.Random(4)
    d=ImageDraw.Draw(im)
    for j in range(13):
        y=102-j*7.4; w=54*(1-(j/13.6)**1.15)
        for x in np.arange(-w,w+.1,11): c=sh(q.choice(BLACKSTONE),q.uniform(.85,1.12)*(1.08-.3*(x+54)/108)); X=56+x+q.uniform(-2,2); d.ellipse([X-8,y-8,X+8,y+4-3],fill=c,outline=INK); d.arc([X-6,y-7,X+6,y+2],200,290,fill=sh(c,1.35)[:3])
    return im
V.at(cairn(),25.6,15)
# capela
def chapel():
    w,h=8,10; im=house(w,h,'v','pedra',BLACKSTONE,SLATE,fh=44,chim=0,door=False,wins=False,moss=.07,seed=3); H=im.height; W=im.width; o=new(W,H+34); o.alpha_composite(im,(0,34)); d=ImageDraw.Draw(o); H+=34; c=W//2
    b=bricks(38,92,BLACKSTONE,BJ,seed=9); by=34; o.paste(b,(c-19,by)); d.rectangle([c-19,by,c+18,by+92],outline=INK)
    d.pieslice([c-11,by+8,c+10,by+32],180,360,fill=(22,20,30),outline=(104,106,114)); d.rectangle([c-11,by+20,c+10,by+40],fill=(22,20,30)); d.polygon([(c-8,by+36),(c-5,by+20),(c-2,by+17),(c+2,by+17),(c+5,by+20),(c+8,by+36)],fill=(218,170,62),outline=(104,72,24)); d.line([c-4,by+21,c-5,by+33],fill=(255,232,150)); d.rectangle([c-1,by+37,c+1,by+39],fill=(150,106,40)); d.rectangle([c-21,by+41,c+20,by+44],fill=(104,106,114),outline=INK)
    roof(o,[(c-23,by+2),(c,by-28),(c+23,by+2)],SLATE,'telha',1.0,None,4); d=ImageDraw.Draw(o); d.line([(c-23,by+2),(c,by-28),(c+23,by+2),(c-23,by+2)],fill=INK); d.line([c,by-34,c,by-27],fill=(170,172,182),width=2); d.line([c-4,by-31,c+5,by-31],fill=(170,172,182),width=2)
    ry=by+68; d.ellipse([c-15,ry-15,c+14,ry+14],fill=(104,106,114),outline=INK); cols=[(206,62,70),(240,176,62),(74,140,206),(96,180,104),(160,84,180),(240,214,110)]
    for i in range(12): d.pieslice([c-12,ry-12,c+11,ry+11],i*30,i*30+30,fill=cols[i%6],outline=(50,40,46))
    d.ellipse([c-5,ry-5,c+4,ry+4],fill=(255,232,150),outline=(50,40,46))
    d.pieslice([c-17,H-46,c+16,H-14],180,360,fill=(104,106,114),outline=INK); d.rectangle([c-17,H-30,c+16,H],fill=(104,106,114)); d.pieslice([c-12,H-41,c+11,H-17],180,360,fill=(250,196,96)); d.rectangle([c-12,H-29,c+11,H],fill=(250,196,96)); d.rectangle([c-4,H-36,c+3,H],fill=(255,232,160))
    for s,x0 in ((-1,c-12),(1,c+6)): d.rectangle([x0,H-30,x0+5,H],fill=(112,70,36),outline=(44,28,16))
    for x in (14,34,W-42,W-22):
        d.pieslice([x-1,H-37,x+8,H-25],180,360,fill=INK); d.rectangle([x-1,H-31,x+8,H-11],fill=INK)
        for j in range(5): d.rectangle([x,H-32+j*4,x+3,H-29+j*4],fill=cols[(j+x)%6]); d.rectangle([x+4,H-32+j*4,x+7,H-29+j*4],fill=cols[(j*2+x+1)%6])
    for x in (4,26,W-31,W-9): d.rectangle([x,H-44,x+4,H-1],fill=(96,98,106),outline=INK); d.polygon([(x,H-44),(x+2,H-50),(x+4,H-44)],fill=(104,106,114),outline=INK)
    return o
V.at(chapel(),13.5,20); V.light(13.5,19.5,5,(255,180,80),.45); V.light(13.5,13.5,2.6,(240,180,120),.25)
V.at(candle(3,3),11.6,20.7); V.at(candle(3,4),15.5,20.7)
# casas
V.at(forge(7,7,BLACKSTONE,WOODR,moss=.05),5,29); V.light(5,27.6,6,(255,140,50),.55); V.at(anvil(),7.1,29.1); V.at(cart(),3,31.3); V.at(barrel(),9.4,29); V.at(barrel(),9.9,29.6)
V.at(house(6,6,'h','liso',[(176,164,142)],SLATE,moss=.1,chim=.2,seed=5),15.5,32); V.light(15.5,31.5,3.6); V.at(woodpile(30),12.9,32.5); V.at(clothes(50),11.2,34.4); V.at(plot(56,2),16.2,34.4)
def jail():
    w,h=86,118; im=new(w+8,h+14); im.paste(bricks(w,h,BLACKSTONE,BJ,11,7,8,MOSS),(4,14)); d=ImageDraw.Draw(im); d.rectangle([4,14,w+3,im.height-1],outline=INK); d.rectangle([0,8,w+7,40],fill=(86,88,96),outline=INK); d.rectangle([7,15,w,33],fill=(44,45,52),outline=INK); im.alpha_composite(battlement(w+8,BLACKSTONE,9,10,7),(0,0)); im.alpha_composite(battlement(w+8,BLACKSTONE,9,10,7),(0,30)); d=ImageDraw.Draw(im); H=im.height
    for x in (18,60): d.rectangle([x,58,x+15,76],fill=(246,182,82),outline=INK); [d.line([x+i,58,x+i,76],fill=(38,36,44),width=2) for i in (3,7,11)]; d.line([x,67,x+15,67],fill=(38,36,44),width=2)
    doorway(d,47,H-1,9,24,(112,70,38),True); d.line([74,86,80,86],fill=(150,150,160)); 
    for i,x in enumerate((74,77,80)): d.line([x,86,x,92+i],fill=(206,180,96)); d.point((x+1,92+i),fill=(206,180,96))
    return im
V.at(jail(),6.6,42.2); V.light(6.6,41,4); V.at(lantern(),10,42.5); V.at(chain(26),3.3,41,dz=40,shadow=False)
V.at(house(8,6,'h','taipa',pal=SLATE,chim=.78,moss=.08,seed=9,dorm=1),21,42.6); V.light(21,42.2,5,k=.45)
for x,y in ((16.3,42.6),(16,43.5),(17,43.4)): V.at(barrel(),x,y)
V.at(bench_table(),24.3,45.2); V.at(bench_table(),19.6,45.6); V.at(cutout(16,16,lambda d:0) if 0 else awall_sign(),25.5,41.4,dz=40,shadow=False)
def widow():
    im=house(6,6,'v','taipa',pal=SLATE,fh=30,floors=2,chim=0,litmask=(),moss=.05,seed=12); d=ImageDraw.Draw(im); H=im.height; c=im.width//2; y=H-62
    d.rectangle([c-10,y-2,c+9,y+22],fill=(60,40,24),outline=INK); d.rectangle([c-8,y,c+7,y+20],fill=(255,206,98)); d.ellipse([c-3,y+6,c+2,y+12],fill=(34,24,26)); d.rectangle([c-6,y+6,c+5,y+7],fill=(34,24,26)); d.rectangle([c-3,y+2,c+2,y+6],fill=(34,24,26)); d.polygon([(c-6,y+20),(c-4,y+13),(c+3,y+13),(c+5,y+20)],fill=(34,24,26)); return im
V.at(widow(),42.5,34); V.light(42.5,30.6,3.4,k=.5)
V.at(house(7,5,'h','pedra',BLACKSTONE,[(74,92,52),(84,104,58),(66,82,46),(96,116,64)],'palha',chim=.8,seed=14,moss=.12),52,25.5); V.light(52,25,3.4)
coffin=lambda: cutout(13,27,lambda d:(d.polygon([(3,0),(9,0),(12,7),(9,26),(3,26),(0,7)],fill=(124,80,44),outline=(46,28,16)),d.line([6,5,6,18],fill=(190,150,90)),d.line([3,9,9,9],fill=(190,150,90))))
V.at(coffin(),56.3,26.2); V.at(coffin(),55.4,26.5)
shovel=cutout(6,22,lambda d:(d.line([2,0,2,14],fill=(150,108,64),width=2),d.rectangle([0,14,4,20],fill=(150,154,166),outline=(64,66,78))))
V.at(shovel,48.9,25.9); V.at(shovel,48.2,25.8)
V.at(house(7,5,'h','taipa',pal=DTHATCH,mat='palha',moss=.12,chim=.75,seed=15),52,37); V.light(52,36.6,3.4); V.at(plot(60,2,'horta'),51.5,40.4); V.at(fence_h(70),51.5,41); V.at(barrel(),48,37.2)
V.at(house(8,7,'h','taipa',pal=WINE,chim=0,seed=16),37.5,43); V.at(awning(112,(150,52,52)),37.5,41.5,dz=40,shadow=False); V.light(37.5,42.4,5.5,k=.5)
for x,y,i in ((34.4,43.6,(214,90,40)),(35.4,43.8,(190,60,50)),(40.2,43.6,(150,170,70)),(41.2,43.7,(226,180,70))): V.at(crate((i,sh(i,1.15)[:3])),x,y)
V.at(sack(),42.3,43.6); V.at(sack(),33.4,43.8); V.at(lantern(),43,44.2); V.light(43,43,3)
# praça: portal, quadro, poço, estátuas
V.at(portal().crop((0,0,32,34)),PX,21.4); V.light(PX,20.6,6,(170,90,255),.55); V.at(board(),33.6,23.4); V.at(well(BLACKSTONE,19),PX,28)
for x,y in ((21.6,26),(35.4,26),(24.2,31.4),(32.8,31.4),(24.4,22.6)): V.at(statue('capuz',GREYSTONE),x,y); V.light(x+.5,y-1,3)
# árvores e corvos
for i in range(26):
    x=random.uniform(1,58); V.at(deadtree(40+i,random.randint(34,54)),x,random.uniform(1.6,3.4) if x<31 else random.uniform(1.4,2.6),dz=-60)
crow=cutout(11,8,lambda d:(d.polygon([(0,5),(4,2),(8,1),(9,3),(6,6),(2,6)],fill=(22,22,30)),d.point((8,2),fill=(220,220,220)),d.line([9,3,10,3],fill=(210,160,60))))
for i,(x,y,h) in enumerate(((3,20,66),(2.6,37,60),(56,49.5,60),(3,49.6,56),(18.5,49.8,50),(31.3,18.6,0),(46,49.8,54),(56.6,31.5,62),(34.5,5,54),(56.4,5.6,50),(2,7,0),(45,28.6,0))):
    if h: V.at(deadtree(i+1,h),x,y); V.at(crow,x+.9,y-h/16*.72,dz=60,shadow=False)
V.at(lantern(),33,36.6); V.light(33,35.5,3); V.at(lantern(),15,46); V.light(15,45,3); V.at(lantern(),18,24.5); V.light(18,23.5,3)
# moradores
def shov(d): d.line([5,11,5,22],fill=(160,116,70)); d.rectangle([3,20,6,24],fill=(170,174,186))
V.at(person('james_v_woman',[(pink,(124,46,66))],shov),44,13.2)
V.at(person('james_v_elder',[(blue,(104,112,150))],lambda d:(d.rectangle([18,17,19,21],fill=(240,226,190)),d.point((18,15),fill=(255,200,90)),d.point((18,16),fill=(255,160,60)))),16.6,21.4)
V.at(person('james_v_man',[(green,(74,94,66))],lambda d:(d.ellipse([3,18,8,23],outline=(200,176,96)),d.line([5,23,5,25],fill=(200,176,96)),d.line([7,22,8,24],fill=(200,176,96)))),11.3,43.8)
V.at(person('james_v_baker',None,lambda d:(d.rectangle([9,17,17,19],fill=(40,36,48)),d.point((8,18),fill=(40,36,48)))),38.4,33.2)
V.at(person('james_v_smith',None,lambda d:(d.line([18,14,21,11],fill=(150,106,60)),d.rectangle([19,8,23,11],fill=(150,156,170)))),8.5,29.4)
V.at(person('james_v_boy',None,lambda d:(d.polygon([(6,16),(12,16),(12,24),(4,24)],fill=(232,232,240)),d.rectangle([19,18,21,21],fill=(255,206,96)))),31.2,26.8)
m=_sheet('james_merchant_1'); print(m.size); V.at(m.crop((0,0,16,16)),36,45)
V.at(person('james_v_dog',[(lambda r,g,b:r>g+12,(84,82,98))]),43,21.4)
if __name__=='__main__': im=V.render((.86,.9,1.0)); im.save(sys.argv[1]+'/CarnDubh.png'); im.resize((im.width*2,im.height*2),0).save(sys.argv[1]+'/CarnDubh2.png')
