#!/usr/bin/env python3
"""Importa os ícones dos poderes redesenhados (ex.: pelo Gemini) de volta para o jogo.

Entrada: uma imagem com a grade 10 colunas x 3 linhas, na ordem de ORDEM (a mesma da
folha 2_grade_16px.png). Pode vir ampliada e com borda/fundo: o script recorta a área
desenhada, divide em 10x3, reduz cada célula para 16x16 pela cor mais comum de cada
bloco e grava sprites/items/james_power_N.png.
Uso: python3 tools/import_poderes.py imagem.png [--cores 24] [--previa saida.png]
"""
import argparse, os
from collections import Counter
from PIL import Image, ImageEnhance

# (número do poder no Fists, nome), na ordem da grade
ORDEM = [(0, "Punho de Fogo"), (1, "Rajada"), (3, "Chute Tornado"), (6, "Onda Ancestral"), (8, "Aura Suprema"),
         (31, "Tiro Perfurante"), (35, "Flecha de Gelo"), (36, "Chuva de Flechas"), (37, "Flecha do Dragão"),
         (5, "Passo Sombra"), (7, "Lâmina Esmeralda"), (39, "Toque do Além"), (40, "Duplo Espectral"),
         (9, "Invocar Aliado"), (4, "Onda de Impacto"), (10, "Exército"), (33, "Pacto de Sangue"),
         (27, "Erguer Mortos"), (28, "Dreno"), (30, "Maldição"), (29, "Explosão de Ossos"), (34, "Ceifa"),
         (38, "Muro de Chamas"), (2, "Palma do Trovão"), (11, "Golpe de Gelo"), (14, "Nova de Gelo"),
         (41, "Muralha de Pedra"), (12, "Chuva de Meteoros"), (25, "Tempestade"), (13, "Buraco Negro")]
COLS, ROWS = 10, 3
OUT = os.path.join(os.path.dirname(__file__), '..', 'core', 'src', 'main', 'assets', 'sprites', 'items', 'james_power_%d.png')


def area(im):
    """caixa do que foi desenhado: ignora a cor da borda (a do canto)"""
    bg = im.getpixel((0, 0))
    w, h = im.size
    px = im.load()
    xs = [x for x in range(w) if any(abs(sum(px[x, y][:3]) - sum(bg[:3])) > 30 for y in range(0, h, 2))]
    ys = [y for y in range(h) if any(abs(sum(px[x, y][:3]) - sum(bg[:3])) > 30 for x in range(0, w, 2))]
    return (xs[0], ys[0], xs[-1] + 1, ys[-1] + 1) if xs and ys else (0, 0, w, h)


def _runs(v):
    out, s, p = [], None, None
    for i in v:
        if s is None:
            s = p = i
        elif i == p + 1:
            p = i
        else:
            out.append((s, p)); s = p = i
    if s is not None:
        out.append((s, p))
    return out


def cells(im):
    """quando a grade vem com faixas escuras entre os ícones: acha a caixa de cada um"""
    rgb = im.convert('RGB')
    w, h = rgb.size
    px = rgb.load()
    dark = lambda c: sum(c) < 70
    cols = [x for x in range(w) if sum(dark(px[x, y]) for y in range(0, h, 2)) > h / 2 * 0.9]
    rows = [y for y in range(h) if sum(dark(px[x, y]) for x in range(0, w, 2)) > w / 2 * 0.9]
    xs, ys = _runs(cols), _runs(rows)
    if len(xs) != COLS + 1 or len(ys) != ROWS + 1:
        return None
    return [(xs[cx][1] + 1, ys[cy][1] + 1, xs[cx + 1][0], ys[cy + 1][0]) for cy in range(ROWS) for cx in range(COLS)]


def reduce(cell):
    """16x16 pela cor mais comum de cada bloco (não borra como a média)"""
    w, h = cell.size
    out = Image.new('RGBA', (16, 16))
    for y in range(16):
        for x in range(16):
            box = cell.crop((x * w // 16, y * h // 16, max(x * w // 16 + 1, (x + 1) * w // 16), max(y * h // 16 + 1, (y + 1) * h // 16)))
            # o miolo do bloco, para não pegar a borda do pixel vizinho
            bw, bh = box.size
            box = box.crop((bw // 4, bh // 4, max(bw // 4 + 1, bw - bw // 4), max(bh // 4 + 1, bh - bh // 4)))
            out.putpixel((x, y), Counter(list(box.getdata())).most_common(1)[0][0])
    return out


def main():
    ap = argparse.ArgumentParser()
    ap.add_argument('imagem')
    ap.add_argument('--cores', type=int, default=10, help='cores por ícone depois de reduzir')
    ap.add_argument('--metodo', default='suave', choices=['suave', 'bloco'],
                    help='suave: arte em outra resolução (Gemini); bloco: grade exata de 16x16 ampliada')
    ap.add_argument('--previa', default=None)
    a = ap.parse_args()
    im = Image.open(a.imagem).convert('RGBA')
    boxes = cells(im)
    if boxes is None:
        im = im.crop(area(im))
        W, H = im.size
        boxes = [(cx * W // COLS, cy * H // ROWS, (cx + 1) * W // COLS, (cy + 1) * H // ROWS)
                 for cy in range(ROWS) for cx in range(COLS)]
    icons = []
    for i, (power, name) in enumerate(ORDEM):
        cell = im.crop(boxes[i])
        if a.metodo == 'bloco':
            icon = reduce(cell)
        else:
            #arte desenhada em outra resolução (Gemini): reduzir suave e depois limitar as cores
            icon = ImageEnhance.Contrast(cell.convert('RGB').resize((16, 16), Image.LANCZOS)).enhance(1.15)
        icon = icon.convert('RGB').quantize(colors=a.cores, method=Image.MEDIANCUT).convert('RGBA')
        for c in ((0, 0), (15, 0), (0, 15), (15, 15)):
            icon.putpixel(c, (0, 0, 0, 0))  # cantos arredondados como nos talentos do Shattered
        icon.save(OUT % power)
        icons.append(icon)
        print('ok', power, name)
    if a.previa:
        S = 8
        p = Image.new('RGBA', (COLS * 18 * S, ROWS * 18 * S), (30, 30, 30, 255))
        for i, icon in enumerate(icons):
            big = icon.resize((16 * S, 16 * S), Image.NEAREST)
            p.paste(big, ((i % COLS) * 18 * S + S, (i // COLS) * 18 * S + S), big)
        p.save(a.previa)


if __name__ == '__main__':
    main()
