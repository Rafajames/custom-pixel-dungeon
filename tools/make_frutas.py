"""Frutas e tortas novas no estilo do Shattered.
Referências: baga da masmorra (berry.png) para a maçã verde, torta de abóbora (pumpkin_pie.png) para as tortas;
banana, abacaxi e melancia desenhados com o mesmo contorno (preto 40%), 3 tons e brilho branco das comidas do Shattered."""
import colorsys
from PIL import Image
D = 'core/src/main/assets/sprites/items/'
O = (0, 0, 0, 102)

def grid(rows, pal, name):
    w = max(len(r) for r in rows)
    im = Image.new('RGBA', (w, len(rows)), (0, 0, 0, 0))
    for y, r in enumerate(rows):
        for x, ch in enumerate(r):
            if ch != '.': im.putpixel((x, y), pal[ch])
    im.save(D + name + '.png')

# maçã verde: a baga do Shattered recolorida
berry = Image.open(D + 'berry.png').convert('RGBA')
cores = {(224, 0, 36, 255): (150, 214, 64, 255), (187, 0, 28, 255): (104, 172, 44, 255), (130, 0, 19, 255): (62, 120, 30, 255)}
apple = berry.copy()
for y in range(apple.height):
    for x in range(apple.width):
        c = apple.getpixel((x, y))
        if c in cores: apple.putpixel((x, y), cores[c])
apple.save(D + 'james_food_green_apple.png')

grid([
    '...........aa.',
    '..........abba',
    '.........afbba',
    '........acgda.',
    '.......aecgda.',
    '......aecgdda.',
    '....aaecgcdda.',
    '.aaaeecgccdda.',
    'aeeeccgcscdda.',
    'abcgggcccddda.',
    '.adddddddddaa.',
    '..aaaaaaaaa...',
], {'a': O, 'b': (92, 70, 40, 255), 'f': (130, 104, 58, 255), 'c': (246, 214, 66, 255), 'g': (226, 188, 48, 255),
    'd': (196, 146, 30, 255), 'e': (255, 246, 170, 255), 's': (150, 112, 44, 255)}, 'james_food_banana')

grid([
    '..a..a..a..',
    '.aga.aga.a.',
    '.ahgaghga..',
    '..ahghgha..',
    '...ahhga...',
    '..aaggaaa..',
    '.aijijijia.',
    'aiejijijija',
    'ajijijijija',
    'aiijijijiia',
    'ajijijijija',
    'aiijijijika',
    '.akjkjkjka.',
    '..aaaaaaa..',
], {'a': O, 'g': (44, 122, 44, 255), 'h': (96, 184, 64, 255), 'i': (232, 182, 52, 255), 'j': (172, 112, 32, 255),
    'k': (140, 86, 24, 255), 'e': (255, 236, 150, 255)}, 'james_food_pineapple')

grid([
    '....aaaaaaaa....',
    '..aamnmmnmmnmaa.',
    '.amnemnmmnmmnmma',
    'amnemnmmnmmnmmna',
    'amnmmnmmnmmnmmna',
    'amnmmnmmnmmnmmna',
    'amnmmnmmnmmnmmda',
    'amnmmnmmnmmnmdna',
    '.adnmmnmmnmdnda.',
    '..aadnddnddnaa..',
    '....aaaaaaaa....',
], {'a': O, 'm': (82, 168, 64, 255), 'n': (40, 104, 40, 255), 'd': (30, 80, 30, 255), 'e': (160, 220, 120, 255)}, 'james_food_watermelon')

# tortas: a torta de abóbora do Shattered com outro recheio
pie = Image.open(D + 'pumpkin_pie.png').convert('RGBA')
def recheio(rgb_hue, sat_mul, val_mul, name, chunk1, chunk2):
    im = pie.copy()
    fill = []
    for y in range(im.height):
        for x in range(im.width):
            r, g, b, a = im.getpixel((x, y))
            if a < 255: continue
            h, s, v = colorsys.rgb_to_hsv(r / 255, g / 255, b / 255)
            if 0.04 < h < 0.11 and s > 0.75:  # laranja do recheio (a massa é mais clara e menos saturada)
                r2, g2, b2 = colorsys.hsv_to_rgb(rgb_hue, min(1, s * sat_mul), min(1, v * val_mul))
                im.putpixel((x, y), (int(r2 * 255), int(g2 * 255), int(b2 * 255), 255))
                fill.append((x, y))
    for x, y in fill:
        if y <= 6:  # parte de cima: treliça de massa (cores da borda da torta)
            if (x + y) % 4 == 0: im.putpixel((x, y), (229, 183, 96, 255))
            elif (x - y) % 4 == 0: im.putpixel((x, y), (209, 167, 86, 255))
        else:  # lateral: pedaços da fruta
            if (x * 3 + y) % 5 == 0: im.putpixel((x, y), chunk1)
            elif (x + y * 2) % 7 == 0: im.putpixel((x, y), chunk2)
    im.save(D + name + '.png')
recheio(0.12, 0.8, 1.1, 'james_food_apple_pie', (246, 232, 170, 255), (140, 88, 40, 255))
recheio(0.93, 0.9, 0.8, 'james_food_berry_pie', (90, 10, 56, 255), (236, 70, 110, 255))
print('ok')
