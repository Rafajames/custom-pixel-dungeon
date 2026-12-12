import numpy as np, colorsys, random
from PIL import Image
from font import G

BOLD=True
def text_mask(txt, s=2, sp=1):
    cols=[]; idx=[]
    for i,ch in enumerate(txt):
        g=G[ch]; w=len(g[0])
        a=np.array([[c=='#' for c in r] for r in g],bool)
        if BOLD and ch!=' ':
            b=np.zeros((8,a.shape[1]+1),bool); b[:,:-1]|=a; b[:,1:]|=a; a=b
        cols.append(a); idx.append(np.full(a.shape,i))
        if i<len(txt)-1:
            cols.append(np.zeros((8,sp),bool)); idx.append(np.full((8,sp),-1))
    m=np.concatenate(cols,1); li=np.concatenate(idx,1)
    m=m.repeat(s,0).repeat(s,1); li=li.repeat(s,0).repeat(s,1)
    return m, li

def lerp(a,b,t): return tuple(int(a[k]+(b[k]-a[k])*t) for k in range(3))
def shade(c,f): return tuple(max(0,min(255,int(v*f))) for v in c)

class Canvas:
    def __init__(s,w,h): s.a=np.zeros((h,w,4),np.uint8); s.w=w; s.h=h
    def put(s,x,y,c,al=255):
        if 0<=x<s.w and 0<=y<s.h:
            if al>=255: s.a[y,x]=(*c,255)
            else:
                o=s.a[y,x].astype(float); na=al/255
                oa=o[3]/255; ra=na+oa*(1-na)
                if ra==0: return
                rgb=[(c[k]*na+o[k]*oa*(1-na))/ra for k in range(3)]
                s.a[y,x]=(*[int(v) for v in rgb],int(ra*255))
    def img(s,scale=1):
        im=Image.fromarray(s.a,'RGBA')
        return im.resize((s.w*scale,s.h*scale),Image.NEAREST) if scale>1 else im

def draw_word(cv, txt, ox, oy, colf, s=2, outline=(20,14,28), shadow=(10,6,14), glow=None, edge=None, seed=1, cracks=True):
    m,li=text_mask(txt,s); h,w=m.shape
    rnd=random.Random(seed)
    pad=np.pad(m,3)
    # glow
    if glow:
        for y in range(-3,h+3):
            for x in range(-3,w+3):
                if pad[y+3,x+3]: continue
                d=min((abs(dy)+abs(dx) for dy in range(-3,4) for dx in range(-3,4) if pad[min(max(y+3+dy,0),h+5),min(max(x+3+dx,0),w+5)]),default=9)
                if d<=3: cv.put(ox+x,oy+y,glow,[0,150,90,45][d])
    # sombra projetada
    for y in range(h):
        for x in range(w):
            if m[y,x]:
                for dy,dx in ((2,1),(2,0),(1,1)):
                    cv.put(ox+x+dx,oy+y+dy,shadow)
    # contorno
    for y in range(-1,h+1):
        for x in range(-1,w+1):
            if pad[y+3,x+3]: continue
            if any(pad[y+3+dy,x+3+dx] for dy in (-1,0,1) for dx in (-1,0,1)):
                cv.put(ox+x,oy+y,edge if edge and pad[y+3+1,x+3] and not pad[y+3-1,x+3] and False else outline)
    if edge:  # segundo contorno colorido por fora (borda dourada etc.)
        pass
    for y in range(h):
        for x in range(w):
            if not m[y,x]: continue
            c=colf(x,y,w,h,li[y,x])
            if not m[y-1,x] if y>0 else True: c=shade(c,1.25); c=lerp(c,(255,255,255),0.25)
            elif (y==h-1) or not m[y+1,x]: c=shade(c,0.62)
            elif (x==w-1) or not m[y,x+1]: c=shade(c,0.82)
            if cracks and rnd.random()<0.06: c=shade(c,0.78)
            cv.put(ox+x,oy+y,c)
    return w,h

def disc(cv,cx,cy,r,c1,c2,hl=(255,255,255),out=(20,14,28)):
    for y in range(-r-1,r+2):
        for x in range(-r-1,r+2):
            d=(x*x+y*y)**0.5
            if d<=r+0.5:
                t=(y+r)/(2*r)
                c=lerp(c1,c2,t)
                cv.put(cx+x,cy+y,c)
            elif d<=r+1.5: cv.put(cx+x,cy+y,out)
    cv.put(cx-r//2,cy-r//2,hl); 
    if r>=3: cv.put(cx-r//2+1,cy-r//2,lerp(hl,c1,0.4)); cv.put(cx-r//2,cy-r//2+1,lerp(hl,c1,0.4))

def hsv(h,s,v): r,g,b=colorsys.hsv_to_rgb(h%1,s,v); return (int(r*255),int(g*255),int(b*255))
