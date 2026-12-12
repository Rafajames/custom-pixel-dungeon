import numpy as np, random, math
from PIL import Image
from lib import Canvas, lerp, shade
import abyss
N=54
LOGO=Image.open('abyss_logo.png')
def crop(box):
    return LOGO.crop(box)
FLAME=crop((16,17,37,50))          # chama esquerda 21x33
def find(box):
    return LOGO.crop(box)

def bg(kind):
    cv=Canvas(N,N); rnd=random.Random(5)
    for y in range(N):
        for x in range(N):
            d=((x-26.5)**2+(y-26.5)**2)**0.5
            if kind=='tijolo':
                row=y//6; off=4 if row%2 else 0
                edge=(y%6==5) or ((x+off)%9==8)
                base=lerp((70,48,110),(24,16,40),min(1,d/34))
                c=shade(base,0.55) if edge else shade(base,0.9+0.2*rnd.random())
            elif kind=='abismo':
                a=math.atan2(y-26.5,x-26.5); band=int((a/(2*math.pi)*3+d/7)*2)%2
                c=lerp((120,70,200),(14,8,26),min(1,d/30)); c=shade(c,1.0 if band else 0.75)
            else:  # noite
                c=lerp((40,30,70),(12,10,24),y/N)
                if rnd.random()<0.02: c=(200,190,255)
            cv.put(x,y,c)
    return cv

def glow(cv,cx,cy,r,col,amt=150):
    for y in range(N):
        for x in range(N):
            d=((x-cx)**2+((y-cy)*0.9)**2)**0.5
            if d<r: cv.put(x,y,col,int(amt*(1-d/r)**1.5))

def paste(cv,img,x,y,scale=1):
    if scale!=1: img=img.resize((img.width*scale,img.height*scale),Image.NEAREST)
    a=np.array(img)
    for j in range(a.shape[0]):
        for i in range(a.shape[1]):
            if a[j,i,3]>100: cv.put(x+i,y+j,tuple(int(v) for v in a[j,i,:3]))

def opt1():  # chama roxa grande
    cv=bg('tijolo'); glow(cv,27,30,24,(170,110,255),170)
    f=FLAME.resize((FLAME.width*2//2,FLAME.height),Image.NEAREST)
    paste(cv,FLAME,27-10,27-16)
    return cv
def opt2():  # monograma A de pedra + chamas
    cv=bg('tijolo'); glow(cv,27,27,26,(150,110,255),120)
    m=abyss.word_mask('A',24); h,w=m.shape
    abyss.stamp(cv,m,(N-w)//2,(N-h)//2-1,(205,185,255),(95,60,165),(120,240,255),seed=4)
    small=FLAME.resize((9,14),Image.LANCZOS); a=np.array(small); a[...,3]=np.where(a[...,3]>120,255,0); small=Image.fromarray(a)
    paste(cv,small,10,26); paste(cv,small,N-19,26)
    return cv
def opt3():  # portal do abismo com a chama dentro
    cv=bg('abismo')
    for k in range(16):
        a=k*2*math.pi/16; x=int(27+16*math.cos(a)); y=int(27+16*math.sin(a))
        cv.put(x,y,(255,220,120)); cv.put(x+1,y,(200,150,60))
    glow(cv,27,29,18,(120,230,255),120)
    paste(cv,FLAME,27-10,27-15)
    return cv
def opt4():  # chama + 2 cristais (como no logo)
    cv=bg('noite'); glow(cv,27,30,24,(170,110,255),170)
    paste(cv,FLAME,27-10,27-15)
    def crystal(cx,cy):
        for y in range(-6,7):
            hw=int((6-abs(y))*0.5)
            for x in range(-hw-1,hw+2):
                if abs(x)==hw+1: cv.put(cx+x,cy+y,(20,14,28)); continue
                c=lerp((230,220,255),(120,80,220),(y+6)/12)
                if x>0: c=shade(c,0.8)
                cv.put(cx+x,cy+y,c)
    crystal(14,32); crystal(40,32)
    for (x,y) in ((15,20),(39,20),(18,42),(36,42)): cv.put(x,y,(230,220,255)); cv.put(x+1,y,(160,130,255),160)
    return cv
OPTS=[opt1,opt2,opt3,opt4]
