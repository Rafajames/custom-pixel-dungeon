src=open('/tmp/art/previa_cenas.py').read().split("import sys\nfor f")[0]
exec(src)
def scene(kind):
    g=base_grid()
    for y in range(TH):
        for x in range(TW):
            if g[y][x]=='water': g[y][x]='floor'
    title={'luz':'LUZ PRISMÁTICA (JÁ É ASSIM): ILUMINA O CAMINHO E AUMENTA A VISÃO','fogo':'FOGO (PROPOSTA): ILUMINA O CAMINHO E A ÁREA ENQUANTO QUEIMA'}[kind]
    s=Scene(title,g,9); hero=(1,3); out=[]; mapped=set(); fire={}; rat=(9,5)
    path=[(x,3) for x in range(2,TW-1)]
    yy,xx=np.mgrid[0:H,0:W]
    for t in range(N):
        head=None
        if 6<=t<14:
            k=(t-6)/7; head=1*16+13+k*((TW-2)*16-14) if kind=='fogo' else 999
            for c in path:
                if c[0]*16<=head:
                    for dx in(-1,0,1):
                        for dy in(-1,0,1): mapped.add((c[0]+dx,c[1]+dy))
            if kind=='luz' and t==6:
                for c in path:
                    if True: 
                        for _ in range(2): s.dot(c[0]*16+s.rng.uniform(2,14),c[1]*16+s.rng.uniform(2,14),s.rng.choice([(255,80,80),(255,220,80),(80,255,120),(80,160,255),(220,100,255)]),3,.5)
            else:
                for j in range(4): s.dot(head-j*3,3*16+8+s.rng.uniform(-1,1),(255,170,60),4,.4)
        if kind=='fogo' and t==14:
            for (x,y) in [(10,3),(9,3),(10,2),(10,4),(9,4)]: fire[(x,y)]=14+40+s.rng.randint(0,8)
        burning=[c for c,e in fire.items() if t<e]
        for c,e in fire.items():
            if t==e: s.g[c[1]][c[0]]='emb'
        for (x,y) in burning:
            for _ in range(2): s.dot(x*16+s.rng.uniform(1,15),y*16+s.rng.uniform(5,15),(238,119,34),4,.6,0,-30)
        view=2.5
        if kind=='luz' and t>=8: view=2.5+min(1,(t-8)/6)*3.5
        vis=np.clip((view*16-np.hypot(xx-(hero[0]*16+8),yy-(hero[1]*16+8)))/10,0,1)
        warm=np.zeros((H,W,3))
        if kind=='luz' and 6<=t<16:
            f=1-(t-6)/10; x0=1*16+13; x1=(TW-1)*16
            band=np.clip((22-np.abs(yy-(3*16+8)))/10,0,1)*((xx>=x0)&(xx<=x1))*f
            vis=np.maximum(vis,band); warm+=np.array((255,255,230))*.3*band[...,None]
        if kind=='fogo' and 6<=t<22:
            hx=1*16+13+min(1,(t-6)/7)*((TW-2)*16-14); f=1 if t<14 else 1-(t-14)/8
            band=np.clip((22-np.abs(yy-(3*16+8)))/10,0,1)*((xx>=1*16+13)&(xx<=hx))*f
            vis=np.maximum(vis,band); warm+=np.array((255,150,50))*.3*band[...,None]
        for (x,y) in burning:
            fl=.9+.1*math.sin(t*1.7+x); d=np.hypot(xx-(x*16+8),yy-(y*16+8))
            l=np.clip((2.2*16*fl-d)/12,0,1); vis=np.maximum(vis,l); warm+=np.array([60,25,0])*np.clip(1-d/40,0,1)[...,None]
        mm=np.zeros((H,W))
        for (x,y) in mapped:
            if 0<=x<TW and 0<=y<TH: mm[y*16:y*16+16,x*16:x*16+16]=1
        rvis=vis[rat[1]*16+8,rat[0]*16+8]>.5
        acts=[(mage_frame(t,6),1*16+2,3*16+1)]
        if rvis: acts.append((flip(fr(RAT,(t//6)%2,16,15)),rat[0]*16,rat[1]*16+1))
        def beam(im,t=t):
            if kind=='luz' and 6<=t<12:
                a=int(255*(1-(t-6)/6)); d=ImageDraw.Draw(im); y=3*16+8
                d.line([(1*16+13,y),((TW-1)*16,y)],fill=(255,255,200,a),width=4); d.line([(1*16+13,y),((TW-1)*16,y)],fill=(255,255,255,a),width=2)
        page=s.render(t,acts,beam)
        arr=np.array(page).astype(float); body=arr[30:]
        V=np.kron(vis,np.ones((S,S)))[...,None]; M=np.kron(mm,np.ones((S,S)))[...,None]; Wm=np.kron(warm,np.ones((S,S,1)))
        grey=body.mean(axis=2,keepdims=True)
        memory=(grey*.75+body*.25)*.42
        body[:]=(body+Wm)*V + (1-V)*(memory*M + body*.07*(1-M))
        out.append(Image.fromarray(np.clip(arr,0,255).astype('uint8')))
    return out
a=scene('luz'); b=scene('fogo'); pages=[]
for i in range(N):
    P=Image.new('RGB',(a[0].width,a[0].height*2+6),(22,22,22)); P.paste(a[i],(0,0)); P.paste(b[i],(0,a[0].height+6)); pages.append(P)
pages[0].save('/tmp/art/previa-caminho-luz-fogo.gif',save_all=True,append_images=pages[1:],duration=[70]*(N-1)+[1300],loop=0)
pages[11].save('/tmp/p/c11.png'); pages[35].save('/tmp/p/c35.png'); print('ok')
