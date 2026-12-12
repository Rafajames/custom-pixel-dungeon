from PIL import Image; import numpy as np, colorsys
src=Image.open('gemini_logo_original.jpg').convert('RGB')
x0,y0,x1,y1=54,273,970,920
c=src.crop((x0,y0,x1,y1))
S=6.05
W=round(c.width/S); H=round(c.height/S)
# amostra o centro de cada "pixel" grande (evita borrão da média)
a=np.array(c).astype(float)
out=np.zeros((H,W,3))
for j in range(H):
    for i in range(W):
        cy=int((j+0.5)*S); cx=int((i+0.5)*S)
        blk=a[max(cy-1,0):cy+2, max(cx-1,0):cx+2].reshape(-1,3)
        out[j,i]=np.median(blk,0)
mx=out.max(2)
alpha=np.clip((mx-22)*5,0,255)
rgb=np.where(alpha[...,None]>0, np.clip(out*255/np.maximum(alpha[...,None],1),0,255), 0)
rgb=np.where(alpha[...,None]>=255, out, rgb)
img=np.dstack([rgb,alpha]).astype(np.uint8)
logo=Image.fromarray(img,'RGBA')
bb=logo.getbbox(); logo=logo.crop((bb[0]-2,bb[1]-2,bb[2]+2,bb[3]+2))
logo.save('abyss_logo.png')
# brilho: partes mágicas (chamas, cristais, rachaduras, faíscas)
L=np.array(logo).astype(float)
g=np.zeros_like(L)
for y in range(L.shape[0]):
    for x in range(L.shape[1]):
        r,gg,b,al=L[y,x]
        if al<60: continue
        h,s,v=colorsys.rgb_to_hsv(r/255,gg/255,b/255)
        side = x<34 or x>L.shape[1]-35
        magic=((0.70<=h<=0.85 and s>0.45 and v>0.55) or (0.45<=h<=0.55 and s>0.35 and v>0.7)) if side else (0.72<=h<=0.84 and s>0.5 and v>0.72)
        if magic: g[y,x]=(r,gg,b,255)
Image.fromarray(g.astype(np.uint8),'RGBA').save('abyss_logo_glow.png')
print(logo.size)
