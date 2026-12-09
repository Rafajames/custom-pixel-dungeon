src=open('/tmp/art/previa_cenas.py').read().split("import sys\nfor f")[0]
exec(src)
RUB=Image.open(A+'environment/custom_tiles/james_rubble_0.png').convert('RGBA')
rub=[RUB.crop((0,0,16,16)),RUB.crop((16,0,32,16))]
def parede():
    g=base_grid()
    for y in range(TH):
        for x in range(TW):
            if g[y][x]=='water': g[y][x]='floor'
    g[1][6]=g[1][7]='wall'; g[1][8]='wall'; g[2][7]='wall'   # parede interna perto do alvo
    s=Scene('CAJADO DE FOGO +15: A EXPLOSÃO RACHA AS PAREDES (CONTINUAM SÓLIDAS)',g,5)
    cx,cy,R=7,3,3; broken={}
    rats=[(7,3),(8,4)]; out=[]
    for t in range(N):
        if 6<=t<12:
            k=(t-6)/5; s.dot(1*16+13+k*(6*16-10),3*16+8,(255,170,60),4,.3)
        if t==12:
            for y in range(TH):
                for x in range(TW):
                    if g[y][x]=='wall' and (x-cx)**2+(y-cy)**2<=R*R and 0<x<TW-1 and 0<y<TH-1:
                        broken[(x,y)]=12+int(math.hypot(x-cx,y-cy)*2)
            for _ in range(40):
                a=s.rng.uniform(0,6.28); sp=s.rng.uniform(20,90)
                s.dot(cx*16+8,cy*16+8,(255,200,90),8,.5,math.cos(a)*sp,math.sin(a)*sp)
            s.txt.append([cx*16,cy*16-4,'-40',(255,230,90),1.2])
        if 12<=t<60:
            for y in range(TH):
                for x in range(TW):
                    if g[y][x]=='floor' and (x-cx)**2+(y-cy)**2<=(R-1)**2 and s.rng.random()<.35:
                        s.dot(x*16+s.rng.uniform(1,15),y*16+s.rng.uniform(6,15),(238,119,34),4,.6,0,-30)
        for (x,y),tb in broken.items():
            if t==tb:
                for _ in range(10): s.dot(x*16+s.rng.uniform(2,14),y*16+s.rng.uniform(2,14),(110,110,105),3,.9,s.rng.uniform(-30,30),s.rng.uniform(-60,-10),add=False)
                for _ in range(2): s.puff(x,y,1)
        def overlay(im,t=t):
            for (x,y),tb in broken.items():
                if t>=tb: im.paste(rub[(x*7+y)%2],(x*16,y*16))
            if 12<=t<16:
                d=ImageDraw.Draw(im); r=(t-11)*12; d.ellipse([cx*16+8-r,cy*16+8-r,cx*16+8+r,cy*16+8+r],outline=(255,240,200,180),width=2)
        acts=[(mage_frame(t,6),1*16+2,3*16+1)]
        for i,(x,y) in enumerate(rats):
            if t>=12:
                k=min(1,(t-12)/5); dx=1 if x>=cx else -1
                r=flip(fr(RAT,11+min(3,(t-12)//4),16,15)) if t<40 else None
                if r: acts.append((tint(r,(255,120,40),.35),x*16+dx*16*k,y*16+1))
            else: acts.append((flip(fr(RAT,(t//6)%2,16,15)),x*16,y*16+1))
        out.append(s.render(t,acts,overlay))
    save(out,'previa-parede-rachada')
parede(); print('ok')
