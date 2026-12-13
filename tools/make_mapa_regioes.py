"""Máscara das regiões do mapa-múndi (menu dos andares).

Lê docs/regioes/mapa-mundo.jpg e grava core/src/main/assets/interfaces/james_mapa_regioes.png
em 1/4 do tamanho: vermelho = número da região x 40 (1 a 5), mar transparente.
O jogo usa para escurecer as regiões ainda fechadas.
"""
from PIL import Image

SRC = "docs/regioes/mapa-mundo.jpg"
OUT = "core/src/main/assets/interfaces/james_mapa_regioes.png"
STEP = 4

# pontos que puxam cada pedaço de terra para a sua região (coordenadas do mapa 832x1248)
SEEDS = {
    1: [(150, 900), (250, 1050), (150, 1050), (330, 800), (300, 950), (120, 1120), (330, 1120), (250, 850)],
    2: [(550, 950), (650, 1050), (500, 1100), (700, 900), (460, 980), (600, 1150), (480, 880)],
    3: [(600, 650), (700, 750), (500, 760), (650, 580), (560, 820), (450, 700), (740, 640), (445, 680)],
    4: [(250, 500), (150, 550), (400, 450), (300, 620), (450, 520), (100, 480), (200, 700), (350, 700), (300, 400), (390, 600), (420, 585)],
    5: [(200, 200), (450, 200), (650, 250), (350, 300), (600, 330), (150, 300), (700, 130), (550, 80), (400, 130), (250, 130)],
}


def main():
    im = Image.open(SRC).convert("RGB")
    w, h = im.size[0] // STEP, im.size[1] // STEP
    small = im.resize((w, h), Image.BOX).load()
    out = Image.new("RGBA", (w, h))
    o = out.load()
    for y in range(h):
        for x in range(w):
            r, g, b = small[x, y]
            if b > r + 25 and b >= g - 5 and not (r > 170 and g > 170):
                continue  # mar
            X, Y = x * STEP + STEP // 2, y * STEP + STEP // 2
            best = min(((X - sx) ** 2 + (Y - sy) ** 2, k) for k, pts in SEEDS.items() for sx, sy in pts)[1]
            o[x, y] = (best * 40, 0, 0, 255)
    out.save(OUT)


if __name__ == "__main__":
    main()
