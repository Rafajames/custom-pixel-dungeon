from PIL import Image, ImageDraw, ImageFont
import colorsys
A='/home/claude/custom-pixel-dungeon/core/src/main/assets/'
F=ImageFont.truetype('/usr/share/fonts/truetype/dejavu/DejaVuSans.ttf',26)
FS=ImageFont.truetype('/usr/share/fonts/truetype/dejavu/DejaVuSans.ttf',21)
FB=ImageFont.truetype('/usr/share/fonts/truetype/dejavu/DejaVuSans-Bold.ttf',36)
FH=ImageFont.truetype('/usr/share/fonts/truetype/dejavu/DejaVuSans-Bold.ttf',26)
def img(p): return Image.open(A+p).convert('RGBA')
def hero(n): return img(f'sprites/chars/{n}.png').crop((0,90,12,105))
def recolor(im, fn):
    out=im.copy()
    for y in range(im.height):
        for x in range(im.width):
            r,g,b,a=im.getpixel((x,y))
            if a:
                h,s,v=colorsys.rgb_to_hsv(r/255,g/255,b/255)
                h,s,v=fn(h*360,s,v,x,y)
                out.putpixel((x,y),tuple(int(c*255) for c in colorsys.hsv_to_rgb((h%360)/360,min(s,1),min(v,1)))+(a,))
    return out
def put(im,pts,c):
    for p in pts: im.putpixel(p,c+(255,))
def skin(h,s,v): return 15<h<40 and 0.2<s<0.65 and v>0.55

def necro():
    def f(h,s,v,x,y):
        if y<5 and s<0.2 and v>0.6: return 270,0.45,v*0.38   # capuz
        if skin(h,s,v): return 100,0.18,v
        if y>=7 and (h<20 or h>340) and s>0.5: return 275,0.6,v*0.6
        if y>=7 and 40<h<70: return 120,0.7,v
        return h,s,v
    im=recolor(hero('mage'),f); return im
def alq():
    def f(h,s,v,x,y):
        if h>300 or (h<5 and s>0.8): return 110,0.65,v*0.9   # máscara verde
        if y>=7 and s<0.2: return 28,0.65,v*0.85               # couro
        if y<5 and 20<h<50: return 20,0.5,v*0.6
        return h,s,v
    im=recolor(hero('rogue'),f); put(im,[(5,4),(8,4)],(120,230,255)); put(im,[(4,4),(6,4),(7,4),(9,4)],(60,50,40))
    put(im,[(2,10),(2,11),(1,11)],(90,230,90)); put(im,[(2,9)],(220,220,220)); return im
def eng():
    def f(h,s,v,x,y):
        if y<4 and 5<h<35 and s>0.6: return 48,0.9,min(1,v*1.25)  # capacete
        if y>=8 and (180<h<240 or s<0.25): return 25,0.75,v*0.8
        return h,s,v
    im=recolor(hero('warrior'),f); put(im,[(x,3) for x in range(3,10)],(90,70,30)); put(im,[(4,0),(5,0),(6,0),(7,0)],(255,214,40)); return im
def meta():
    def f(h,s,v,x,y):
        if 170<h<230: return 26,0.7,v*0.75 if y<9 else v*0.6
        return h,s,v
    im=recolor(hero('huntress'),f); put(im,[(2,0),(2,1),(9,0),(9,1)],(150,100,55)); return im
def crono():
    def f(h,s,v,x,y):
        if y<5 and s<0.2 and v>0.6: return 200,0.3,v
        if y>=7 and (h<20 or h>340) and s>0.5: return 185,0.75,v*0.85
        return h,s,v
    return recolor(hero('mage'),f)

