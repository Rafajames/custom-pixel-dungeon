#!/usr/bin/env python3
"""Personagens novos no mesmo estilo dos originais (mesmo tamanho de pixel).
Rodar na raiz do repositório. Quadro de 16x15: pernas e caveira da morte vêm da folha
original; cabeça, roupa e arma são desenhadas aqui. As pinturas da seleção vêm de art/."""
from PIL import Image

D = 'core/src/main/assets/'
FW, FH = 16, 15
K = (10, 10, 20)
BOOTS = {'p': (120, 60, 150), 'v': (80, 30, 110), 'u': (48, 10, 84)}
orig = Image.open(D + 'sprites/chars/rogue.png').convert('RGBA')

def rgb(h):
    return tuple(int(h[i:i + 2], 16) for i in (0, 2, 4))

def pal(**kw):
    return {k: rgb(v) for k, v in kw.items()}

# cada personagem: paleta, corpo (13 linhas), armas (linhas absolutas) e cor do livro
CHARS = {
 'spectral': dict(
  pal=pal(H='fade8c', a='e2be68', b='b4883e', c='684824', r='aa2832', w='e8f2fa', g='aabed6', d='708 4a6'.replace(' ', ''),
          k='0a0a14', e='46e6ff', S='6eb0fa', s='3a80d4', t='204c96', N='485a98', n='2e3c6a', m='1c2446',
          y='f0c242', o='966e22', W='ffffff', l='8cdcff', q='4696d2', h='d6e0ec'),
  body=['.......HH.......',
        '.....HHaabb.....',
        '...HaaarrrrbB...',
        '.cccccccccccccc.',
        '....gwwwwwwd....',
        '....gwewwwed....',
        '.....gwwwwd.....',
        '..SSssssssst....',
        '.Sstttssssttm...',
        'St.mNnnttnNnm...',
        't..NnmNnnmnn....',
        '...hhooyooonm...',
        '...mnnNmnnnm....'],
  rest={9: '.............o..', 10: '............yhl.', 11: '.............oWl', 12: '..............lW', 13: '...............l'},
  up={1: '..............lW', 2: '..............Wl', 3: '..............Wl', 4: '.............lW.', 5: '.............lW.',
      6: '.............lW.', 7: '.............lW.', 8: '............yyy.', 9: '.............h..'},
  out={9: '............y...', 10: '...........hyWWW', 11: '............ylll'},
  book='204c96'),
 'fighter': dict(
  pal=pal(h='1c1830', i='343058', r='d2262e', R='8c141e', f='f0b482', F='c88256', k='0a0a14', m='783228',
          o='e66e1e', O='aa4614', y='ffa03c', w='eee6d2', W='c3b496', g='9a9aa4', G='6c6c78', b='282028', Y='f0c242'),
  body=['.....h.hh.h.....',
        '....hihhhihh....',
        '...hhiihhhihh...',
        '.RrrrrrrrrrrR...',
        'Rr..hffffffF....',
        'r...Ffkfffkf....',
        '.....fffmmfF....',
        '....yooffooO....',
        '...fyooffooOf...',
        '..wWOooffooOwW..',
        '..ww.oofooO.ww..',
        '....bbbbYbbbb...',
        '....gggGGgggG...'],
  rest={},
  up={7: '............wwW.', 8: '............www.'},
  out={8: '............fwww', 9: '............Fwwy', 10: '.............WW.'},
  book='be5224'),
 'archer': dict(
  pal=pal(g='3a8c4a', G='256334', L='62b464', l='d2a0f0', V='9664c8', f='fad2b4', F='d7a082', k='0a0a14', e='32b478',
          m='b4646e', p='6e5a82', P='4b3c5f', b='784628', B='a06e3c', t='50d2c8', y='f0c242', w='ebf5ff', c='3cdcc8'),
  body=['.......Lg.......',
        '.....LLgggG.....',
        '....LgggggggG...',
        '...Lggllllllg...',
        '.tfLglfffffVG...',
        '..fFglfefffeG...',
        '.t.tglffmmfVG...',
        '..bBGgbpppPG....',
        '..bbgGpbppPPf...',
        '.LgbGgppbpPP....',
        '.Lg.Gfpppbpf....',
        '.gG..bbbybbb....',
        '.gG..pPPpPPP....'],
  rest={6: '.............B..', 7: '..............B.', 8: '.............wB.', 9: '.............f.B', 10: '.............wB.',
        11: '..............B.', 12: '.............B..'},
  up={5: '............Bc..', 6: '.............cB.', 7: '............w.cB', 8: '.........bbbfbcB', 9: '............w.cB',
      10: '.............cB.', 11: '............Bc..'},
  out={5: '............c...', 6: '.............c..', 7: '..............c.', 8: '............fwcy', 9: '..............c.',
       10: '.............c..', 11: '............c...'},
  book='34763e'),
 'summoner': dict(
  pal=pal(h='fae6be', H='c3a578', p='96329c', P='691e73', q='be50c3', n='411450', f='b4785a', F='82503c',
          e='ff50aa', t='1e825f', T='145541', u='32aa78', y='f0c242', G='5aff78', g='1ebe50', W='e6ffe6', k='0a0a14'),
  body=['..h..........h..',
        '..hh...qq...hh..',
        '...Hh.qppP.hH...',
        '....Hqppppph....',
        '....qpFFFFFPP...',
        '....qpfefffeP...',
        '....qpuffffup...',
        '....qpttuutpP...',
        '...qpPTtttTPpP..',
        '..qpPqpTtTppPpP.',
        '..ff.qppTpppP...',
        '....qyyyyyyyP...',
        '....qppPnPppP...'],
  rest={5: '.............g..', 6: '.............Gg.', 7: '............gWGg', 8: '............gGGg', 9: '.............ff.'},
  up={0: '.............g..', 1: '............gGg.', 2: '...........gGWGg', 3: '............gGg.', 4: '.............g..',
      6: '............pP..', 5: '.............f..'},
  out={7: '.............gGg', 8: '...........ppGWW', 9: '............fgGg'},
  book='603082'),
 'elemental': dict(
  pal=pal(Y='fff078', y='ffb428', o='f06414', R='b4231e', r='871919', d='500f14', f='e6a06e', F='b46e46', k='0a0a14',
          e='fff0a0', G='f0c242', O='aa6e22', S='c3c8d2', s='7d8291', W='f5f8ff', h='78462d', c='ff9628'),
  body=['......y..Y......',
        '...y.yYy.yy.y...',
        '...oyYYYyYYyo...',
        '..oyyyYyyyyyyo..',
        '...oofffffffo...',
        '...oofefffefo...',
        '....ooyooooy....',
        '..RRroyyyyorRR..',
        '.RrrdrooorrdrrR.',
        '..dfdrrGcGrrd...',
        '..ff.drrGrrd.f..',
        '....OOOGGGOOO...',
        '....drrdOdrrd...'],
  rest={5: '.............Ss.', 6: '............SWSs', 7: '............SWhs', 8: '.............Shs', 9: '..............h.',
        10: '.............fh.', 11: '..............h.', 12: '..............h.'},
  up={0: '...........SS.SS', 1: '..........SWWShS', 2: '..........SWWshS', 3: '...........Ss.hs', 4: '.............h..',
      5: '.............h..', 6: '............h...', 7: '............f...'},
  out={7: '.............SS.', 8: '............SWWS', 9: '........hhhhhhWS', 10: '............SWWS', 11: '.............Ss.'},
  book='245a8c'),
}

