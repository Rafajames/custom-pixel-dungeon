import math, random
from lib import *
from logos import *
N=36
def bg(cv,base=(46,40,58)):
    rnd=random.Random(9)
    for y in range(N):
        for x in range(N):
            row=y//6; off=3 if row%2 else 0
            edge=(y%6==5) or ((x+off)%9==8)
            c=shade(base,0.6) if edge else shade(base,0.9+0.2*rnd.random())
            cv.put(x,y,c)
def vignette(cv,col):
    for y in range(N):
        for x in range(N):
            d=((x-17.5)**2+(y-17.5)**2)**0.5
            if d<14: cv.put(x,y,col,int(110*(1-d/14)))
def icon1():
    cv=Canvas(N,N); bg(cv); vignette(cv,(170,120,255))
    cx,cy=18,18
    for k,p in enumerate([FIRE,BOLT,EARTH,WATER,ICE,WIND]):
        a=-math.pi/2+k*2*math.pi/6
        disc(cv,int(round(cx+11*math.cos(a))),int(round(cy+11*math.sin(a))),2,p[0],p[1])
    for y in range(-7,8):
        hw=int((7-abs(y))*0.6)
        for x in range(-hw-1,hw+2):
            if abs(x)==hw+1: cv.put(cx+x,cy+y,(20,14,28)); continue
            c=lerp((250,240,255),(150,90,230),(y+7)/14)
            if x>0: c=shade(c,0.8)
            cv.put(cx+x,cy+y,c)
    cv.put(cx,cy-8,(20,14,28)); cv.put(cx,cy+8,(20,14,28))
    return cv
def icon2():
    cv=Canvas(N,N); bg(cv,(36,40,62))
    cx=18
    for k in range(7):
        col=hsv(k/7,0.75,1)
        ang=math.radians(195+k*25)
        for r in range(4,22):
            x=int(round(cx+r*math.cos(ang))); y=int(round(13+r*math.sin(ang)*0.8))
            cv.put(x,y,col,220)
    top,base=10,31
    for y in range(top,base+1):
        hw=int((y-top)*0.55)
        for x in range(-hw-1,hw+2):
            if abs(x)==hw+1 or y==base: cv.put(cx+x,y,(20,14,28)); continue
            c=lerp((240,250,255),(140,200,255),(y-top)/(base-top))
            if x<-hw//3: c=lerp(c,(255,255,255),0.3)
            if x>hw//2: c=shade(c,0.75)
            cv.put(cx+x,y,c)
    cv.put(cx,top-1,(20,14,28))
    return cv
def icon3():
    cv=Canvas(N,N); bg(cv,(40,30,52))
    cx,cy=18,18
    for y in range(-16,17):
        for x in range(-16,17):
            r=((x/15)**2+(y/15)**2)**0.5
            if r>1.06: continue
            if r>0.95: cv.put(cx+x,cy+y,(255,215,100) if (x+y)%3==0 else (35,12,55)); continue
            a=math.atan2(y,x); band=int((a/(2*math.pi)*3+r*2.2)*4)%4
            v=0.2+0.6*r
            cv.put(cx+x,cy+y,[hsv(0.80,0.85,v),hsv(0.78,0.75,v*0.8),hsv(0.83,0.8,v*1.1),hsv(0.78,0.75,v*0.8)][band])
    disc(cv,cx,cy,3,ARC[0],ARC[1])
    return cv
def icon4():
    cv=Canvas(N,N); bg(cv,(30,44,58))
    def w(x0,y0,x1,y1,wood,gem):
        n=max(abs(x1-x0),abs(y1-y0))
        pts=[(round(x0+(x1-x0)*k/n),round(y0+(y1-y0)*k/n)) for k in range(n+1)]
        for x,y in pts:
            for dx in (-1,0,1,2): cv.put(x+dx,y,(20,14,28))
        for x,y in pts: cv.put(x,y,wood[0]); cv.put(x+1,y,wood[1])
        disc(cv,x1,y1,4,gem[0],gem[1])
    w(7,32,26,9,((170,115,60),(105,65,30)),EARTH)
    w(29,32,10,9,((215,215,225),(135,135,155)),WIND)
    return cv
ICONS=[icon1,icon2,icon3,icon4]
