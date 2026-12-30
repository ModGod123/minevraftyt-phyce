"""Draws the mod's own textures. Needs Pillow. Run from the repo: python3 tools/textures.py"""
import math, random
from PIL import Image

OUT = 'src/main/resources/assets/phyce_dealer/textures/block/'
LEAF = {'': [(20, 58, 50), (28, 82, 66), (40, 110, 86)], '_dry': [(74, 74, 44), (98, 96, 56), (122, 114, 66)]}
FLOWER = [(79, 208, 160), (150, 240, 205), (232, 255, 246)]


def plant(stage, dry):
    im = Image.new('RGBA', (16, 16)); px = im.load(); r = random.Random(stage); shades = LEAF[dry]
    def dot(x, y, c):
        if 0 <= x < 16 and 0 <= y < 16: px[x, y] = c + (255,)
    tall = [0, 3, 5, 8, 11, 14, 15][stage]
    for i in range(tall): dot(8 if i % 5 else 7, 15 - i, shades[0])
    for k in range(stage + 1):  # pairs of leaves, longer near the bottom
        y = 14 - round(k * (tall - 2) / (stage + 0.5)); long = min(6, 1 + stage) - k // 2
        for side in (-1, 1):
            for i in range(1, max(2, long) + 1):
                droop = i * i // 7 if dry else -(i // 2) + i * i // 12
                dot(8 + side * i, y + droop, shades[(i + k) % 3]); 
                if i < long: dot(8 + side * i, y + droop + 1, shades[0])
    if stage >= 5 and not dry:  # it only opens at the end
        for _ in range(3 if stage == 5 else 7):
            x, y = r.randrange(4, 13), r.randrange(1, 9)
            if stage == 5: dot(x, y, FLOWER[0]); continue
            for dx, dy in ((0, 1), (0, -1), (1, 0), (-1, 0)): dot(x + dx, y + dy, FLOWER[r.randrange(2)])
            dot(x, y, FLOWER[2])
    im.save(f'{OUT}plant_{stage}{dry}.png')


for s in range(1, 7):
    for d in LEAF: plant(s, d)
im = Image.new('RGB', (16, 16), (242, 244, 234))
for y in range(16):
    for x in range(16):
        if y < 3: im.putpixel((x, y), (31, 74, 60))
        elif y in (5, 8, 11) and 2 <= x < 13 - y // 3: im.putpixel((x, y), (120, 150, 136))
im.save(OUT + 'laptop_screen.png')
