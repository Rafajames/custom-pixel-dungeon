#!/usr/bin/env python3
"""Personagens novos sobre o corpo dos originais (mesmas roupas), com cabeça, armadura de classe
e adereços próprios, em quadros de 16x15. Rodar na raiz do repositório.
Sem armas (como os originais); o livro de leitura vem de make_sprites.py."""
from PIL import Image
D='core/src/main/assets/sprites/chars/'
OUT=D
def h(s): return tuple(int(s[i:i+2],16) for i in (0,2,4))
def cmap(src,dst): return {h(a):h(b) for a,b in zip(src.split(),dst.split())}
ROGUE_HAIR='85490c ab5e10 623709 b88837 d19b3f'
HUNT_HAIR='c8ba23 9e791c e2da5f f9ed43'
DUE_HAIR='1f131a 271a23 190e14 0f070b'
DUE_SKIN='734e4d 5f3a34 2c1b13 6c4540 351c15 4e2e23'
WAR_HAIR='be390c 97310d dc7937 752b0e ad693c c4703a'
MAGE_HAIR='f3f3f4 e8e8e9 ced1d2 a6abad 6d7477'
SKIN='ffdabf dcb497 be7f59 b89778 855938 ffba8f'
C={ # base, trocas de cor, olhos, armadura final (escuro->claro)
 'fighter':('rogue', {**cmap(ROGUE_HAIR,'14121c 221f30 0c0b12 2c2840 3a3552')}, None, ('3a0a0a','8c1a1a','d83a2a')),
 'archer':('huntress', {**cmap(HUNT_HAIR,'a47cd0 7a56a8 c8a8ec dcc4fa')}, '1c6a3a', ('12301a','2c6a34','6cb45a')),
 'spectral':('huntress', {**cmap(HUNT_HAIR,'c8d8e8 a4b8d0 e4f0fa f4faff'), **cmap(SKIN,'dce8f0 c0d0e0 9cb0c4 b4c4d8 8496ac d0deea')}, '1ea8f0', ('14285a','2c58a8','80b8f0')),
 'summoner':('duelist', {**cmap(DUE_HAIR,'6a2a88 8438a4 521e6c 3c1450'), **cmap(DUE_SKIN,'ffdabf dcb497 855938 ffdabf b89778 be7f59')}, None, ('2c0e44','5e2488','a860d0')),
 'elemental':('warrior', {**cmap(WAR_HAIR,'ff8a14 e84a0c ffd23c c42a08 ff6a10 ffa81c')}, None, ('5a1406','c0400c','ffa020')),
 'necromancer':('mage', {**cmap(MAGE_HAIR,'3a4a40 303e36 26322c 1a241f 101814'), **cmap(SKIN,'8a9488 6e786c 545e52 7c867a 3a4238 7c867a')}, '38d85c', ('0c140e','24342a','55705c')),
}
# roupa inicial (linha 0) igual a arte: rampa de cima, rampa de baixo, corte em linhas abaixo dos olhos
O={
 'fighter':(('a8480c','e07818','ffa83c'),('5a5e66','8a8e96','b4b8c0'),7),
 'archer':(('12301a','2a5a2e','4e8a44'),('12301a','2a5a2e','4e8a44'),99),
 'spectral':(('0e1834','1c3470','34589c'),('0e1834','1c3470','34589c'),99),
 'summoner':(('2a0c40','521e7c','7c3cac'),('2a0c40','521e7c','7c3cac'),99),
 'elemental':(('201010','3c1c14','5e2a1a'),('201010','3c1c14','5e2a1a'),99),
 'necromancer':(('080e0a','14201a','24382a'),('080e0a','14201a','24382a'),99),
}
def eyes(f):
    for y in range(2,13):
        for x in range(0,9):
            if all(f.getpixel((i,y))==(0,0,0,255) for i in (x,x+3)) and f.getpixel((x+1,y))!=(0,0,0,255): return x,y
def put(f,x,y,c):
    if 0<=x<12 and 0<=y<15: f.putpixel((x,y),h(c)+(255,))
