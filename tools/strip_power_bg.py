import sys, glob, os
from PIL import Image
from collections import Counter
src, out, T = sys.argv[1], sys.argv[2], int(sys.argv[3])
os.makedirs(out, exist_ok=True)
files = sorted(glob.glob(os.path.join(src,'james_power_*.png')), key=lambda f:int(f.split('_')[-1][:-4]))
tiles=[]
for f in files:
    im = Image.open(f).convert('RGBA'); w,h = im.size; px = im.load()
    border=[px[x,y] for x in range(w) for y in range(h) if (x in(0,w-1) or y in(0,h-1)) and px[x,y][3]>0]
    cnt=Counter(p[:3] for p in border)
    bgcols=[c for c,n in cnt.items() if n>=2 and ((0.3*c[0]+0.59*c[1]+0.11*c[2])<70 or f.endswith("_42.png"))]
    def isbg(p):
        if p[3]==0: return True
        return any(sum((a-b)**2 for a,b in zip(p[:3],c))**.5 < T for c in bgcols)
    seen=set(); stack=[(x,y) for x in range(w) for y in range(h) if x in(0,w-1) or y in(0,h-1)]
    while stack:
        x,y=stack.pop()
        if (x,y) in seen or not(0<=x<w and 0<=y<h): continue
        if not isbg(px[x,y]): continue
        seen.add((x,y)); stack += [(x+1,y),(x-1,y),(x,y+1),(x,y-1)]
    o=im.copy(); op=o.load()
    for (x,y) in seen: op[x,y]=(0,0,0,0)
    o.save(os.path.join(out,os.path.basename(f)))
    tiles.append((im,o))
S=6; sheet=Image.new('RGBA',(len(tiles)*17*S, 34*S),(40,40,40,255))
for i,(a,b) in enumerate(tiles):
    sheet.paste(a.resize((16*S,16*S),Image.NEAREST),(i*17*S,0))
    sheet.alpha_composite(b.resize((16*S,16*S),Image.NEAREST),(i*17*S,17*S))
sheet.save(os.path.join(out,'_sheet.png'))
print(len(tiles))
