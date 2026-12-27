# Arte do Gelo Eterno: bloco de gelo e rachadura, nos tons do gelo das paredes do Shattered (tiles_ice_caves).
# Uso: python3 tools/make_gelo_eterno.py core/src/main/assets/effects
import sys
from PIL import Image
P={'.':(0,0,0,0),'k':(38,78,120,255),'e':(120,190,235,235),'w':(240,252,255,245),'l':(190,230,250,170),'i':(120,190,245,70),'d':(74,134,190,220)}
def save(rows,n):
    im=Image.new('RGBA',(len(rows[0]),len(rows)))
    for y,r in enumerate(rows):
        assert len(r)==len(rows[0]),(y,r)
        for x,c in enumerate(r): im.putpixel((x,y),P[c])
    im.save(sys.argv[1]+'/'+n)
save(["..kkkkkkkkkk..",
".kwwwwwwwwwwk.",
"kwwlllllllllek",
"kwlllllllllldk",
"kwliiwiiiiiidk",
"kwliwiiiiiiidk",
"kwlwiiiiiiiidk",
"kwliiiiiiiiidk",
"kwliiiiiiiiidk",
"kwliiiiiiwiidk",
"kwliiiiiwiiidk",
"keiiiiiwiiiidk",
"kedddddddddddk",
".kkkkkkkkkkkk."],'james_ice_block.png')
P['x']=(30,70,115,255);P['h']=(245,253,255,255)
save([".....x...",
"....xh...",
"...xh....",
"..xxxx...",
"...h.xx..",
"....xxh..",
"...xh....",
"..xh.....",
"..x......"],'james_ice_crack.png')
