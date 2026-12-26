#!/usr/bin/env python3
"""Forma de grama da Druida Elemental (James 26/12, no lugar da de raio): boneco, espinheiro do rastro e ícone do especial.

Cores do Shattered: grama-solar (seed_sungrass, terrain_features/sungrass) no corpo, para se destacar do cabelo verde-oliva;
Rot Lasher nos galhos e nos espinhos. As folhas do boneco partem da forma de gelo (mesmos tons, outra cor).
"""
import os
from PIL import Image
import make_prender as P

RAIZ = P.RAIZ
CHARS = os.path.join(RAIZ, "sprites/chars/")
# dos 7 tons da forma de gelo para os da grama-solar: roupa esmeralda escura, pele verde-limão clara
GRAMA = ["0b4a22", "156628", "0f8a35", "19b345", "a8ee5c", "cdf78a", "f2ffcf"]


def boneco(gelo, saida):
    im = Image.open(CHARS + gelo).convert("RGBA")
    neutro = Image.open(CHARS + gelo.replace("gelo", "ar")).convert("RGBA")
    px, ar = im.load(), neutro.load()
    # tons = pontos que mudam de uma forma para a outra (o cabelo, a folha e os olhos não mudam)
    tons = sorted({px[x, y][:3] for y in range(im.height) for x in range(im.width) if px[x, y][3] and px[x, y][:3] != ar[x, y][:3]},
                  key=lambda c: 0.3 * c[0] + 0.59 * c[1] + 0.11 * c[2])
    assert len(tons) == 7, (gelo, len(tons), tons)
    troca = {t: P.rgb(g)[:3] for t, g in zip(tons, GRAMA)}
    for y in range(im.height):
        for x in range(im.width):
            p = px[x, y]
            if p[3] and p[:3] in troca and p[:3] != ar[x, y][:3]:
                px[x, y] = troca[p[:3]] + (p[3],)
    im.save(CHARS + saida)


TW, TH = 16, 10
RAMOS = [[(1, 9), (3, 5), (6, 4), (9, 7), (10, 9)], [(6, 9), (8, 5), (11, 3), (14, 5), (14, 9)]]


def espinheiro(quanto, balanco=0):
    im = Image.new("RGBA", (TW, TH))

    def ponto(x, y, c):
        if 0 <= x < TW and 0 <= y < TH:
            im.putpixel((x, y), P.rgb(c))

    for r in RAMOS:
        pts = P.curva(r)
        cel = []
        for x, y in pts[:int(len(pts) * quanto)]:
            c = (round(x), round(y - (balanco if y < 6 else 0)))
            if not cel or cel[-1] != c:
                cel.append(c)
        for x, y in cel:
            for dx, dy in ((1, 0), (-1, 0), (0, 1)):
                ponto(x + dx, y + dy, "33391d")
        for i, (x, y) in enumerate(cel):
            ponto(x, y, "6a723d" if i % 4 == 0 else "98a355")
        # espinhos claros virados para fora
        for i, (x, y) in enumerate(cel):
            if i % 4 == 2 and y < 9:
                ponto(x + (-1 if i < len(pts) / 6 else 1), y - 1, "e4ecb0")
        if quanto >= 0.8 and len(cel) > 6:
            x, y = cel[len(cel) // 2]
            ponto(x, y - 1, "197b30")
            ponto(x + 1, y - 1, "00b33b")
    return im


def icone():
    """Espinheiro: as vinhas da Druida saindo do chão, com a grama-solar atrás"""
    im = Image.new("RGBA", (16, 16))
    sol = Image.open(os.path.join(RAIZ, "environment/terrain_features/sungrass.png")).convert("RGBA")
    # a sombra preta do desenho do chão não entra
    for y in range(16):
        for x in range(16):
            p = sol.getpixel((x, y))
            if p[3] > 100 and p[:3] != (0, 0, 0) and y >= 1:
                im.putpixel((x, y - 1), p)
    v = Image.open(os.path.join(RAIZ, "effects/james_vines.png")).convert("RGBA").crop((P.VW * 5, 0, P.VW * 6, P.VH))
    im.alpha_composite(v.crop((2, 0, 18, 10)), (0, 6))
    # contorno escuro, como os outros poderes
    out = Image.new("RGBA", (16, 16))
    for y in range(16):
        for x in range(16):
            if im.getpixel((x, y))[3]:
                continue
            if any(0 <= x + a < 16 and 0 <= y + b < 16 and im.getpixel((x + a, y + b))[3] for a, b in ((1, 0), (-1, 0), (0, 1), (0, -1))):
                out.putpixel((x, y), (16, 36, 20, 255))
    out.alpha_composite(im)
    return out


def main():
    boneco("james_hero_druid_gelo.png", "james_hero_druid_grama.png")
    boneco("james_druid_gelo.png", "james_druid_grama.png")
    f = [espinheiro(q) for q in (0.25, 0.5, 0.75, 1)] + [espinheiro(1, 1)]
    P.folha([f], TW, TH).save(os.path.join(RAIZ, "effects/james_thorns.png"))
    icone().save(os.path.join(RAIZ, "sprites/items/james_power_57.png"))


if __name__ == "__main__":
    main()
