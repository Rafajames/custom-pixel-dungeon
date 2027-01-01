#!/usr/bin/env python3
"""Monta a página do visualizador de animações: junta modelo.html, esqueleto.js, golpes.js, roupas.json e as folhas do jogo num arquivo só.
Uso, na raiz do repositório: python3 tools/visualizador/monta.py SAIDA.html
Herói novo: a folha 'james_hero_*.png' que não estiver em roupas.json entra sozinha, só no modo "Desenho do jogo"."""
import base64
import glob
import io
import json
import os
import re
import sys

from PIL import Image

AQUI = os.path.dirname(os.path.abspath(__file__))
A = os.path.join(AQUI, '../../core/src/main/assets/')
CENAS = {'Esgoto': 'sewers', 'Prisão': 'prison', 'Cavernas': 'caves', 'Cidade': 'city', 'Salões': 'halls'}


def url(im):
    b = io.BytesIO()
    im.save(b, 'PNG', optimize=True)
    return 'data:image/png;base64,' + base64.b64encode(b.getvalue()).decode()


def ler(n):
    with open(os.path.join(AQUI, n), encoding='utf-8') as f:
        return f.read()


# a folha do Clérigo é a do Shattered (quadro 12x15, 21 por armadura): qual quadro dela vale para cada um dos 32 das nossas
CLERIGO = [0, 1, 0, 1, 2, 3, 4, 5, 6, 7, 2, 3, 8, 9, 10, 11, 12, 13, 14, 15, 15, 0, 0, 16, 17, 16, 17, 18, 18, 19, 20, 20]


def clerigo():
    """O Clérigo não foi redesenhado: as peças são recortadas do desenho original, armadura por armadura. Devolve a roupa e a folha 16x15."""
    im = Image.open(A + 'sprites/chars/james_cleric.png').convert('RGBA')
    folha = Image.new('RGBA', (512, 128))
    for n in range(8):
        for i, q in enumerate(CLERIGO):
            folha.paste(im.crop((q * 12, n * 15, q * 12 + 12, n * 15 + 15)), (i * 16 + 1, n * 15))

    def cor(x, y, n=0):
        r, g, b, a = im.getpixel((x, n * 15 + y))
        return '%02x%02x%02x' % (r, g, b) if a > 127 else None

    cores, linhas = {}, []
    for y in range(8):
        s = '.'
        for x in range(12):
            c = cor(x, y)
            s += '.' if c is None else cores.setdefault(c, chr(65 + len(cores)))
        linhas.append(s + '...')
    # ombros inteiros na primeira linha; nas outras, só o miolo (os braços ficam nas pontas)
    tronco = [[[x + 1, y, cor(x, y, n)] for y in range(8, 13) for x in (range(2, 10) if y == 8 else range(3, 9)) if cor(x, y, n)] for n in range(8)]
    cada = lambda x, y: [cor(x, y, n) for n in range(8)]
    luz = lambda c: sum(int(c[i:i + 2], 16) for i in (0, 2, 4))
    manga = [sorted((cor(1, 9, n), cor(2, 9, n)), key=luz) for n in range(8)]
    return {'id': 'cleric', 'nome': 'Clérigo', 'folha': 'james_cleric', 'corpo': 'padrao', 'recorte': tronco,
            'cabeca': {'linhas': linhas, 'cores': {v: k for k, v in cores.items()}}, 'tronco': [], 'pernas': 'pqB', 'arma': 'clava',
            'pal': {'1': 'ffdabf', '2': 'dcb497', '4': 'be7f59', 'p': cada(3, 13), 'q': cada(8, 13), 'B': cada(3, 14),
                    'm': [m[1] for m in manga], 'r': [m[1] for m in manga], 'D': [m[0] for m in manga]}}, folha


def main(saida):
    roupas = json.loads(ler('roupas.json'))
    cl, folha_cl = clerigo()
    roupas.insert(4, cl)
    tem = {r['folha'] for r in roupas}
    for f in sorted(glob.glob(A + 'sprites/chars/james_hero_*.png')):
        n = os.path.basename(f)[:-4]
        if n not in tem:
            roupas.append({'id': n[11:], 'nome': n[11:].replace('_', ' ').capitalize(), 'folha': n, 'soFolha': True})
    folhas = {r['id']: url(folha_cl if r['id'] == 'cleric' else Image.open(A + 'sprites/chars/' + r['folha'] + '.png').convert('RGBA')) for r in roupas}
    cenas = {}
    for nome, k in CENAS.items():
        t = Image.open(A + f'environment/REFERENCE_tiles_{k}.png').convert('RGBA')
        q = Image.new('RGBA', (32, 16))
        q.paste(t.crop((0, 0, 16, 16)), (0, 0))        # chão
        q.paste(t.crop((0, 112, 16, 128)), (16, 0))    # parede
        cenas[nome] = url(q)
    ids = re.findall(r"\['(\w+)', '[^']+', '\w+'", ler('golpes.js').split('const ARMAS')[1].split('].map(')[0])
    itens = {i: url(Image.open(A + f'sprites/items/{i}.png').convert('RGBA')) for i in ids}
    rato = url(Image.open(A + 'sprites/chars/rat.png').convert('RGBA').crop((0, 0, 16, 15)))
    grande = url(Image.open(os.path.join(AQUI, 'grande/lutador_meio.png')))
    dados = 'const GRANDE = ' + json.dumps(grande) + ';\nconst ROUPAS = ' + json.dumps(roupas, ensure_ascii=False, separators=(',', ':')) + ';\nconst FOLHAS = ' + json.dumps(folhas) + \
            ';\nconst CENAS = ' + json.dumps(cenas, ensure_ascii=False) + \
            ';\nconst ITENS = ' + json.dumps(itens) + ';\nconst RATO = ' + json.dumps(rato) + ';'
    h = ler('modelo.html').replace('/*DADOS*/', dados).replace('/*ESQUELETO*/', ler('esqueleto.js') + ler('golpes.js') + ler('grande/grande.js'))
    with open(saida, 'w', encoding='utf-8') as f:
        f.write(h)
    print(saida, len(h) // 1024, 'KB,', len(roupas), 'heróis')


if __name__ == '__main__':
    main(sys.argv[1])
