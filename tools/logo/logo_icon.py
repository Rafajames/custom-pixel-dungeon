import numpy as np, icone
from PIL import Image, ImageDraw, ImageFilter
src=Image.open('gemini_logo_original.jpg').convert('RGB').crop((40,260,985,930))
a=np.array(src).astype(float); mx=a.max(2)
al=np.clip((mx-18)*4,0,255)
rgb=np.clip(a*255/np.maximum(al[...,None],1),0,255)
LOGO=Image.fromarray(np.dstack([rgb,al]).astype(np.uint8),'RGBA')
LOGO=LOGO.crop(LOGO.getbbox())
def make(width, bgkind='tijolo', glowc=(170,110,255)):
    bg=icone.bg(bgkind)
    icone.glow(bg,27,27,22,glowc,130)
    B=bg.img(8)  # 432x432
    lg=LOGO.resize((width,int(LOGO.height*width/LOGO.width)),Image.LANCZOS)
    B.paste(lg,((432-lg.width)//2,(432-lg.height)//2+6),lg)
    return B