def draw(img, rows, colors, dx=0, dy=0):
    for y, row in rows:
        for x, ch in enumerate(row):
            if ch in colors and 0 <= x + dx < FW and 0 <= y + dy < FH:
                img.putpixel((x + dx, y + dy), colors[ch] + (255,))

def original(i, tier=3):
    return orig.crop((i * 12, tier * 15, i * 12 + 12, tier * 15 + 15))

def head_top(i):
    return original(i).getbbox()[1]

def legs(img, i):
    """as duas últimas linhas do original, com as botas na cor do personagem"""
    src = original(i)
    for y in (13, 14):
        for x in range(12):
            r, g, b, a = src.getpixel((x, y))
            if a:
                l = (r + g + b) / 3
                img.putpixel((x + 2, y), BOOTS['p' if l > 90 else 'v' if l > 55 else 'u'] + (255,))

def frame(c, i):
    img = Image.new('RGBA', (FW, FH), (0, 0, 0, 0))
    if 8 <= i <= 12:                                  # morte: a mesma caveira do jogo
        img.paste(original(i, 0), (2, 0))
        return img
    colors = {**c['pal']}
    colors.setdefault('B', (112, 80, 40))
    legs(img, i)
    dy = max(0, head_top(i) - head_top(0))
    dx = 1 if i in (14, 15) and c is not None else 0
    body = list(enumerate(c['body']))
    if i == 1:                                        # parado, olhando para o outro lado
        head = Image.new('RGBA', (FW, FH), (0, 0, 0, 0))
        draw(head, body[:7], colors)
        draw(img, body[7:], colors)
        img.alpha_composite(head.transpose(Image.FLIP_LEFT_RIGHT))
    else:
        draw(img, body, colors, dx, dy)
    if i in (19, 20):                                 # lendo
        cover = {'C': rgb(c['book']), 'P': (232, 222, 190), 'y': (240, 190, 62), 'k': K}
        rows = ['kkkkkkkk', 'kCCkCCCk', 'kCykCyCk', 'kCCkCCCk', 'kPPkPPPk'] if i == 19 else \
               ['kkkkkkkk', 'kPPkPPPk', 'kPPkPPPk', 'kCCkCCCk', 'kkkkkkkk']
        draw(img, [(8 + j, '....' + r + '....') for j, r in enumerate(rows)], cover)
    else:
        weapon = c['up'] if i == 13 else c['out'] if i in (14, 15) else c['rest']
        draw(img, weapon.items(), colors, 0, dy)
    return img