def op(f,x,y): return 0<=x<12 and 0<=y<15 and f.getpixel((x,y))[3]>0
def build(name):
    base,cm,eye,ramp=C[name]
    src=Image.open(D+base+'.png').convert('RGBA')
    out=src.copy()
    skin={cm.get(h(c),h(c)) for c in (DUE_SKIN if base=='duelist' else SKIN).split()}
    row0={p[:3] for p in src.crop((0,0,256,15)).getdata() if p[3]}
    row5={p[:3] for p in src.crop((0,75,256,90)).getdata() if p[3]}
    armor=row5-row0
    # roupa da linha 0 = pixels que mudam na linha 1 (troca de armadura), fora pele e preto
    skin0={h(c) for c in (DUE_SKIN if base=='duelist' else SKIN).split()}
    cl=set()
    for yy in range(15):
        for xx in range(src.width):
            a=src.getpixel((xx,yy)); b=src.getpixel((xx,yy+15))
            if a[3] and a[:3]!=b[:3] and a[:3] not in skin0 and a[:3]!=(0,0,0): cl.add(a[:3])
    sk=sorted(skin0,key=lambda c:.3*c[0]+.59*c[1]+.11*c[2])
    cloth=sorted(cl,key=lambda c:.3*c[0]+.59*c[1]+.11*c[2])
    top,bot,cut=O[name]
    lum=lambda c:.3*c[0]+.59*c[1]+.11*c[2]
    ranked=sorted(armor,key=lum)
    for row in range(src.height//15):
        sr=5 if row==6 else row
        for col in range(src.width//12):
            box=(col*12,sr*15,col*12+12,sr*15+15)
            raw=src.crop(box)
            if raw.getbbox() is None: continue
            e=eyes(raw)
            f=raw.copy()
            for y in range(15):
                for x in range(12):
                    p=raw.getpixel((x,y))
                    if not p[3]: continue
                    c=cm.get(p[:3],p[:3])
                    if row==0 and p[:3] in cloth and p[:3]!=src.getpixel((col*12+x,15+y))[:3]:
                        rp=bot if (e and y>=e[1]+cut) else top
                        c=h(rp[min(2,cloth.index(p[:3])*3//len(cloth))])
                    elif row==0 and e and y>=e[1]+3 and p[:3] in skin0:   # corpo sem roupa vira a roupa da arte
                        xs0=[i for i in range(12) if raw.getpixel((i,y))[3]]
                        k=min(2,sk.index(p[:3])*3//len(sk))
                        if name!='fighter': c=h(top[k] if y<e[1]+cut else bot[k])
                        elif y>=e[1]+cut: c=h(bot[k])
                        elif x in (xs0[0],xs0[1],xs0[-1],xs0[-2]): c=h(top[k])
                    if row==6 and p[:3] in armor:
                        c=h(ramp[min(2,ranked.index(p[:3])*3//len(ranked))])
                    f.putpixel((x,y),c+(p[3],))
            if e:
                ex,ey=e
                if eye:
                    put(f,ex,ey,eye); put(f,ex+3,ey,eye)
                if name=='fighter':
                    for x in range(12):
                        if op(f,x,ey-2): put(f,x,ey-2,'d82a2a')
                    put(f,ex-4,ey-1,'d82a2a'); put(f,ex-5,ey,'a01c1c')
                if name=='archer':
                    skinc='%02x%02x%02x'%h('dcb497')
                    put(f,ex-3,ey,skinc); put(f,ex-4,ey-1,'ffdabf'); put(f,ex-3,ey+1,'be7f59')
                if name=='necromancer':
                    for x in range(12):
                        if op(f,x,ey-1): put(f,x,ey-1,'1a241f')
                    for y in (ey,ey+1,ey+2): put(f,ex+5,y,'26322c')
                if name=='summoner':
                    for x in range(12):
                        if op(f,x,ey-2): put(f,x,ey-2,'e0b840')
                if name=='summoner':                      # barba verde
                    for x in range(ex,ex+4):
                        if op(f,x,ey+2): put(f,x,ey+2,'2e8a3c')
                    for x in range(ex+1,ex+3):
                        if op(f,x,ey+3): put(f,x,ey+3,'1e6a2c')
                if row==0:
                    for y in range(ey+4,15):
                        xs=[x for x in range(12) if raw.getpixel((x,y))[3]]
                        if not xs: continue
                        if name=='fighter' and y==ey+cut-1:
                            for x in xs: put(f,x,y,'16141a')
                        if name=='elemental' and y in (ey+6,ey+8):
                            for x in xs[1::2]: put(f,x,y,'ff7a14')
                if row==6:
                    body=lambda x,y:op(f,x,y)
                    if name in ('archer','spectral','summoner','necromancer'):
                        cape={'archer':'1c4a24','spectral':'1e3c80','summoner':'401660','necromancer':'18221c'}[name]
                        for y in range(ey+4,min(14,ey+10)):
                            xs=[x for x in range(12) if raw.getpixel((x,y))[3]]
                            if xs:
                                put(f,xs[0]-1,y,cape)
                    for y in range(ey+4,15):
                        xs=[x for x in range(12) if raw.getpixel((x,y))[3]]
                        if not xs: continue
                        if name=='fighter' and y in (ey+6,ey+7):
                            for x in (xs[0],xs[-1]): put(f,x,y,'f0f0f0')
                        if name=='elemental' and y in (ey+8,ey+9):
                            for x in xs[::2]: put(f,x,y,'ffd23c')
                        if name=='necromancer' and y in (ey+5,ey+7):
                            for x in range(ex,ex+3):
                                if op(f,x,y): put(f,x,y,'d8d8c0')
                        if name=='summoner' and y==ey+7:
                            for x in xs[1:-1]: put(f,x,y,'e0b840')
                        if name=='spectral' and y==ey+7:
                            for x in xs[1:-1]: put(f,x,y,'a0f0ff')
                        if name=='archer' and y==ey+7:
                            for x in xs[1:-1]: put(f,x,y,'a87838')
            out.paste(f,(col*12,row*15))
    return out


import sys, importlib.util
spec=importlib.util.spec_from_file_location('old','tools/make_sprites.py')
sys.dont_write_bytecode=True
old=importlib.util.module_from_spec(spec); spec.loader.exec_module(old)
def P(img,x,y,c):
    if 0<=x<16 and 0<=y<15: img.putpixel((x,y),h(c)+(255,))
def accessories(name,img,X,ey):
    R=lambda y,a,b,c:[P(img,x,y,c) for x in range(a,b+1)]
    if name=='fighter':
        for dx,dy in ((-2,-3),(0,-4),(2,-3),(3,-4),(5,-3),(1,-3),(-1,-3),(4,-3)): P(img,X+dx,ey+dy,'14121c')
    if name=='archer':
        for y,a,b in ((ey-4,0,1),(ey-3,-2,3)): R(y,X+a,X+b,'28602c')
        P(img,X+1,ey-4,'7cc864')
    if name=='spectral':
        R(ey-4,X-1,X+3,'fade8c'); R(ey-3,X-2,X+4,'aa2832'); R(ey-2,X-5,X+7,'e2be68')
        P(img,X-5,ey-2,'b4883e'); P(img,X+7,ey-2,'b4883e')
        R(ey+4,X-2,X+3,'3a80d4')
    if name=='summoner':
        for dx,dy,c in ((-3,-2,'c3a578'),(-4,-3,'fae6be'),(-5,-3,'fae6be'),(-5,-4,'fae6be'),(5,-2,'c3a578'),(6,-3,'fae6be'),(6,-4,'fae6be')): P(img,X+dx,ey+dy,c)
    if name=='elemental':
        for dx,dy,c in ((-2,-4,'ffb428'),(0,-4,'fff078'),(1,-3,'fff078'),(2,-4,'ffb428'),(4,-4,'fff078'),(-3,-3,'f06414'),(4,-3,'ffb428')): P(img,X+dx,ey+dy,c)
    if name=='necromancer':
        R(ey-3,X-1,X+2,'303e36'); P(img,X-1,ey-4,'303e36'); P(img,X-2,ey-4,'26322c')
def full(name,narrow):
    out=Image.new('RGBA',(512,128),(0,0,0,0))
    base=C[name][0]
    src=Image.open(D+base+'.png').convert('RGBA')
    c=old.CHARS[name]; colors={**c['pal']}; colors.setdefault('B',(112,80,40))
    top=lambda i:src.crop((i*12,45,i*12+12,60)).getbbox()[1]
    for tier in range(8):
        for i in range(21):
            img=Image.new('RGBA',(16,15),(0,0,0,0))
            img.alpha_composite(narrow.crop((i*12,tier*15,i*12+12,tier*15+15)),(2,0))
            if not 8<=i<=12:
                raw=src.crop((i*12,tier*15,i*12+12,tier*15+15))
                e=eyes(raw); dy=max(0,top(i)-top(0))
                ex,ey=e if e else (6,4+dy)
                accessories(name,img,ex+2,ey)
                if i in (19,20):                          # sem arma: so o livro quando le
                    cover={'C':old.rgb(c['book']),'P':(232,222,190),'y':(240,190,62),'k':old.K}
                    rows=['kkkkkkkk','kCCkCCCk','kCykCyCk','kCCkCCCk','kPPkPPPk'] if i==19 else ['kkkkkkkk','kPPkPPPk','kPPkPPPk','kCCkCCCk','kkkkkkkk']
                    old.draw(img,[(8+j,'....'+r+'....') for j,r in enumerate(rows)],cover)
            out.paste(img,(i*16,tier*15))
    out.save(OUT+'james_'+name+'.png')
    return out
for n in C:
    if n=='archer': continue   # o Besteiro (classe ARCHER) vem de tools/make_besteiro.py
    full(n,build(n))
