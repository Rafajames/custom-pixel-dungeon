from PIL import Image; import numpy as np
D='/home/user/repo/core/src/main/assets/interfaces/'
src=np.array(Image.open(D+'toast_tr.png').convert('RGBA'))
MAP={'a3a695':(176,138,255),'8e9283':(110,200,225),'595d53':(70,52,120),'494b43':(48,34,88),
     '828779':(140,110,220),'676b60':(84,64,140),'71766a':(90,120,170),'7b7e71':(140,110,220),'63675d':(76,58,128)}
out=src.copy(); glow=np.zeros_like(src)
for y in range(9):
    for x in range(9):
        r,g,b,a=src[y,x]; k='%02x%02x%02x'%(r,g,b)
        if a==255 and k in MAP:
            out[y,x,:3]=MAP[k]
            if k in ('a3a695','8e9283','828779','7b7e71'): glow[y,x]=(220,200,255,255)
            else: glow[y,x]=(150,110,255,140)
Image.fromarray(out).save(D+'james_abyss_button.png')
Image.fromarray(glow).save(D+'james_abyss_button_glow.png')
# rachaduras (3 de 12x8) + faísca 2x2, numa folha 40x8
sheet=np.zeros((8,40,4),np.uint8)
cracks=[[(0,4),(2,3),(3,4),(5,2),(6,3),(8,1),(9,2),(11,0)],
        [(0,1),(2,2),(4,1),(5,3),(7,4),(8,6),(10,5),(11,7)],
        [(0,5),(2,5),(3,3),(5,4),(7,2),(8,3),(10,2),(11,3)]]
def line(a,x0,y0,x1,y1,c):
    n=max(abs(x1-x0),abs(y1-y0),1)
    for k in range(n+1):
        x=round(x0+(x1-x0)*k/n); y=round(y0+(y1-y0)*k/n); a[y,x]=c
for i,pts in enumerate(cracks):
    for (x0,y0),(x1,y1) in zip(pts,pts[1:]):
        line(sheet,x0+12*i,y0,x1+12*i,y1,(230,200,255,255))
    # ramo
    x,y=pts[3]; 
    if y+2<8: sheet[y+1,x+12*i]=(170,120,255,255); sheet[y+2,x+1+12*i]=(170,120,255,200)
sheet[0:2,36:38]=(240,230,255,255); sheet[2,36]=(170,140,255,180)
Image.fromarray(sheet).save(D+'james_abyss_fx.png')
