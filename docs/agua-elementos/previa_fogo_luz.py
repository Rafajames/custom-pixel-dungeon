src=open('/tmp/art/previa_cenas.py').read().split("import sys\nfor f")[0]
exec(src)
def fogo_luz(lit_by_fire):
    g=base_grid()
    for y in range(TH):
        for x in range(TW):
            if g[y][x]=='water': g[y][x]='floor'
    title='COM A MUDANÇA: O FOGO ILUMINA ENQUANTO QUEIMA' if lit_by_fire else 'HOJE: ANDAR ESCURO, O FOGO NÃO ILUMINA'
    s=Scene(title,g,8); hero=(1,3); VIEW=2.5
    fire={}; rat=[9,4]; out=[]
    for t in range(N):
        if 6<=t<12:
            k=(t-6)/5; s.dot(1*16+13+k*(7*16-10),3*16+8,(255,170,60),4,.3)
        if t==12:
            for (x,y) in [(8,3),(9,3),(8,4),(7,3),(8,2),(9,2),(7,4)]: fire[(x,y)]=12+s.rng.randint(0,6)+40
        burning=[c for c,end in fire.items() if t<end]
        for c,end in fire.items():
            if t==end: s.g[c[1]][c[0]]='emb'
        for (x,y) in burning:
            for _ in range(2): s.dot(x*16+s.rng.uniform(1,15),y*16+s.rng.uniform(5,15),(238,119,34),4,.6,0,-30)
        acts=[(mage_frame(t,6),1*16+2,3*16+1)]
        if 12<=t<60 and t%2==0: rat[0]=9 if (t//10)%2==0 else 10
        acts.append((flip(fr(RAT,(t//6)%2,16,15)),rat[0]*16,rat[1]*16+1))
        page=s.render(t,acts)
        # escuridão
        arr=np.array(page).astype(float); body=arr[30:]
        yy,xx=np.mgrid[0:H,0:W]
        vis=np.clip((VIEW*16-np.hypot(xx-(hero[0]*16+8),yy-(hero[1]*16+8)))/10,0,1)
        if lit_by_fire and burning:
            fl=.9+.1*math.sin(t*1.7)
            for (x,y) in burning:
                d=np.hypot(xx-(x*16+8),yy-(y*16+8)); vis=np.maximum(vis,np.clip((2.2*16*fl-d)/12,0,1))
            warm=np.zeros((H,W,3))
            for (x,y) in burning:
                d=np.hypot(xx-(x*16+8),yy-(y*16+8)); warm+=np.array([60,25,0])*np.clip(1-d/40,0,1)[...,None]
        else: warm=0
        # o próprio fogo sempre aparece um pouco (brilho), o resto escuro
        vis=np.kron(vis,np.ones((S,S)))[...,None]
        w=np.kron(warm,np.ones((S,S,1))) if lit_by_fire and burning else 0
        body[:]=body*(0.12+0.88*vis)+w*vis
        out.append(Image.fromarray(np.clip(arr,0,255).astype('uint8')))
    return out
a=fogo_luz(False); b=fogo_luz(True); pages=[]
for i in range(N):
    P=Image.new('RGB',(a[0].width,a[0].height*2+6),(22,22,22)); P.paste(a[i],(0,0)); P.paste(b[i],(0,a[0].height+6)); pages.append(P)
pages[0].save('/tmp/art/previa-fogo-ilumina.gif',save_all=True,append_images=pages[1:],duration=[70]*(N-1)+[1300],loop=0)
pages[30].save('/tmp/p/fl.png'); print('ok')
