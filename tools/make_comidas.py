"""Comidas do Shattered (comemorativas e ração de suprimento): recorta os desenhos originais da folha items.png.
Uso: python3 tools/make_comidas.py <pasta do código do Shattered>"""
import sys
from PIL import Image
R = sys.argv[1].rstrip('/') + '/core/src/main/assets/sprites/items.png'
sheet = Image.open(R).convert('RGBA')
FOOD, HOLIDAY = 16 * 27, 16 * 28  # xy(1,28) e xy(1,29) do ItemSpriteSheet
D = 'core/src/main/assets/sprites/items/'
# nome do arquivo: (índice na folha, largura, altura)
SPRITES = {
    'james_food_steamed_fish': (HOLIDAY + 0, 16, 12),
    'james_food_fish_leftover': (HOLIDAY + 1, 16, 12),
    'james_food_choc_amulet': (HOLIDAY + 2, 16, 16),
    'james_food_easter_egg': (HOLIDAY + 3, 12, 14),
    'james_food_rainbow_potion': (HOLIDAY + 4, 12, 14),
    'james_food_green_cake': (HOLIDAY + 5, 14, 13),
    'james_food_blue_cake': (HOLIDAY + 7, 14, 13),
    'james_food_sparkling_potion': (HOLIDAY + 9, 7, 16),
    'james_food_supply_ration': (FOOD + 12, 16, 12),
}
for name, (i, w, h) in SPRITES.items():
    x, y = (i % 16) * 16, (i // 16) * 16
    sheet.crop((x, y, x + w, y + h)).save(D + name + '.png')
    print('ok', name)
