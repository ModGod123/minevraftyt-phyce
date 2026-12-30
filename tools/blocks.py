"""Draws the city's own building blocks, 32 x 32, and writes their models, block states and items. Run: python3 tools/blocks.py"""
import json, math, random
from pathlib import Path
from PIL import Image, ImageFilter

ROOT = Path(__file__).parent.parent / "src/main/resources/assets/phyce"; N = 32
rgb = lambda h: tuple(int(h[i:i + 2], 16) for i in (1, 3, 5))
mix = lambda a, b, k: tuple(a[i] + (b[i] - a[i]) * k for i in range(3))
MADE = {}


def draw(name, f, seed=None, glow=0, turned=False, faces=None):
    r = random.Random(seed or name); im = Image.new("RGB", (N, N)); soft = Image.effect_noise((N, N), 40).filter(ImageFilter.GaussianBlur(3)); cloud = [[r.random() for _ in range(5)] for _ in range(5)]
    def low(x, y):  # slow, tileable stains
        u, v = x / N * 4, y / N * 4; i, j = int(u), int(v); a, b = u - i, v - j; g = lambda p, q: cloud[p % 4][q % 4]
        return (g(i, j) * (1 - a) + g(i + 1, j) * a) * (1 - b) + (g(i, j + 1) * (1 - a) + g(i + 1, j + 1) * a) * b
    for x in range(N):
        for y in range(N): im.putpixel((x, y), tuple(max(0, min(255, round(c))) for c in f(x, y, r, low(x, y))))
    (ROOT / "textures/block").mkdir(parents=True, exist_ok=True); im.save(ROOT / f"textures/block/city_{name}.png"); MADE[name] = (glow, turned, faces)


shade = lambda c, k: tuple(v * k for v in c)
def asphalt(x, y, r, s):
    c = shade((52, 53, 57), 0.86 + 0.22 * s + r.uniform(-0.13, 0.13)); return shade(c, 1.35) if r.random() < 0.03 else c
def painted(test, paint):
    def f(x, y, r, s):
        c = asphalt(x, y, r, s); return mix(c, paint, 0.9 - 0.5 * (r.random() < 0.10) - 0.35 * s * s) if test(x, y) else c
    return f
draw("asphalt", asphalt); draw("asphalt_patched", lambda x, y, r, s: shade(asphalt(x, y, r, s), 0.8 if abs(x - 15 - 4 * math.sin(y * 0.4)) < 1.2 or (x > 18 and y > 14) else 1.02))
draw("asphalt_center", painted(lambda x, y: 8 <= x < 12 or 20 <= x < 24, rgb("#d9a520")), turned=True)
draw("asphalt_edge", painted(lambda x, y: 14 <= x < 17, rgb("#d8d6cc")), turned=True)
draw("asphalt_dash", painted(lambda x, y: 14 <= x < 17 and True, rgb("#d8d6cc")), turned=True)
draw("asphalt_stripe", painted(lambda x, y: True, rgb("#d6d4ca")))
def slab(base, joint, w, h, shift=0, bevel=1.1, rough=0.05):
    def f(x, y, r, s):
        row = y // h; u = (x + (shift if row % 2 else 0)) % w; v = y % h; tone = random.Random(f"{base}{(x + (shift if row % 2 else 0)) % N // w}{row}").uniform(0.93, 1.05)
        if u == 0 or v == h - 1: return shade(rgb(joint), 0.9 + 0.2 * s)
        c = shade(rgb(base), tone * (0.92 + 0.14 * s + r.uniform(-rough, rough))); return shade(c, bevel) if v == 0 or u == 1 else shade(c, 0.93) if v == h - 2 or u == w - 1 else c
    return f
