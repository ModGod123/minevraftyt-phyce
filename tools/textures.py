"""Draws the mod's own textures. Needs Pillow. Run from the repo: python3 tools/textures.py"""
import math, random
from PIL import Image

OUT = 'src/main/resources/assets/phyce/textures/block/'


# People: 64 by 64, laid out like a player's skin. Wizards have a second half for hat, beard and robe.
P = 'src/main/resources/assets/phyce/textures/entity/'
SKIN = ['#f0c8a0', '#c98f62', '#8d5a3a', '#5a3825', '#e8b48c']
KINDS = {  # skin, hair, top, legs, shoes
    'm1': (0, '#3a2a1e', '#3f7f8c', '#2b3348', '#1b1b20'), 'm2': (2, '#15110f', '#c9a227', '#3a3f47', '#e8e6e0'), 'm3': (4, '#8a5a2a', '#5a6a3a', '#4a3a2c', '#2a1c14'),
    'm4': (0, '#9a9a9c', '#d9d2c2', '#c8c0b0', '#3a2a20'), 'm5': (3, '#15110f', '#b0483a', '#23262e', '#d8d8d8'), 'm6': (1, '#c8c8c8', '#6a5a4a', '#3a3530', '#1c1612'),
    'f1': (0, '#d86a4a', '#e8c83a', '#3a4a7a', '#f0f0f0'), 'f2': (1, '#2a1a14', '#a03050', '#2a2030', '#c83050'), 'f3': (3, '#1a1210', '#2f8f7f', '#20262e', '#ffc629'),
    'f4': (4, '#e0e0e4', '#7a5a9a', '#4a3a5a', '#2a2030'), 'f5': (0, '#1a1a22', '#1c1c22', '#141418', '#0c0c10'), 'g1': (2, '#101010', '#7a2a2a', '#1e1e24', '#e8e8e8'),
    'g2': (1, '#2a2018', '#3a3a42', '#2a3a5a', '#1a1a1a'), 'g3': (3, '#101010', '#8a7a5a', '#3a3a2a', '#4a3020'), 's1': (0, '#4a3a2a', '#2c3444', '#20242c', '#101014'), 'w1': (4, '#d8d4e0', '#5a3a9a', '#3a2468', '#2a1a40'),
}


def rgb(h): return tuple(int(h[i:i + 2], 16) for i in (1, 3, 5))


def person(kind, skin, hair, top, legs, shoes):
    r = random.Random(kind); wiz = kind.startswith('w'); im = Image.new('RGBA', (64, 128 if wiz else 64)); px = im.load()
    def box(x, y, w, h, c, rough=9):
        for i in range(x, x + w):
            for j in range(y, y + h):
                k = r.randint(-rough, rough); px[i, j] = tuple(max(0, min(255, v + k)) for v in c) + (255,)
    s, hr, t, l, sh = rgb(SKIN[skin]), rgb(hair), rgb(top), rgb(legs), rgb(shoes); woman = kind.startswith('f')
    box(0, 0, 32, 16, s, 4); box(8, 0, 8, 8, hr); box(0, 8, 32, 2, hr); box(24, 8, 8, 6 if not woman else 8, hr); box(0, 10, 3 if not woman else 6, 2 if not woman else 6, hr); box(19 if not woman else 18, 10, 5, 2 if not woman else 6, hr)
    for x in (9, 13): px[x, 12] = (250, 250, 250, 255); px[x + 1, 12] = (40, 60, 80, 255)
    if kind == 'w1':
        for x in (9, 10, 13, 14): px[x, 12] = (160, 255, 220, 255)
    for x in range(11, 13): px[x, 14] = tuple(int(v * .7) for v in s) + (255,)
    box(16, 16, 24, 16, t); box(16, 30, 24, 2, tuple(v // 2 for v in t), 3)  # body, belt
    dark = tuple(int(v * .78) for v in t)
    for x in range(20, 28):
        if x in (23, 24): 
            for y in range(20, 30): px[x, y] = dark + (255,)
    for ax, ay in ((40, 16), (32, 48)): box(ax, ay, 16, 16, t); box(ax, ay + 13, 16, 3, s, 4); box(ax + 8, ay, 4, 4, s, 4)
    for ax, ay in ((0, 16), (16, 48)): box(ax, ay, 16, 16, l); box(ax, ay + 13, 16, 3, sh); box(ax + 8, ay, 4, 4, sh)
    if wiz:
        box(0, 64, 64, 40, t); box(0, 79, 64, 1, (255, 198, 41)); box(0, 90, 36, 2, (255, 198, 41)); box(40, 80, 20, 12, (226, 222, 236)); box(0, 104, 64, 24, t); box(0, 123, 36, 1, (255, 198, 41))
        for _ in range(26): px[r.randrange(0, 34), r.randrange(105, 122)] = (255, 226, 140, 255)
    im.save(P + kind + '.png')


import os
os.makedirs(P, exist_ok=True)
person('w1', *KINDS['w1'])  # everybody else: tools/people.py

# The eye: it blinks.
def strip(name, frames, times):
    im = Image.new('RGBA', (16, 16 * len(frames)))
    for i, f in enumerate(frames): im.paste(f, (0, 16 * i))
    im.save(OUT + name + '.png')
    import json
    json.dump({'animation': {'frames': [{'index': i, 'time': t} for i, t in times]}}, open(OUT + name + '.png.mcmeta', 'w'))

def eye(open_):
    im = Image.new('RGBA', (16, 16)); px = im.load()
    for x in range(1, 15):
        h = 5.2 * math.sin(math.pi * (x + .5) / 16) * open_ + .6
        for y in range(16):
            d = abs(y - 7.5)
            if d < h: px[x, y] = (250, 244, 235, 255)
            elif d < h + 1.3: px[x, y] = (110, 30, 70, 255)
            q = math.hypot(x - 7.5, y - 7.5)
            if d < h and q < 3.4: px[x, y] = (47, 211, 194, 255) if q > 1.7 else (12, 8, 20, 255)
    if open_ > .7: px[8, 6] = (255, 255, 255, 255)
    return im

strip('eye', [eye(1), eye(.5), eye(.05)], [(0, 58), (1, 2), (2, 3), (1, 2), (0, 90), (1, 2), (2, 2), (1, 2)])
