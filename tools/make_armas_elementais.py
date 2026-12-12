import sys
from PIL import Image
SRC=sys.argv[1]; OUT=sys.argv[2]
def recolor(name, mp, extra=()):
    im=Image.open(f'{SRC}/{name}').convert('RGBA')
    W,H=im.size
    for y in range(H):
        for x in range(W):
            p=im.getpixel((x,y))
            if p[3]==255 and p[:3] in mp: im.putpixel((x,y), mp[p[:3]]+(255,))
    for (x,y,c) in extra: im.putpixel((x,y), c+(255,))
    # mesmo tamanho dos originais do jogo (16x16), centralizado
    out=Image.new('RGBA',(16,16),(0,0,0,0)); out.alpha_composite(im,((16-W)//2,(16-H)//2))
    return out
res={}
res['james_ice_katana.png']=recolor('katana.png',{
 (255,255,255):(236,252,255),(204,204,204):(130,205,240),
 (125,125,125):(190,236,255),(101,101,101):(120,180,230),(83,83,83):(80,130,200),
 (183,156,20):(60,84,160),(139,130,28):(38,52,112)},
 extra=[(13,0,(255,255,255))])
res['james_thunder_blade.png']=recolor('longsword.png',{
 (255,255,255):(255,255,214),(201,201,201):(255,226,72),(142,142,142):(214,168,28),(127,127,127):(214,168,28),
 (115,115,115):(46,58,120),(97,97,97):(30,38,90),
 (199,183,49):(130,180,255),(173,156,22):(80,128,232),(132,132,23):(48,84,190)})
hammer={(242,233,140):(196,188,170),(232,186,49):(150,140,124),(190,151,75):(112,102,90),
 (191,103,15):(150,98,52),(160,65,13):(116,72,38),(128,30,10):(82,48,26)}
res['james_seismic_hammer.png']=recolor('war_hammer.png',hammer,
 extra=[(9,4,(255,150,40)),(8,5,(255,150,40)),(10,6,(230,96,24)),(11,5,(255,200,90))])
res['james_vampire_scythe.png']=recolor('war_scythe.png',{
 (255,255,255):(255,140,150),(201,201,201):(214,40,64),(127,127,127):(140,20,40),(115,115,115):(110,16,32),(97,97,97):(90,12,26),(77,77,77):(70,10,20),
 (191,103,15):(96,52,104),(128,30,10):(58,26,66)})
for k,v in res.items(): v.save(f'{OUT}/{k}')
