import math, random
from lib import *
from font import G

FIRE=((255,200,70),(215,55,20)); ICE=((215,250,255),(70,150,230)); BOLT=((255,250,160),(225,170,20))
EARTH=((185,225,95),(80,130,40)); WIND=((235,250,245),(130,190,180)); WATER=((130,210,255),(35,90,205))
ARC=((245,165,255),(125,45,205)); GOLD=((255,235,140),(190,120,30)); STONE=((200,195,215),(105,95,125))

def width(txt,s=2): return text_mask(txt,s)[0].shape[1]

def grad(p):
    return lambda x,y,w,h,i: lerp(p[0],p[1],y/(h-1))

# ---------- 1. MASMORRA ELEMENTAL ----------
def logo1():
    W,H=176,100; cv=Canvas(W,H)
    # emblema: anel de 6 orbes elementais em volta de um cristal
    cx,cy=W//2,21
    els=[FIRE,BOLT,EARTH,WATER,ICE,WIND]
    for k,p in enumerate(els):
        a=-math.pi/2+k*2*math.pi/6
        disc(cv,int(cx+21*math.cos(a)),int(cy+15*math.sin(a)),4,p[0],p[1])
    # cristal central
    for y in range(-12,13):
        hw=12-abs(y)
        hw=int(hw*0.55)
        for x in range(-hw-1,hw+2):
            if abs(x)==hw+1: cv.put(cx+x,cy+y,(20,14,28)); continue
            t=(y+12)/24
            c=lerp((250,240,255),(150,90,230),t)
            if x<0: c=shade(c,1.1)
            if x>hw//2: c=shade(c,0.8)
            cv.put(cx+x,cy+y,c)
    cv.put(cx,cy-13,(20,14,28)); cv.put(cx,cy+13,(20,14,28))
    t1="MASMORRA"; w1=width(t1)
    draw_word(cv,t1,(W-w1)//2,42,grad(STONE),glow=(150,110,255),seed=3)
    t2="ELEMENTAL"; w2=width(t2)
    pal=[FIRE,ICE,BOLT,EARTH,WIND,WATER,FIRE,ICE,BOLT]
    draw_word(cv,t2,(W-w2)//2,66,lambda x,y,w,h,i: lerp(pal[i][0],pal[i][1],y/(h-1)),glow=(255,200,120),seed=5)
    return cv

# ---------- 2. PRISMA DUNGEON ----------
def logo2():
    W,H=176,96; cv=Canvas(W,H)
    cx=W//2
    # feixes coloridos saindo do prisma
    for k in range(7):
        col=hsv(k/7,0.75,1)
        ang=math.radians(200+k*20)
        for r in range(12,40):
            x=int(cx+r*math.cos(ang)); y=int(25+r*math.sin(ang)*0.55)
            cv.put(x,y,col,170 if r<30 else 90)
            cv.put(x,y+1,col,100 if r<30 else 50)
    # prisma (triângulo)
    top,base=6,30
    for y in range(top,base+1):
        hw=int((y-top)*0.55)
        for x in range(-hw-1,hw+2):
            if abs(x)==hw+1 or y==base: cv.put(cx+x,y,(20,14,28)); continue
            c=lerp((240,250,255),(140,200,255),(y-top)/(base-top))
            if x<-hw//3: c=lerp(c,(255,255,255),0.3)
            if x>hw//2: c=shade(c,0.75)
            cv.put(cx+x,y,c)
    cv.put(cx,top-1,(20,14,28))
    t1="PRISMA"; w1=width(t1)
    rain=lambda x,y,w,h,i: hsv(x/w*0.85+y/h*0.08,0.7,1.0-0.35*y/h)
    draw_word(cv,t1,(W-w1)//2,36,rain,glow=(255,255,255),seed=7)
    t2="DUNGEON"; w2=width(t2)
    draw_word(cv,t2,(W-w2)//2,60,grad(STONE),seed=8)
    # gemas nos cantos do DUNGEON
    for k,x in enumerate([(W-w2)//2-8,(W+w2)//2+6]):
        disc(cv,x,68,3,*( [FIRE,WATER][k]))
    return cv

# ---------- 3. ABISMO ARCANO ----------
def logo3():
    W,H=176,96; cv=Canvas(W,H)
    cx,cy=W//2,46
    # portal: espiral de bandas suaves atrás das letras
    for y in range(-40,41):
        for x in range(-75,76):
            nx=x/70; ny=y/38; r=(nx*nx+ny*ny)**0.5
            if r>1.04: continue
            if r>0.97: cv.put(cx+x,cy+y,(35,12,55)); continue
            a=math.atan2(ny,nx)
            band=int((a/(2*math.pi)*3 + r*2.2)*4)%4
            v=0.18+0.5*r
            col=[hsv(0.80,0.85,v),hsv(0.78,0.75,v*0.8),hsv(0.83,0.8,v*1.1),hsv(0.78,0.75,v*0.8)][band]
            cv.put(cx+x,cy+y,col)
    # runas (pontinhos dourados) na borda
    rnd=random.Random(2)
    for k in range(18):
        a=k*2*math.pi/18
        x=cx+int(64*math.cos(a)); y=cy+int(34*math.sin(a))
        cv.put(x,y,(255,220,110)); cv.put(x+1,y,(200,150,50))
    gold_edge=lambda x,y,w,h,i: lerp(ARC[0],ARC[1],y/(h-1))
    t1="ABISMO"; w1=width(t1)
    draw_word(cv,t1,(W-w1)//2,26,grad(GOLD),outline=(40,15,10),glow=(255,200,80),seed=11)
    t2="ARCANO"; w2=width(t2)
    draw_word(cv,t2,(W-w2)//2,52,gold_edge,glow=(240,120,255),seed=12)
    return cv

# ---------- 4. PIXEL ABISMO ----------
def wand(cv,x0,y0,x1,y1,wood,gem):
    n=max(abs(x1-x0),abs(y1-y0))
    pts=[(round(x0+(x1-x0)*k/n),round(y0+(y1-y0)*k/n)) for k in range(n+1)]
    for x,y in pts:
        for dx in range(-2,4): cv.put(x+dx,y,(20,14,28))
    for x,y in pts:
        cv.put(x,y,shade(wood[0],1.15)); cv.put(x+1,y,wood[0]); cv.put(x-1,y,wood[1]) if False else None; cv.put(x+2,y,wood[1])
    disc(cv,x1,y1,5,gem[0],gem[1])

def logo4():
    W,H=176,96; cv=Canvas(W,H)
    cx=W//2
    # varinhas cruzadas: terra (pedra) e vento (nuvem)
    wand(cv,cx-26,80,cx+34,10,((150,100,55),(95,60,30)),EARTH)
    wand(cv,cx+26,80,cx-34,10,((205,205,215),(130,130,150)),WIND)
    # faíscas
    rnd=random.Random(4)
    for k in range(40):
        a=rnd.random()*6.28; r=rnd.uniform(6,14)
        p=rnd.choice([FIRE,ICE,BOLT,EARTH])
        for (gx,gy) in ((cx+34,10),(cx-34,10)):
            if rnd.random()<0.5: cv.put(int(gx+r*math.cos(a)),int(gy+r*math.sin(a)*0.8),p[0],200)
    t1="PIXEL"; w1=width(t1)
    draw_word(cv,t1,(W-w1)//2,24,grad(FIRE),glow=(255,140,40),seed=21)
    t2="ABISMO"; w2=width(t2,3)
    draw_word(cv,t2,(W-w2)//2,46,grad(ICE),s=3,glow=(110,200,255),seed=22)
    return cv
