"""Gera a folha da Cópia do Pacto: o mesmo desenho do Invocador com os olhos vermelhos.

Os olhos são os pixels pretos da face (x 6-11, y 3-5 de cada quadro 16x15; na queda, os da cabeça caindo). Rodar na raiz do repositório:
    python3 tools/make_copia_olhos.py
"""
from PIL import Image
import os

ORIGEM = 'core/src/main/assets/sprites/chars/james_hero_summoner.png'
DESTINO = 'core/src/main/assets/sprites/chars/copia/james_hero_summoner_olhos.png'
VERMELHO = (255, 0, 0, 255)
QUADRO_W, QUADRO_H = 16, 15

def main():
    im = Image.open(ORIGEM).convert('RGBA')
    px = im.load()
    trocados = 0
    for y in range(im.height):
        for x in range(im.width):
            #na queda (quadros 12 a 16) só sobra a cabeça, que vai descendo
            queda = x // QUADRO_W in range(12, 17)
            if queda or (x % QUADRO_W in range(6, 12) and y % QUADRO_H in range(3, 6)):
                r, g, b, a = px[x, y]
                if a and (r, g, b) == (0, 0, 0):
                    px[x, y] = VERMELHO
                    trocados += 1
    os.makedirs(os.path.dirname(DESTINO), exist_ok=True)
    im.save(DESTINO)
    print('olhos trocados:', trocados, '->', DESTINO)

if __name__ == '__main__':
    main()
