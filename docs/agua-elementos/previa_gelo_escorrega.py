src=open('/tmp/art/previa_cenas.py').read().split("import sys\nfor f")[0]
exec(src)
def run():
    g=base_grid()
    for y in range(TH):
        for x in range(TW):
            if g[y][x]=='water': g[y][x]='floor'
    s=Scene('GELO DA VARINHA: CHÃO ESCORREGADIO POR POUCO TEMPO',g,4)
    cx,cy=7,3; ice=[(x,y) for y in range(1,TH-1) for x in range(1,TW-1) if (x-cx)**2+(y-cy)**2<=5]
    # ratos: um congela; outro chega andando e escorrega
    walker=[10.0,5.0]; slid=False; out=[]; N2=110
    for t in range(N2):
        if 6<=t<12: k=(t-6)/5; s.dot(1*16+13+k*(6*16-5),3*16+8,(230,245,255),3,.3)
        if t>=12:
            for c in ice:
                if t==12+int(math.hypot(c[0]-cx,c[1]-cy)*3):
                    s.g[c[1]][c[0]]='ice'
                    for _ in range(3): s.dot(c[0]*16+s.rng.uniform(2,14),c[1]*16+s.rng.uniform(2,14),(240,250,255),3,.5)
        if t==85:
            for c in ice: s.g[c[1]][c[0]]='floor'
            for c in ice:
                for _ in range(2): s.dot(c[0]*16+s.rng.uniform(2,14),c[1]*16+s.rng.uniform(4,14),(200,230,255),2,.6,0,-10)
        # andar do rato até o gelo e escorregar
        if 30<=t<46: walker[0]-=1/8          # anda de 10 a 8
        if t==46: s.txt.append([8*16-6,5*16-20,'ESCORREGOU!',(160,220,255),1.4])
        if 46<=t<52: walker[0]-=1/6; walker[1]-=1/6   # desliza na diagonal
        acts=[(mage_frame(t,6),1*16+2,3*16+1)]
        fz=14<=t<80
        r=flip(fr(RAT,0 if fz else (t//6)%2,16,15)); r=tint(r,(150,210,255),.55) if fz else r
        acts.append((r,cx*16,cy*16+1))
        wr=flip(fr(RAT,6+(t//3)%5 if 30<=t<46 else (t//6)%2,16,15))
        if 46<=t<52: wr=wr.rotate(-20*(t-45))
        acts.append((wr,walker[0]*16,walker[1]*16+1))
        # brilho do gelo escorregadio (Speck.LIGHT do perigo de gelo)
        if 20<=t<85 and t%3==0:
            c=s.rng.choice(ice); s.dot(c[0]*16+s.rng.uniform(3,13),c[1]*16+s.rng.uniform(3,13),(255,255,255),2,.5)
        p=s.render(t,acts)
        d=ImageDraw.Draw(p); 
        if 20<=t<85: d.text((W*S-230,6),'gelo: %d turnos'%max(1,5-(t-20)//13),fill=(160,220,255),font=FONT)
        out.append(p)
    out[0].save('/tmp/art/previa-gelo-escorrega.gif',save_all=True,append_images=out[1:],duration=[70]*(N2-1)+[1300],loop=0)
    out[48].save('/tmp/p/ge.png')
run(); print('ok')
