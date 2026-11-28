#!/usr/bin/env python3
"""Cria os personagens novos a partir das folhas originais: mesmo corpo e traço,
mudando cabelo, pele e detalhes do rosto. Rodar na raiz do repositório."""
from PIL import Image, ImageDraw

D = 'core/src/main/assets/sprites/chars/'
W, H = 12, 15
FRAMES, TIERS = 21, 7
DEATH = range(8, 13)   # caveira: não muda

def h(s):
    return tuple(int(s[i:i+2], 16) for i in (0, 2, 4)) + (255,)

# cores de cabelo de cada folha original, da mais clara para a mais escura
HAIR = {
    'warrior':  ['dc7937', 'c4703a', 'ad693c', 'be390c', '97310d', '752b0e'],
    'mage':     ['f3f3f4', 'e8e8e9', 'ced1d2', 'a6abad', '6d7477'],
    'rogue':    ['d19b3f', 'b88837', 'ab5e10', '85490c', '623709'],
    'huntress': ['f9ed43', 'e2da5f', 'c8ba23', '9e791c'],
    'duelist':  ['271a23', '1f131a', '190e14', '0f070b'],
}
LIGHT_SKIN = ['ffdabf', 'ffba8f', 'dcb497', 'b89778', 'be7f59', '855938']
DARK_SKIN = ['734e4d', '6c4540', '5f3a34', '4e2e23', '351c15', '2c1b13']

NEW = {
    'fighter':   dict(base='rogue', hair=['4a4650', '3a363f', '2e2b33', '232028', '17151b']),
    'archer':    dict(base='huntress', hair=['e9dcff', 'c3a4f0', '9a72d8', '6b479f']),
    'spectral':  dict(base='duelist', hair=['f4fbff', 'd5e8f2', 'a9c6d8', '7494ab'],
                      skin=['d9e2e8', 'cbd5dd', 'b6c2cc', '99a7b3', '7b8995', '606d79']),
    'summoner':  dict(base='mage', hair=['5f9a68', '4b8256', '3a6a45', '2a5034', '1b3724']),
    'elemental': dict(base='warrior', hair=['ffd23a', 'ffab1f', 'ff8c12', 'ff5a0a', 'd93606', '991f04'],
                      skin=['e8ac80', 'e09a6e', 'c4895f', 'a8714c', '97593a', '6b3c24']),
}

def eyes(f):
    for y in range(9):
        xs = [x for x in range(W) if f.getpixel((x, y)) == (0, 0, 0, 255)]
        if len(xs) >= 2:
            return y, xs[0], xs[-1]
    return None

def opaque(f, x, y):
    return 0 <= x < W and 0 <= y < H and f.getpixel((x, y))[3] > 0

