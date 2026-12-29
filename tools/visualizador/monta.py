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


def main(saida):
    roupas = json.loads(ler('roupas.json'))
    tem = {r['folha'] for r in roupas}
    for f in sorted(glob.glob(A + 'sprites/chars/james_hero_*.png')):
        n = os.path.basename(f)[:-4]
        if n not in tem:
            roupas.append({'id': n[11:], 'nome': n[11:].replace('_', ' ').capitalize(), 'folha': n, 'soFolha': True})
    folhas = {r['id']: url(Image.open(A + 'sprites/chars/' + r['folha'] + '.png').convert('RGBA')) for r in roupas}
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
    dados = 'const ROUPAS = ' + json.dumps(roupas, ensure_ascii=False, separators=(',', ':')) + ';\nconst FOLHAS = ' + json.dumps(folhas) + \
            ';\nconst CENAS = ' + json.dumps(cenas, ensure_ascii=False) + \
            ';\nconst ITENS = ' + json.dumps(itens) + ';\nconst RATO = ' + json.dumps(rato) + ';'
    h = ler('modelo.html').replace('/*DADOS*/', dados).replace('/*ESQUELETO*/', ler('esqueleto.js') + ler('golpes.js'))
    with open(saida, 'w', encoding='utf-8') as f:
        f.write(h)
    print(saida, len(h) // 1024, 'KB,', len(roupas), 'heróis')


if __name__ == '__main__':
    main(sys.argv[1])
