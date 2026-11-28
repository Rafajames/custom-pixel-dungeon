import re
from PIL import Image, ImageDraw
R='/home/claude/spd_ref/core/src/main/'
src=open(R+'java/com/shatteredpixel/shatteredpixeldungeon/sprites/ItemSpriteSheet.java').read()
m=re.search(r'int ARTIFACTS\s*=\s*xy\((\d+),\s*(\d+)\)',src)
ax,ay=int(m.group(1)),int(m.group(2))
items=Image.open(R+'assets/sprites/items.png').convert('RGBA')
def cell(idx,w,h):
    x,y=(idx%16)*16,(idx//16)*16
    return items.crop((x,y,x+w,y+h))
D='core/src/main/assets/'
tome=(ax-1)+(ay-1)*16+23
cell(tome,14,16).save(D+'sprites/items/james_holy_tome.png')
cell((1-1)+(7-1)*16+1,15,15).save(D+'sprites/items/james_cudgel.png')
icons=Image.open(R+'assets/interfaces/hero_icons.png').convert('RGBA')
for name,i in dict(guiding_light=40,holy_weapon=41,holy_ward=42,holy_intuition=43,shield_of_light=44,sunray=46,cleanse=49,radiance=50,smite=54,lay_on_hands=55).items():
    x,y=(i%8)*16,(i//8)*16
    icons.crop((x,y,x+16,y+16)).save(D+f'interfaces/james_spell_{name}.png')
# runa de teleporte (arte própria): pedra com um portal gravado
r=Image.new('RGBA',(14,15),(0,0,0,0)); d=ImageDraw.Draw(r)
d.polygon([(4,0),(9,0),(12,3),(13,10),(10,14),(3,14),(0,10),(1,3)],fill=(88,90,112,255),outline=(26,24,40,255))
d.line((4,1,9,1),fill=(150,154,178,255)); d.line((2,4,1,9),fill=(122,126,150,255)); d.line((4,13,9,13),fill=(58,58,78,255))
d.ellipse((3,3,10,11),outline=(60,220,255,255)); d.ellipse((5,5,8,9),outline=(170,100,255,255))
for p in [(6,7),(7,7),(6,1),(7,12),(1,7),(12,7)]: d.point(p,(235,255,255,255))
r.save(D+'sprites/items/james_teleport_rune.png')
prev=Image.new('RGBA',(520,130),(52,54,62,255))
x=8
for f in ['sprites/items/james_teleport_rune.png','sprites/items/james_holy_tome.png','sprites/items/james_cudgel.png']:
    a=Image.open(D+f); a=a.resize((a.width*7,a.height*7),Image.NEAREST); prev.paste(a,(x,10),a); x+=a.width+20
for n in ['guiding_light','holy_weapon','smite']:
    a=Image.open(D+f'interfaces/james_spell_{n}.png').resize((48,48),Image.NEAREST); prev.paste(a,(x,30),a); x+=54
prev.save('/home/claude/previa_itens.png')
