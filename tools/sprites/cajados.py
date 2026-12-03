from PIL import Image
import sys
OUT=sys.argv[1]
OL=(0,0,0,102)
def make(shaftA, shaftB, tip, pal):
    im=Image.new('RGBA',(14,14),(0,0,0,0))
    px=im.load()
    # haste: linha y tem claro em 12-y, médio 13-y, escuro 14-y; faixas alternadas
    for y in range(4,12):
        c = shaftA if y%2==1 else shaftB
        for k in range(3):
            x=12-y+k
            if 0<=x<14: px[x,y]=c[k]
    # ponta de baixo (como as varinhas)
    px[1,12]=shaftA[1]; px[2,12]=shaftA[2]
    # ponta: grade 6x5 em x 8..13, y 0..4
    for r,row in enumerate(tip):
        for c,ch in enumerate(row):
            if ch!='.': px[8+c,r]=pal[ch]
            elif ch=='.' and r<4 and px[8+c,r][3]==255 and c>=3: pass
    # contorno
    filled={(x,y) for x in range(14) for y in range(14) if px[x,y][3]>0}
    for x in range(14):
        for y in range(14):
            if (x,y) in filled: continue
            if any((x+dx,y+dy) in filled for dx in (-1,0,1) for dy in (-1,0,1)):
                px[x,y]=OL
    return im

sprites={
 'meteor': make(
    [(120,95,85,255),(80,60,52,255),(45,32,28,255)],
    [(255,160,70,255),(225,95,25,255),(140,45,5,255)],
    ["...y..",
     "..yoy.",
     "..oRRo",
     "..RwRr",
     "...rr."],
    {'y':(255,240,120,255),'o':(255,140,40,255),'R':(150,70,50,255),'r':(90,40,30,255),'w':(255,255,210,255)}),
 'vampire': make(
    [(185,35,60,255),(130,15,35,255),(75,0,20,255)],
    [(90,75,95,255),(55,42,60,255),(28,20,32,255)],
    ["b....b",
     "bb..bb",
     ".bgGb.",
     "..GgG.",
     "...b.."],
    {'b':(160,135,175,255),'g':(255,110,130,255),'G':(210,15,45,255)}),
 'storm': make(
    [(235,235,245,255),(175,180,195,255),(110,115,135,255)],
    [(130,195,255,255),(55,125,225,255),(25,65,145,255)],
    ["..s..s",
     "..s.ys",
     "..sYs.",
     "..ss..",
     "......"],
    {'s':(200,205,220,255),'y':(255,255,120,255),'Y':(130,230,255,255)}),
 'void': make(
    [(125,90,175,255),(70,40,115,255),(35,18,62,255)],
    [(70,70,85,255),(42,42,52,255),(20,20,26,255)],
    ["..vvv.",
     ".v...v",
     ".v.k.v",
     "..v.v.",
     "...v.."],
    {'v':(175,110,255,255),'k':(255,255,255,255)}),
}
for n,im in sprites.items():
    im.save(f"{OUT}/james_staff_{n}.png")
