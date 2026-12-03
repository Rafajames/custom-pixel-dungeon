from PIL import Image
import sys
SRC, OUT = sys.argv[1], sys.argv[2]
base = Image.open(SRC).convert('RGBA')
# papéis no Arco Espiritual: B claro, C sombra, D corda, E/F empunhadura
ROLE = {(204,181,114,255):'L',(153,136,86,255):'S',(0,255,255,102):'T',(99,75,28,255):'G',(136,106,46,255):'g'}
OL=(0,0,0,102)

def build(colors, remove=(), add=None, scales=None):
    im=Image.new('RGBA',(16,16),(0,0,0,0)); px=im.load()
    for y in range(16):
        for x in range(16):
            r=ROLE.get(base.getpixel((x,y)))
            if r: px[x,y]=colors[r]
    for c in remove: px[c]=(0,0,0,0)
    if scales:
        for c in scales: 
            if px[c][3]==255: px[c]=colors['K']
    if add:
        for c,col in add.items(): px[c]=col
    filled={(x,y) for x in range(16) for y in range(16) if px[x,y][3]>0}
    for x in range(16):
        for y in range(16):
            if (x,y) not in filled and any((x+dx,y+dy) in filled for dx in (-1,0,1) for dy in (-1,0,1)):
                px[x,y]=OL
    return im

bows = {
 # curto: pontas mais curtas, madeira clara, empunhadura de couro
 'short': build({'L':(214,154,88,255),'S':(150,100,52,255),'T':(235,235,235,190),'G':(92,56,30,255),'g':(130,82,44,255)},
     remove=[(1,1),(1,2),(2,2),(2,3),(3,4),(13,14),(14,14),(13,13),(12,13)]),
 # longo: tamanho cheio, madeira escura, empunhadura de pano vermelho
 'long': build({'L':(168,112,66,255),'S':(110,70,38,255),'T':(245,245,245,220),'G':(130,30,30,255),'g':(185,55,48,255)},
     add={(0,0):(205,200,190,255),(15,15):(205,200,190,255)}),
 # élfico: prata-esverdeado, empunhadura dourada, pontas em folha, corda dourada
 'elven': build({'L':(200,235,180,255),'S':(110,170,100,255),'T':(255,230,140,170),'G':(190,150,40,255),'g':(240,205,95,255)},
     add={(0,0):(120,200,90,255),(1,0):(90,160,60,255),(15,15):(120,200,90,255),(15,14):(90,160,60,255)}),
 # dragão: vermelho com escamas, chifres dourados nas pontas, corda alaranjada
 'dragon': build({'L':(232,72,50,255),'S':(155,28,22,255),'T':(255,150,40,170),'G':(45,32,32,255),'g':(80,60,55,255),'K':(95,15,10,255)},
     scales=[(3,1),(5,2),(7,1),(13,9),(14,11),(13,12)],
     add={(0,0):(255,200,70,255),(1,0):(255,150,40,255),(0,1):(255,150,40,255),(15,15):(255,200,70,255),(15,14):(255,150,40,255),(14,15):(255,150,40,255)}),
}
for n,im in bows.items(): im.save(f"{OUT}/james_bow_{n}.png")