def splash(kind):
    im = Image.open(f'art/{kind}.jpg').convert('RGB')
    k = max(800 / im.width, 450 / im.height)
    im = im.resize((round(im.width * k), round(im.height * k)), Image.LANCZOS)
    x, y = (im.width - 800) // 2, (im.height - 450) // 2
    im.crop((x, y, x + 800, y + 450)).save(D + f'splashes/james_{kind}.jpg', quality=93)

if __name__ == '__main__':
    order = ('fighter', 'archer', 'spectral', 'summoner', 'elemental')
    shown = (0, 1, 2, 4, 6, 13, 14, 19)
    S = 8
    preview = Image.new('RGBA', (len(shown) * 18 * S, len(order) * 17 * S), (62, 66, 72, 255))
    for n, kind in enumerate(order):
        c = CHARS[kind]
        for part in [c['body']] + [list(c[w].values()) for w in ('rest', 'up', 'out')]:
            for row in part:
                assert len(row) == FW, (kind, row)
        sheet = Image.new('RGBA', (512, 128), (0, 0, 0, 0))
        for tier in range(7):
            for i in range(21):
                sheet.paste(frame(c, i), (i * FW, tier * FH))
        sheet.save(D + f'sprites/chars/james_{kind}.png')
        for col, i in enumerate(shown):
            preview.alpha_composite(frame(c, i).resize((FW * S, FH * S), Image.NEAREST), (col * 18 * S + S, n * 17 * S + S))
        splash(kind)
    preview.save('/home/claude/previa_nova.png')
    print('ok')