def modify(kind, frame):
    cfg = NEW[kind]
    f = frame.copy()
    found = eyes(frame)
    if found:
        ey, ex1, ex2 = found
    else:
        ey, ex1, ex2 = 5, 4, 7
    neck = ey + 3

    swap = {h(o): h(n) for o, n in zip(HAIR[cfg['base']], cfg['hair'])}
    for y in range(H):
        for x in range(W):
            p = f.getpixel((x, y))
            if p in swap and y <= neck + 1:
                f.putpixel((x, y), swap[p])
    if 'skin' in cfg:
        src = DARK_SKIN if cfg['base'] == 'duelist' else LIGHT_SKIN
        skin = {h(o): h(n) for o, n in zip(src, cfg['skin'])}
        for y in range(H):
            for x in range(W):
                p = frame.getpixel((x, y))
                if p in skin:
                    f.putpixel((x, y), skin[p])
    if not found:
        return f

    def put(x, y, col, only_opaque=False):
        if 0 <= x < W and 0 <= y < H and (not only_opaque or opaque(f, x, y)):
            f.putpixel((x, y), h(col))

    top = next((y for y in range(H) if any(opaque(f, x, y) for x in range(W))), 0)
    row = [x for x in range(W) if opaque(f, x, max(0, ey - 1))]
    left, right = (row[0], row[-1]) if row else (3, 9)

    if kind == 'fighter':          # faixa vermelha na testa com ponta solta e topete
        for x in range(left, right + 1):
            put(x, ey - 2, 'd42a2a' if x % 3 else 'ff5348', True)
        put(left - 1, ey - 2, 'd42a2a'); put(left - 1, ey - 1, '9c1c1c'); put(left - 2, ey - 1, 'd42a2a')
        for x in (ex1, ex1 + 2):
            put(x, top - 1, '3a363f')
        put(ex2 + 1, ey + 1, 'c96a5a', True)                       # cicatriz
    elif kind == 'archer':         # orelha de elfo, tiara e olhos verdes
        put(left - 1, ey, 'ffdabf'); put(left - 2, ey - 1, 'dcb497')
        for x in range(ex1 - 1, ex2 + 2):
            put(x, ey - 2, '3f9a5a', True)
        put((ex1 + ex2) // 2 + 1, ey - 2, '7dffd9', True)
        put(ex1, ey, '0f6b4f'); put(ex2, ey, '0f6b4f')
    elif kind == 'spectral':       # olhos brilhantes e cachecol azul
        put(ex1, ey, '28d8ff'); put(ex2, ey, '28d8ff')
        for x in range(W):
            if opaque(f, x, neck):
                put(x, neck, '4a5ee8' if x % 2 else '6f86ff')
        put(2, neck + 1, '4a5ee8'); put(1, neck + 1, '3343b0')
    elif kind == 'summoner':       # chifres e olhos magenta
        for x, side in ((left + 1, -1), (right - 1, 1)):
            put(x, ey - 3, 'efe3c2'); put(x + side, ey - 4, 'efe3c2'); put(x + side, ey - 5, 'b8a884')
        put(ex1, ey, 'd1208f'); put(ex2, ey, 'd1208f')
    elif kind == 'elemental':      # cabelo em chamas e olhos amarelos
        for i, x in enumerate(range(left, right + 1)):
            if i % 2 == 0:
                put(x, top - 1, 'ffd23a')
                put(x, top, 'ff8c12')
        put(left - 1, ey - 2, 'ff5a0a'); put(left - 1, ey - 3, 'ffab1f')
        put(ex1, ey, 'ffe94a'); put(ex2, ey, 'ffe94a')
    return f

TRIM = ['d8d0c0', '4f86d8', 'b98a4a', 'b8c4cc', 'e03a2a', 'a98ae0', 'ffb020']

def outfit(kind, f, tier):
    found = eyes(f)
    if not found:
        found = (5, 5, 8)
    ey = found[0]
    n = ey + 3                      # primeira linha do corpo
    t = TRIM[tier]
    o = f.copy()

    def put(x, y, c):
        if 0 <= x < W and 0 <= y < H:
            o.putpixel((x, y), h(c))

    def line(y, x0, x1, c):
        for x in range(x0, x1 + 1):
            put(x, y, c)

    def behind(x, y, c):            # só onde não há nada (capas e armas nas costas)
        if 0 <= x < W and 0 <= y < H and f.getpixel((x, y))[3] == 0:
            put(x, y, c)

    def cover(x, y, c):             # só por cima do corpo existente
        if opaque(f, x, y):
            put(x, y, c)

    if kind == 'fighter':           # colete aberto, braços nus, faixa e luvas grandes
        for y in range(n, n + 3):
            for x in range(2, 10):
                cover(x, y, 'dcb497' if x in (5, 6, 7) else ('c9651f' if x in (4, 8) else 'e8832c'))
        put(2, n, 'ffdabf'); put(2, n + 1, 'dcb497'); put(9, n, 'dcb497'); put(9, n + 1, 'be7f59')
        line(n + 3, 3, 8, '1c1a22'); put(6, n + 3, t); put(3, n + 4, '1c1a22')
        for x, y in ((0, n + 1), (1, n + 1), (0, n + 2), (1, n + 2), (10, n + 1), (10, n + 2)):
            put(x, y, 'c42a2a')
        put(0, n + 1, 'ff6a5a'); put(10, n + 1, 'ff6a5a')
    elif kind == 'archer':          # capuz pontudo, capa longa e aljava
        for y, x0, x1, c in ((ey - 5, 3, 5, '2f6b3c'), (ey - 4, 2, 8, '3f8a4c'), (ey - 3, 2, 10, '4ea25c'), (ey - 2, 2, 10, '3f8a4c')):
            line(y, x0, x1, c)
        put(1, ey - 4, '2f6b3c')
        for y in range(ey - 1, n):
            put(2, y, '3f8a4c'); put(3, y, '2f6b3c')
        line(ey - 2, 4, 10, t)
        for y in range(n, 14):
            for x in (1, 2, 3):
                put(x, y, '2f6b3c' if x == 3 or y == 13 else '3f8a4c')
        put(0, n, '8a5a30'); put(0, n + 1, '8a5a30'); put(0, n + 2, '6b4222')
        put(0, n - 1, 'f4f4f4'); put(0, n - 2, 'e04a3a'); put(1, n - 2, 'f4f4f4')
        line(n + 2, 4, 8, '6b4222'); put(6, n + 2, t)
    elif kind == 'spectral':        # chapéu de palha largo, casaco escuro e katana
        line(ey - 4, 5, 7, 'e8cf8a'); line(ey - 3, 3, 9, 'd8b964'); line(ey - 2, 1, 11, 'c2a04a')
        line(ey - 1, 0, 1, '8a6e2c'); put(11, ey - 1, '8a6e2c'); line(ey - 3, 5, 7, t)
        for y in range(n + 1, 13):
            for x in range(2, 10):
                cover(x, y, '2b2f5e' if x not in (6,) else '454b8c')
        for y in range(n + 2, 14):
            behind(2, y, '2b2f5e'); put(1, y, '1c1f42')
        line(n + 3, 3, 8, t)
        for i in range(4):
            put(i // 2, n - 1 - i, 'eef8ff')
        put(1, n, 'ffb020'); put(2, n + 1, '6b4222')
    elif kind == 'summoner':        # manto com capuz até os pés, chifres e orbe
        line(ey - 4, 4, 8, '5b2f78'); line(ey - 3, 3, 9, '6f3c92'); line(ey - 2, 2, 10, '5b2f78')
        for y in range(ey - 1, n):
            put(2, y, '5b2f78'); put(3, y, '3f1f55'); put(10, y, '3f1f55')
        put(3, ey - 4, 'efe3c2'); put(2, ey - 5, 'efe3c2'); put(9, ey - 4, 'efe3c2'); put(10, ey - 5, 'efe3c2')
        for y in range(n, 14):
            w = 0 if y < n + 2 else 1
            for x in range(3 - w, 10 + w):
                put(x, y, '3f1f55' if x in (3 - w, 9 + w) else ('6f3c92' if x == 4 else '5b2f78'))
        for y in range(n, 14):
            put(6, y, t)
        line(14, 3, 8, '2a123a')
        put(0, n + 1, '7dffa0'); put(0, n, 'e8fff0'); put(1, n + 1, '2fbf62'); put(0, n + 2, '2fbf62')
    elif kind == 'elemental':       # ombreiras em chamas, peito com núcleo e braços largos
        for y in range(n, n + 3):
            for x in range(2, 10):
                cover(x, y, '5a1f18' if x % 3 else '7a2a1c')
        for x0, x1 in ((0, 2), (9, 11)):
            line(n, x0, x1, 'ff8c12'); line(n + 1, x0, x1, 'b8340c')
            put(x0 + 1, n - 1, 'ffd23a'); put(x0, n - 2, 'ff5a0a')
        put(5, n + 1, 'ffd23a'); put(6, n + 1, 'fff3b0'); put(7, n + 1, 'ffd23a'); put(6, n + 2, 'ff8c12')
        line(n + 3, 3, 8, t)
        put(1, n + 2, 'c4895f'); put(10, n + 2, 'c4895f'); put(1, n + 3, 'ff8c12'); put(10, n + 3, 'ff8c12')
    return o

def sheet(kind):
    img = Image.open(D + NEW[kind]['base'] + '.png').convert('RGBA')
    out = img.copy()
    for tier in range(TIERS):
        for i in range(FRAMES):
            if i in DEATH:
                continue
            box = (i * W, tier * H, (i + 1) * W, (tier + 1) * H)
            out.paste(outfit(kind, modify(kind, img.crop(box)), tier), box)
    return out

if __name__ == '__main__':
    names = {'fighter': 'Lutador', 'archer': 'Arqueiro', 'spectral': 'Espadachim',
             'summoner': 'Invocador', 'elemental': 'Elemental', 'cleric': 'Clerigo (oficial)'}
    S = 10
    cw, ch = W * S + 20, H * S + 24
    prev = Image.new('RGB', (cw * 3, ch * 4), (52, 54, 62))
    pd = ImageDraw.Draw(prev)
    for i, kind in enumerate(names):
        if kind == 'cleric':        # desenho do jogo oficial (GPL-3), copiado como está
            s = Image.open(D + 'james_cleric.png').convert('RGBA')
        else:
            s = sheet(kind)
            s.save(D + f'james_{kind}.png')
        for line, frame in enumerate((0, 14)):
            x, y = (i % 3) * cw + 10, (i // 3 * 2 + line) * ch + 18
            fr = s.crop((frame * W, 3 * H, (frame + 1) * W, 4 * H)).resize((W * S, H * S), Image.NEAREST)
            prev.paste(fr, (x, y), fr)
            if line == 0:
                pd.text((x, y - 14), names[kind], (255, 255, 255))
    prev.save('/home/claude/previa_v3.png')
    print('ok')
