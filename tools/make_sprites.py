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
    'cleric':    dict(base='mage', hair=['b98a58', 'a57545', '8c5f35', '6e4826', '4c3018']),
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
    elif kind == 'cleric':         # diadema dourado e sem a barba branca
        for x in range(left, right + 1):
            put(x, ey - 2, 'e8bd3a', True)
        put((ex1 + ex2) // 2 + 1, ey - 2, 'fff3b0', True)
        put((ex1 + ex2) // 2 + 1, ey - 3, 'e8bd3a')
        beard = {h(c) for c in NEW['cleric']['hair']}
        for y in range(ey + 1, neck + 1):
            for x in range(ex1, W):
                if f.getpixel((x, y)) in beard:
                    put(x, y, 'dcb497')
    return f

def sheet(kind):
    img = Image.open(D + NEW[kind]['base'] + '.png').convert('RGBA')
    out = img.copy()
    for tier in range(TIERS):
        for i in range(FRAMES):
            if i in DEATH:
                continue
            box = (i * W, tier * H, (i + 1) * W, (tier + 1) * H)
            out.paste(modify(kind, img.crop(box)), box)
    return out

if __name__ == '__main__':
    names = {'fighter': 'Lutador', 'archer': 'Arqueiro', 'spectral': 'Espadachim',
             'summoner': 'Invocador', 'elemental': 'Elemental', 'cleric': 'Clerigo'}
    S = 12
    cw, ch = W * S + 16, H * S + 28
    prev = Image.new('RGB', (cw * 3, ch * 4), (52, 54, 62))
    pd = ImageDraw.Draw(prev)
    for n, kind in enumerate(NEW):
        s = sheet(kind)
        s.save(D + f'james_{kind}.png')
        # sem armadura e com uma armadura do jogo
        for line, tier in enumerate((1, 3)):
            x = (n % 3) * cw + 8
            y = (n // 3 * 2 + line) * ch + 20
            fr = s.crop((0, tier * H, W, (tier + 1) * H)).resize((W * S, H * S), Image.NEAREST)
            prev.paste(fr, (x, y), fr)
            if line == 0:
                pd.text((x, y - 14), names[kind], (255, 255, 255))
    prev.save('/home/claude/previa_personagens_v2.png')
    print('ok')