CHARS=[
 ('1_necromante','Necromante',(150,90,200), necro(), [('Esqueleto servo',img('sprites/chars/skeleton.png').crop((0,0,12,15)))],
  [('Foice','james_vampire_scythe'),('Cajado','mages_staff'),('V. corrupção','wand_corruption'),('Adaga','dagger')],
  [('Erguer Mortos','inimigo morto vira servo'),('Dreno','rouba vida; usa o dano da sua arma'),('Explosão de Ossos','sacrifica um servo'),('Maldição','inimigo causa menos dano')],
  'Quanto melhor a arma, mais fortes os servos.'),
 ('2_alquimista','Alquimista',(90,190,90), alq(), [],
  [('Adaga','dagger'),('Bomba','bomb'),('Dardo','dart'),('Poção','potion_jade')],
  [('Frasco de Fogo','deixa o chão em chamas'),('Nuvem Tóxica','envenena uma área'),('Frasco de Gelo','congela um grupo'),('Elixir','cura e dá força')],
  'Dardos e bombas ganham os efeitos dos frascos.'),
 ('3_engenheiro','Engenheiro',(230,180,40), eng(), [('Torreta (provisória)',img('sprites/chars/dm100.png').crop((0,0,16,15)))],
  [('Martelo','war_hammer'),('Besta','crossbow'),('Kit','artifact_toolkit'),('Fragmentos','james_fragment')],
  [('Torreta','atira sozinha'),('Mina','explode quando pisam'),('Barreira','bloqueia o caminho'),('Conserto','recupera a armadura')],
  'A torreta herda o nível da arma e usa fragmentos.'),
 ('4_metamorfo','Metamorfo',(190,130,70), meta(), [('Lobo (provisório)',img('sprites/chars/gnoll.png').crop((0,0,12,15))),('Corvo (provisório)',img('sprites/chars/bat.png').crop((0,0,15,15)))],
  [('Manoplas','gauntlets'),('Lança','spear'),('Chicote','whip'),('Anel da força','ring_agate')],
  [('Forma de Lobo','ataca duas vezes'),('Forma de Urso','muita defesa'),('Forma de Corvo','voa sobre armadilhas'),('Rugido','assusta quem está perto')],
  'Como animal, o dano segue o nível da arma equipada.'),
 ('5_cronomante','Cronomante',(70,200,200), crono(), [],
  [('Katana','katana'),('Florete','rapier'),('V. de gelo','wand_frost'),('Ampulheta','artifact_hourglass')],
  [('Parar o Tempo','age sozinho por uns turnos'),('Retroceder','volta sua vida atrás'),('Lentidão','inimigos andam devagar'),('Golpe Duplo','a arma bate duas vezes')],
  'Os poderes repetem ou aceleram sua arma e varinha.'),
]
def scaled(im,h):
    k=h//max(im.size); return im.resize((im.width*k,im.height*k),Image.NEAREST)
def paste(c,im,cx,bottom):
    c.alpha_composite(im,(cx-im.width//2,bottom-im.height))
for fn,name,col,sp,pets,weapons,powers,note in CHARS:
    c=Image.new('RGBA',(720,820),(36,38,46,255)); d=ImageDraw.Draw(c)
    d.rectangle((0,0,719,7),fill=col)
    d.text((28,24),name,font=FB,fill=col)
    figs=[('Personagem',sp)]+pets
    step=720//len(figs)
    for i,(lab,im) in enumerate(figs):
        big=scaled(im,225 if i==0 else 160); cx=step*i+step//2
        paste(c,big,cx,310)
        d.text((cx,320),lab,font=FS,fill=(180,180,190),anchor='ma')
    d.text((28,368),'Armas e itens',font=FH,fill=(255,220,80))
    for i,(lab,p) in enumerate(weapons):
        cx=90+i*180
        d.rectangle((cx-55,408,cx+55,508),fill=(52,55,66),outline=(90,94,110))
        try: paste(c,scaled(img(f'sprites/items/{p}.png'),80),cx,498)
        except Exception: d.text((cx,445),'anel',font=F,fill=(255,220,80),anchor='ma')
        d.text((cx,516),lab,font=FS,fill=(220,220,225),anchor='ma')
    d.text((28,562),'Poderes (ideia)',font=FH,fill=(255,220,80))
    for i,(p,t) in enumerate(powers):
        y=602+i*38
        d.text((28,y),p,font=FH,fill=(235,235,240)); d.text((325,y+3),t,font=FS,fill=(180,180,190))
    d.line((28,764,692,764),fill=(90,94,110))
    d.text((28,778),note,font=FS,fill=col)
    c.save(f'/home/claude/{fn}.png')
