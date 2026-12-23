"""Metamorfa, urso: dois quadros novos para a pancada (James 23/12: os dois braços batem no chão juntos).

14 = os dois braços erguidos: o quadro 7 da folha aprovada, com o braço levantado repetido do outro lado, mais escuro.
15 = os dois braços no chão: o tronco do quadro 9, abaixado, com os braços retos até o chão. Só cores da própria folha.
"""
from PIL import Image

P = 'core/src/main/assets/sprites/chars/james_meta_urso.png'
C = {'a': '24130a', 'b': '2f6e1e', 'c': '121214', 'd': '6e4220', 'e': '9a7a52', 'f': '3f8a26', 'g': '4e2e14',
     'h': '8e5a2c', 'i': '4fe03a', 'j': 'c9a77a', 'k': 'a87040'}
RGB = {k: tuple(int(v[i:i + 2], 16) for i in (0, 2, 4)) + (255,) for k, v in C.items()}
DARK = {RGB['h']: RGB['d'], RGB['d']: RGB['g'], RGB['k']: RGB['h']}
DOWN = '''........................
........................
........................
........................
........................
........................
...........aa...........
..........abfaaa........
........aabcbcgeaaa.....
.......acbbbbcghggga....
.....aabbbbbfcddddda....
.....abbcfbbbgdddigga...
....abbccbbacbdhhhhjda..
...abbbcaagggagddhjjea..
...abbbaggdddggggdeha...
...abcagddddddggaaaa....
...acaggdddddddgaaagga..
...acggdhdagdddddaagda..
..accgddhdaagddddaaggda.
..acagdhhhdaagddddaaggda
.aggggdhdgaagaagdddaagga
.agggaaggaaggaagddhaagda
.addda.aadda.aadhehaahea
.aaaaa.aaaaa..aaaaa.aaaa'''.split('\n')

sheet = Image.open(P).convert('RGBA').crop((0, 0, 14 * 24, 24))
up = sheet.crop((7 * 24, 0, 8 * 24, 24))
arm = [(x, y, up.getpixel((x, y))) for y in range(1, 9) for x in range(1, 9) if up.getpixel((x, y))[3]]
#sai o braço caído da frente
for y in range(12, 17):
    for x in range(16 if y == 15 else 17, 24):
        up.putpixel((x, y), (0, 0, 0, 0))
for x, y, c in arm:
    nx, ny = 24 - x, y - 1
    if nx < 24 and not up.getpixel((nx, ny))[3]:
        up.putpixel((nx, ny), DARK.get(c, c))
down = Image.new('RGBA', (24, 24))
for y, row in enumerate(DOWN):
    assert len(row) == 24, y
    for x, k in enumerate(row):
        if k != '.':
            down.putpixel((x, y), RGB[k])
out = Image.new('RGBA', (16 * 24, 24))
out.paste(sheet, (0, 0))
out.paste(up, (14 * 24, 0))
out.paste(down, (15 * 24, 0))
out.save(P)