draw("paving", slab("#a8a59e", "#7d7a74", 32, 32, 0, 1.05)); draw("paving_small", slab("#9f9c95", "#77746e", 16, 16, 0, 1.05)); draw("kerb", lambda x, y, r, s: shade((184, 181, 172), (0.92 + 0.1 * s + r.uniform(-0.03, 0.03)) * (0.72 if x == 0 or y == 0 else 1)))
draw("limestone", slab("#d9caa6", "#b09f7c", 32, 16, 16)); draw("limestone_smooth", slab("#dfd2b2", "#c6b691", 32, 32)); draw("limestone_trim", lambda x, y, r, s: shade((222, 209, 178), [1.12, 1.1, 1.06, 1.0, 0.95, 0.72, 0.78, 1.04, 1.05, 1.03, 1.0, 0.98, 0.95, 0.9, 0.64, 0.7][y // 2] * (0.96 + 0.08 * s)))
for name, base, joint in (("brick_red", "#93412f", "#b5a593"), ("brick_brown", "#5e3e2c", "#7a6a5a"), ("brick_cream", "#c0a27c", "#97805f"), ("brick_dark", "#3f3634", "#5b524d")): draw(name, slab(base, joint, 8, 4, 4, 1.12, 0.08))
draw("concrete", lambda x, y, r, s: shade((168, 166, 160), (0.93 + 0.12 * s + r.uniform(-0.03, 0.03)) * (0.8 if y == 31 or x == 0 else 0.84 if (x in (7, 24) and y in (7, 24)) else 1)))
draw("concrete_dark", lambda x, y, r, s: shade((92, 94, 99), (0.9 + 0.15 * s + r.uniform(-0.03, 0.03)) * (0.82 if y == 31 or x == 0 else 1)))
draw("steel", lambda x, y, r, s: shade((62, 68, 76), (1.0 + 0.1 * s) * (1.35 if x in (0, 1) else 0.7 if x in (2, 31) else 1) * (0.8 if y == 31 else 1)))
def pane(day, frame, blind=0, curtain=None):
    def f(x, y, r, s):
        if x in (0, 31) or y in (0, 31): return shade(rgb(frame), 0.8 if x == 31 or y == 31 else 1.0)
        if x in (1, 30) or y in (1, 30): return shade(rgb(frame), 1.25 if y == 1 or x == 1 else 0.6)
        if y < blind: return shade((214, 206, 188), 0.75 if y % 3 == 2 else 0.98)
        if curtain and (x < 9 - y * 0.08 or x > 22 + y * 0.08): return shade(rgb(curtain), 0.8 + 0.25 * math.sin(x * 1.9) ** 2)
        c = mix(rgb(day[0]), rgb(day[1]), y / 31); g = (x + y * 0.55) % 40; return mix(c, (255, 255, 255), 0.13 if 9 < g < 14 else 0.07 if 15 < g < 17 else 0.02 * r.random())
    return f
sky, night = ("#8fa9bb", "#4d6272"), ("#ffe2a0", "#f0b45c")
draw("window", pane(sky, "#d3cbb8")); draw("window_blind", pane(sky, "#d3cbb8", 14)); draw("window_curtain", pane(("#7690a0", "#3f5260"), "#d3cbb8", 0, "#b9a48c")); draw("window_lit", pane(night, "#d3cbb8"), glow=6)
draw("window_dark", pane(("#6d8596", "#364954"), "#2c3036")); draw("window_dark_lit", pane(night, "#2c3036"), glow=6); draw("curtain_wall", pane(("#88a8ba", "#567286"), "#39434d"))
def goods(colors, warm):
    def f(x, y, r, s):
        if x == 0: return (52, 54, 58)
        q = random.Random(f"{colors[0]}{x // 5}{y // 10}"); v = y % 10
        if v == 9: return shade((176, 160, 136), 0.95)
        if v == 8: return (92, 82, 70)
        top = q.randrange(0, 4); back = shade(rgb(warm), 0.62 + 0.1 * (31 - y) / 31)
        if v < top or x % 5 == 4: return back
        c = rgb(q.choice(colors)); return mix(mix(shade(c, 1.1 if x % 5 == 0 else 0.92), (255, 255, 255), 0.45 if v == top + 2 else 0), rgb(warm), 0.16)
    return f
draw("goods_corner", goods(["#d8472f", "#2f7fc0", "#f0c030", "#3f9a55", "#e8e2d4", "#e08030"], "#ffe6b8"), glow=5); draw("goods_bottles", goods(["#3d6a34", "#7a3a1c", "#c89a3c", "#2f4a30", "#8c2436", "#d8c8a0"], "#ffdca0"), glow=5); draw("goods_boxes", goods(["#e8e6e0", "#d8302a", "#f0eeea", "#c8261e"], "#ffd9a8"), glow=5); draw("goods_flowers", goods(["#e05a8a", "#f0c040", "#b04ac0", "#f08a50", "#4c9a50"], "#ffe9c8"), glow=5)
draw("shop_base", lambda x, y, r, s: shade((58, 52, 50), (1.25 if y in (0, 1) else 0.7 if y == 2 or x in (0, 16) else 1) * (0.95 + 0.1 * s)))
def door(top):
    def f(x, y, r, s):
        if x < 3 or x > 28 or (y < 3 if top else y > 25): return shade((58, 52, 50), 1.2 if x in (0, 28) else 0.9)
        if not top and 2 <= y <= 5 and 5 <= x <= 26: return shade((200, 190, 160), 1.1 if y < 4 else 0.8)
        g = (x + y * 0.6 + (0 if top else 19)) % 40; return mix(mix((255, 226, 168), (120, 104, 84), (y + (0 if top else 32)) / 64), (255, 255, 255), 0.2 if 9 < g < 13 else 0)
    return f
draw("shop_door", door(False), glow=4); draw("shop_door_top", door(True), glow=6)
draw("roof", lambda x, y, r, s: shade((112, 108, 104), 0.85 + 0.2 * s + r.uniform(-0.12, 0.12)))
wave = lambda c: (lambda x, y, r, s: shade(rgb(c), (0.72 + 0.4 * (0.5 + 0.5 * math.sin(x / 32 * math.pi * 8))) * (0.94 + 0.1 * s) * (0.78 if y in (0, 31) else 1)))
for name, c in (("container_red", "#a3412f"), ("container_blue", "#2f5f86"), ("container_green", "#3f7355"), ("container_yellow", "#c79434"), ("corrugated", "#8d9498")): draw(name, wave(c))
draw("shutter", lambda x, y, r, s: shade((146, 150, 152), [1.12, 1.05, 0.98, 0.7][y % 4] * (0.94 + 0.1 * s)))
draw("shingles", slab("#5a4238", "#3a2a24", 8, 8, 4, 1.15, 0.07)); draw("siding", lambda x, y, r, s: shade((226, 222, 210), [1.03, 1.0, 1.0, 0.99, 0.97, 0.95, 0.9, 0.7][y % 8] * (0.97 + 0.05 * s)))
draw("neon_pink", lambda x, y, r, s: mix((255, 120, 190), (255, 235, 250), 0.8 * math.exp(-((y - 15.5) / 5) ** 2)), glow=14); draw("neon_cyan", lambda x, y, r, s: mix((60, 210, 240), (235, 255, 255), 0.8 * math.exp(-((y - 15.5) / 5) ** 2)), glow=14)
draw("gold_door", lambda x, y, r, s: mix(shade((214, 168, 72), 0.75 + 0.35 * s + 0.25 * math.exp(-((x - 9) / 6) ** 2)), (40, 30, 14), 0.8 if x in (15, 16) else 0))


def put(path, o): p = ROOT / path; p.parent.mkdir(parents=True, exist_ok=True); p.write_text(json.dumps(o, indent="\t") + "\n")
for name, (glow, turned, _) in MADE.items():
    n = f"city_{name}"; t = f"phyce:block/{n}"
    if glow:
        put(f"models/block/{n}.json", {"parent": "minecraft:block/block", "textures": {"all": t, "particle": t}, "elements": [{"from": [0, 0, 0], "to": [16, 16, 16], "light_emission": min(15, glow + 6), "faces": {d: {"texture": "#all", "cullface": d} for d in ("down", "up", "north", "south", "west", "east")}}]})
    elif turned: put(f"models/block/{n}.json", {"parent": "minecraft:block/cube", "textures": {"particle": t, "up": t, "down": "phyce:block/city_asphalt", "north": "phyce:block/city_asphalt", "south": "phyce:block/city_asphalt", "west": "phyce:block/city_asphalt", "east": "phyce:block/city_asphalt"}})
    else: put(f"models/block/{n}.json", {"parent": "minecraft:block/cube_all", "textures": {"all": t}})
    put(f"blockstates/{n}.json", {"variants": {"axis=z": {"model": f"phyce:block/{n}"}, "axis=x": {"model": f"phyce:block/{n}", "y": 90}}})
    put(f"items/{n}.json", {"model": {"type": "minecraft:model", "model": f"phyce:block/{n}"}})
sheet = Image.new("RGB", (10 * 100, (len(MADE) + 9) // 10 * 100))
for i, n in enumerate(MADE):
    t = Image.open(ROOT / f"textures/block/city_{n}.png"); four = Image.new("RGB", (64, 64)); [four.paste(t, (a, b)) for a in (0, 32) for b in (0, 32)]; sheet.paste(four.resize((96, 96), Image.NEAREST), (i % 10 * 100, i // 10 * 100))
sheet.save("/tmp/blocks.png"); print(len(MADE), "blocks")
