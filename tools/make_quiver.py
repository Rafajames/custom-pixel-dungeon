from PIL import Image
import sys
T=(0,0,0,0)
def hx(c): return ((c>>16)&255,(c>>8)&255,c&255,255)
def sh(c,f): return tuple(min(255,int(v*f)) for v in c[:3])+(255,)
FLETCH=[0xE8E8F0,0x66EE55,0x99E6FF,0xFFE066,0xFF7722,0xFF3344,0xCC77FF]
P={'K':hx(0x000000),'L':hx(0xB98A55),'M':hx(0x8E653D),'D':hx(0x66492C),'w':hx(0xE7C060),
   'g':hx(0xE7C060),'G':hx(0xA87C28),'i':hx(0x2f1d0c),'j':hx(0x1a1006),'s':hx(0xC89A48)}
BODY=[
"................",
"................",
"................",
"................",
"................",
"................",
"........KKKK....",
".......KgiiGK...",
"......KgijjGK...",
".....KLgjjGKK...",
"....KLMgGGDK....",
"...KLMMsMDK.....",
"..KLMMsMDK......",
".KLMMsMDK.......",
".KLMMMDK........",
".KKDDKK.........",
]
WOOD,WOODD=hx(0xD9B98A),hx(0x8A6A40)
def quiver(n):
    im=Image.new('RGBA',(16,16),T); px=im.load()
    for y,r in enumerate(BODY):
        for x,c in enumerate(r):
            if c!='.': px[x,y]=P[c]
    inside=lambda x,y: BODY[y][x] in 'ij'
    if n<=3: ss=[17] if n==1 else [16,18] if n==2 else [15,17,19]
    else: ss=[17+((k+1)//2)*(1 if k%2 else -1) for k in range(n)]  # 15,16,14,17,13,18,12
    order=sorted(range(n),key=lambda k:-ss[k])
    for k in range(n):
        s=ss[k]
        line=[(x,s-x) for x in range(16) if 0<=s-x<16]
        # só as penas aparecem: saem da boca (depois da borda de cima) e sobem para a direita
        base=[(x,y) for x,y in sorted(line) if y<=8 and inside(x,y)]
        if not base: base=[(x,y) for x,y in sorted(line) if y<=9 and BODY[y][x] in 'gGKi']
        if not base: base=[(x,y) for x,y in sorted(line) if y==8]
        x0,y0=base[-1]
        ln=5 if n<=3 else (4 if k%2==0 else 3)
        seg=[(x0+i,y0-i) for i in range(ln) if 0<=x0+i<16 and 0<=y0-i<16]
        c=hx(FLETCH[k])
        for i,(x,y) in enumerate(seg):
            fromend=len(seg)-1-i
            col=c if fromend<=1 else sh(c,0.72) if fromend==2 else WOODD
            px[x,y]=col
        if n<=3:
            for i,(x,y) in enumerate(seg):
                fromend=len(seg)-1-i
                if 1<=fromend<=2:
                    for a,b in ((x-1,y),(x,y+1)):
                        if 0<=a<16 and 0<=b<16 and px[a,b][3]==0 or (0<=a<16 and 0<=b<16 and px[a,b]==P['K'] and BODY[b][a]=='.'):
                            px[a,b]=sh(c,0.85)
    # contorno em volta das flechas
    pts=[(x,y) for y in range(16) for x in range(16) if px[x,y][3] and px[x,y]!=P['K']]
    for x,y in pts:
        for dx,dy in ((1,0),(-1,0),(0,1),(0,-1)):
            a,b=x+dx,y+dy
            if 0<=a<16 and 0<=b<16 and px[a,b][3]==0: px[a,b]=P['K']
    return im
if __name__=='__main__':
    out=sys.argv[1]
    m=Image.new('RGBA',(7*180+20,270),(60,60,60,255))
    for t in range(7):
        im=quiver(t+1); im.save(out+'/q%d.png'%t)
        m.alpha_composite(im.resize((160,160),Image.NEAREST),(20+t*180,20))
        m.alpha_composite(im.resize((48,48),Image.NEAREST),(20+t*180,200))
    m.save(out+'/sheet.png')
