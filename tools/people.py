"""Draws the people: 128 x 128 skins with faces, hair with volume, folds, pockets and laces. Run: python3 tools/people.py
Kinds: the originals (m1..m6, f1..f5, g1..g3, s1), 40 passers-by p01..p40, police, armored police, two members of each gang, clerk, cook, dealer."""
import colorsys, random
from pathlib import Path
from PIL import Image

OUT = Path(__file__).parent.parent / "src/main/resources/assets/phyce/textures/entity"
rgb = lambda h: tuple(int(h[i:i + 2], 16) for i in (1, 3, 5))
mix = lambda a, b, k: tuple(round(x + (y - x) * k) for x, y in zip(a, b))
dark = lambda c, k: mix(c, (18, 10, 26), k)
light = lambda c, k: mix(c, (255, 248, 236), k)
# u, v of a box in the 64 pixel layout, and its width, height, depth
BOX = {"head": (0, 0, 8, 8, 8), "hat": (32, 0, 8, 8, 8), "body": (16, 16, 8, 12, 4), "jacket": (16, 32, 8, 12, 4), "armR": (40, 16, 4, 12, 4), "sleeveR": (40, 32, 4, 12, 4), "armL": (32, 48, 4, 12, 4), "sleeveL": (48, 48, 4, 12, 4),
       "legR": (0, 16, 4, 12, 4), "pantsR": (0, 32, 4, 12, 4), "legL": (16, 48, 4, 12, 4), "pantsL": (0, 48, 4, 12, 4)}
SIDES = ("front", "back", "left", "right", "top", "bottom")


class Skin:
    def __init__(self, seed): self.im = Image.new("RGBA", (128, 128)); self.r = random.Random(seed)

    def face(self, box, side):
        u, v, w, h, d = (n * 2 for n in BOX[box])
        return {"top": (u + d, v, w, d), "bottom": (u + d + w, v, w, d), "right": (u, v + d, d, h), "front": (u + d, v + d, w, h), "left": (u + d + w, v + d, d, h), "back": (u + 2 * d + w, v + d, w, h)}[side]

    def put(self, box, side, x, y, c, a=255):
        X, Y, w, h = self.face(box, side)
        if 0 <= x < w and 0 <= y < h: self.im.putpixel((X + x, Y + y), (*c, a))

    def fill(self, box, side, c, x0=0, y0=0, x1=99, y1=99, folds=0.0, a=255):
        """Cloth or skin: a little noise, darker towards the edges and the bottom, folds as slanted soft lines."""
        X, Y, w, h = self.face(box, side); x1, y1 = min(x1, w), min(y1, h); phase = self.r.random() * 9
        for x in range(x0, x1):
            for y in range(y0, y1):
                import math
                k = 0.05 * self.r.random() + 0.10 * (x in (0, w - 1)) + 0.10 * y / h + folds * max(0, math.sin(x * 0.75 + y * 0.42 + phase)) * 0.5
                if side in ("left", "right"): k += 0.07
                if side == "back": k += 0.04
                self.im.putpixel((X + x, Y + y), (*dark(c, k), a))

    def all(self, box, c, y0=0, y1=99, folds=0.0, ends=True):
        for s in SIDES[:4]: self.fill(box, s, c, y0=y0, y1=y1, folds=folds)
        if ends and y0 == 0: self.fill(box, "top", light(c, 0.08))
        if ends and y1 == 99: self.fill(box, "bottom", dark(c, 0.3))


def person(name, skin, hair, top, legs, shoes, style="short", wear="tee", extra=(), eyes="#3a2a1c", lips=None, inner="#e8e2d6", seed=None):
    s = Skin(seed or name); skin, hair, top, legs, shoes, eyes, inner = map(rgb, (skin, hair, top, legs, shoes, eyes, inner)); lips = rgb(lips) if lips else mix(skin, (170, 60, 60), 0.35)
    # Head
    s.all("head", skin)
    P = lambda x, y, c: s.put("head", "front", x, y, c)
    for x in (3, 4, 5, 10, 11, 12): P(x, 5, dark(hair, 0.25))                       # brows
    for e, look in ((3, 4), (10, 11)):
        for x in range(e, e + 3): P(x, 7, (246, 244, 240)); P(x, 8, (232, 230, 228)); P(x, 6, dark(skin, 0.35))
        P(look, 7, eyes); P(look, 8, dark(eyes, 0.45)); P(look, 7, eyes)
    for y in (8, 9, 10): P(8, y, dark(skin, 0.10)); P(7, y, light(skin, 0.10))
    P(6, 10, dark(skin, 0.22)); P(9, 10, dark(skin, 0.22)); P(7, 11, dark(skin, 0.13)); P(8, 11, dark(skin, 0.13))
    for x in range(5, 11): P(x, 12, dark(lips, 0.25) if 5 < x < 10 else lips); P(x, 13, lips if 5 < x < 10 else dark(skin, 0.05))
    for x in (2, 13): P(x, 9, mix(skin, (220, 90, 80), 0.14)); P(x, 10, mix(skin, (220, 90, 80), 0.14))
    for side in ("left", "right"):
        for x in (7, 8, 9):
            for y in (7, 8, 9): s.put("head", side, x, y, dark(skin, 0.12 if (x, y) != (8, 8) else 0.35))
    # Hair: on the head itself, and again on the layer outside it
    if style != "bald":
        low = {"short": 6, "crop": 5, "bob": 13, "long": 16, "bun": 7, "curly": 11, "afro": 12, "mohawk": 3}[style]
        s.fill("head", "top", hair); s.fill("head", "back", hair, y1=max(low, 8), folds=0.3)
        for side in ("left", "right"):
            s.fill("head", side, hair, y1=4, folds=0.3); back = (side == "left")
            for y in range(4, low):
                for x in range(16):
                    if (x if back else 15 - x) > (5 if low > 9 else 7 + y // 3): s.put("head", side, x, y, dark(hair, 0.12 * s.r.random() + 0.05))
        for x in range(16):
            for y in range(3 + (1 if x in (0, 1, 14, 15) else 0) + (s.r.random() < 0.35)): P(x, y, dark(hair, 0.16 * s.r.random()))
        if style in ("bob", "long", "curly", "afro"):
            for x in (0, 1, 14, 15):
                for y in range(3, low): P(x, y, dark(hair, 0.18 * s.r.random()))
        # The outside layer gives it volume.
        if style != "mohawk":
            s.fill("hat", "top", light(hair, 0.06), folds=0.4); s.fill("hat", "back", hair, y1=low, folds=0.45)
            for side in ("left", "right"): s.fill("hat", side, hair, y1=min(low, 5), folds=0.45)
            for side, xs in (("left", range(6, 16)), ("right", range(0, 10))):
                for x in xs:
                    for y in range(5, low): s.put("hat", side, x, y, dark(hair, 0.2 * s.r.random()))
            part = s.r.randrange(4, 11)
            for x in range(16):
                for y in range(2 + abs(x - part) // 4 + s.r.randrange(2)): s.put("hat", "front", x, y, dark(hair, 0.15 * s.r.random()))
        else:
            for y in range(16):
                for x in range(6, 10): s.put("hat", "top", x, y, light(hair, 0.15 * s.r.random()))
    if "beard" in extra or "stubble" in extra:
        c = dark(hair, 0.05) if "beard" in extra else mix(skin, hair, 0.4)
        for x in range(1, 15):
            for y in range(11, 16):
                if (y > 13 or x < 4 or x > 11 or y == 11 and x not in (7, 8)) and not (12 <= y <= 13 and 5 <= x <= 10): P(x, y, dark(c, 0.12 * s.r.random()))
        if "beard" in extra:
            for x in range(2, 14):
                for y in (14, 15): s.put("hat", "front", x, y, dark(c, 0.15 * s.r.random()))
    if "glasses" in extra or "shades" in extra:
        g = (24, 22, 28)
        for x in range(2, 14):
            if x not in (7, 8): s.put("hat", "front", x, 6, g); s.put("hat", "front", x, 9, g)
        for x in (2, 6, 9, 13):
            for y in (7, 8): s.put("hat", "front", x, y, g)
        for x in (7, 8): s.put("hat", "front", x, 7, g)
        if "shades" in extra:
            for x in (3, 4, 5, 10, 11, 12):
                for y in (7, 8): s.put("hat", "front", x, y, (40, 36, 52) if y == 7 else (22, 20, 30))
        for side in ("left", "right"):
            for x in range(16): s.put("hat", side, x, 7, g) if (x < 8) == (side == "left") else None
    cap = next((e[4:] for e in extra if e.startswith("cap:")), None); beanie = next((e[7:] for e in extra if e.startswith("beanie:")), None)
    if cap or beanie:
        c = rgb(cap or beanie); s.fill("hat", "top", c)
        for side in SIDES[:4]: s.fill("hat", side, c, y1=6 if beanie else 5, folds=0.35 if beanie else 0)
        for side in SIDES[:4]:
            for x in range(16):
                s.put("hat", side, x, 5 if beanie else 4, dark(c, 0.35)); s.put("hat", side, x, 4 if beanie else 0, light(c, 0.12))
        if cap:
            for x in range(1, 15): s.put("hat", "front", x, 5, dark(c, 0.5))
            for x in range(6, 10): s.put("hat", "front", x, 2, light(c, 0.6))
    if "lipstick" in extra:
        for x in range(5, 11): P(x, 12, (170, 30, 60)); P(x, 13, (200, 50, 80)) if 5 < x < 10 else None
    # Clothes
    s.all("body", top, folds=0.22)
    for x in range(5, 11): s.put("body", "front", x, 0, skin); s.put("body", "front", x, 1, dark(skin, 0.15) if 5 < x < 10 else dark(top, 0.3))
    long = wear in ("jacket", "coat", "hoodie", "shirt", "suit", "vest", "uniform", "armor")
    for arm in ("armR", "armL"):
        s.all(arm, skin); s.all(arm, top, y1=18 if long else 9, folds=0.28, ends=False); s.fill(arm, "top", light(top, 0.05)); s.fill(arm, "bottom", dark(skin, 0.15))
        end = 18 if long else 9
        for side in SIDES[:4]:
            for x in range(8): s.put(arm, side, x, end - 1, dark(top, 0.38)); s.put(arm, side, x, end, dark(skin, 0.18))
            for x in (1, 3, 5): s.put(arm, side, x, 22, dark(skin, 0.2)); s.put(arm, side, x, 23, dark(skin, 0.2))
    for leg in ("legR", "legL"):
        s.all(leg, legs, y1=19, folds=0.25, ends=False); s.fill(leg, "top", legs); s.fill(leg, "bottom", dark(shoes, 0.55))
        for side in SIDES[:4]:
            s.fill(leg, side, shoes, y0=19)
            for x in range(8): s.put(leg, side, x, 18, dark(legs, 0.4)); s.put(leg, side, x, 23, light(shoes, 0.55) if "sneakers" in extra else dark(shoes, 0.5))
        for x, y in ((2, 20), (4, 20), (3, 21), (5, 21)): s.put(leg, "front", x, y, light(shoes, 0.7))
        for y in range(3, 17): s.put(leg, "left", 3, y, dark(legs, 0.22)); s.put(leg, "right", 4, y, dark(legs, 0.22))
        for x in range(1, 7): s.put(leg, "back", x, 2, dark(legs, 0.3)); s.put(leg, "back", x, 7, dark(legs, 0.25))
    if "skirt" in extra:
        for leg in ("legR", "legL"):
            s.all(leg, skin, y0=8, y1=19, ends=False)
            for side in SIDES[:4]: s.fill(leg.replace("leg", "pants"), side, legs, y1=11, folds=0.5)
    for x in range(16):
        for side in ("front", "back"): s.put("body", side, x, 22, (44, 34, 28)); s.put("body", side, x, 23, dark(legs, 0.1))
    s.put("body", "front", 7, 22, (214, 180, 90)); s.put("body", "front", 8, 22, (214, 180, 90))
    F = lambda x, y, c: s.put("jacket", "front", x, y, c)
    if wear in ("jacket", "coat", "suit", "hoodie", "vest"):
        for side in SIDES[:4]: s.fill("jacket", side, top, folds=0.35)
        X, Y, w, h = s.face("jacket", "front")
        for y in range(h):
            half = 3 if wear == "suit" and y < 12 else 2 if wear != "hoodie" else 0
            for x in range(8 - half + (y // 5 if wear == "suit" and y < 12 else 0), 8 + half - (y // 5 if wear == "suit" and y < 12 else 0)): s.im.putpixel((X + x, Y + y), (0, 0, 0, 0)); s.put("body", "front", x, y, dark(inner, 0.08 * s.r.random()))
            for x in (8 - half - 1, 8 + half): F(x, y, dark(top, 0.4))
        for x in (3, 4, 5, 11, 12, 13): F(x, 15, dark(top, 0.42)); F(x, 16, light(top, 0.08))
        if wear == "suit":
            for y in range(2, 14): s.put("body", "front", 7, y, rgb("#8a2436")); s.put("body", "front", 8, y, dark(rgb("#8a2436"), 0.2))
        if wear == "hoodie":
            for x in range(4, 12): F(x, 15, dark(top, 0.35)); F(x, 21, dark(top, 0.3)); s.put("jacket", "back", x, 1, dark(top, 0.3)); s.put("jacket", "back", x, 5, dark(top, 0.35))
            for y in range(2, 8): F(6, y, (236, 232, 226)); F(9, y, (236, 232, 226))
        if wear != "vest":
            for sl in ("sleeveR", "sleeveL"):
                for side in SIDES[:4]: s.fill(sl, side, top, y1=18, folds=0.4)
        if wear == "coat":
            for pt in ("pantsR", "pantsL"):
                for side in SIDES[:4]: s.fill(pt, side, top, y1=13, folds=0.35)
    if wear == "stripes":
        for side in SIDES[:4]:
            for y in range(2, 22, 4):
                for x in range(16): s.put("body", side, x, y, inner); s.put("body", side, x, y + 1, dark(inner, 0.1))
    if wear == "print":
        for x in range(5, 11):
            for y in range(6, 13):
                if (x - 7.5) ** 2 + (y - 9) ** 2 < 10: s.put("body", "front", x, y, dark(inner, 0.12 * s.r.random()))
    if wear == "shirt":
        for y in range(2, 22): s.put("body", "front", 8, y, dark(top, 0.3))
        for y in range(3, 22, 4): s.put("body", "front", 7, y, inner)
        for x in (4, 5, 6, 9, 10, 11): s.put("body", "front", x, 1, light(top, 0.25))
    if wear == "uniform":
        for x in (11, 12): s.put("body", "front", x, 5, (230, 196, 90)); s.put("body", "front", x, 6, (190, 150, 60))
        for x in range(16):
            for side in SIDES[:4]: s.put("body", side, x, 20, (24, 22, 28)); s.put("body", side, x, 21, (36, 34, 40))
        for x in (1, 2, 13, 14): s.put("body", "front", x, 19, (24, 22, 28)); s.put("body", "front", x, 22, (24, 22, 28))
        for y in range(2, 14): s.put("body", "front", 7, y, (20, 22, 34)); s.put("body", "front", 8, y, (14, 16, 26))
    if wear == "armor":
        v = rgb("#23262c")
        for side in ("front", "back"): s.fill("jacket", side, v, y0=1, y1=19, folds=0.1)
        for side in ("left", "right"): s.fill("jacket", side, v, y0=6, y1=18)
        for x0 in (2, 6, 10):
            for x in range(x0, x0 + 4):
                for y in range(11, 17): F(x, y, dark(light(v, 0.12), 0.3 if x == x0 or y == 11 else 0))
        for x in range(4, 12): F(x, 5, (226, 230, 236)); s.put("jacket", "back", x + 0, 5, (226, 230, 236)); s.put("jacket", "back", x, 6, (200, 204, 212))
        for side in SIDES[:4]: s.fill("hat", side, rgb("#1c1f25"), y1=6 if side == "front" else 10)
        s.fill("hat", "top", rgb("#1c1f25"))
        for x in range(1, 15):
            for y in (6, 7, 8, 9): s.put("hat", "front", x, y, mix((70, 96, 116), (24, 34, 44), (y - 6) / 3), 215)
        for pt in ("pantsR", "pantsL"):
            for x in range(1, 7):
                for y in range(9, 14): s.put(pt, "front", x, y, v)
    if "apron" in extra:
        for x in range(3, 13):
            for y in range(6, 24): s.put("jacket", "front", x, y, dark((240, 238, 232), 0.08 * s.r.random() + 0.02 * (y % 5 == 0)))
        for pt, xs in (("pantsR", range(2, 8)), ("pantsL", range(0, 6))):
            for x in xs:
                for y in range(8): s.put(pt, "front", x, y, dark((240, 238, 232), 0.12 * s.r.random()))
    if "cook" in extra:
        s.fill("hat", "top", (246, 244, 240))
        for side in SIDES[:4]: s.fill("hat", side, (246, 244, 240), y1=5, folds=0.5)
    if "bandana" in extra or any(e.startswith("band:") for e in extra):
        c = rgb(next((e[5:] for e in extra if e.startswith("band:")), "#b03030"))
        for side in SIDES[:4]:
            for x in range(16):
                for y in (3, 4, 5): s.put("hat", side, x, y, dark(c, 0.3 if y == 5 else 0.1 * s.r.random()))
    if "chain" in extra:
        for x, y in ((5, 2), (6, 3), (7, 4), (8, 4), (9, 3), (10, 2)): F(x, y, (232, 196, 84))
    if "scarf" in extra:
        c = rgb("#c0503a")
        for side in SIDES[:4]:
            for x in range(16):
                for y in range(3): s.put("jacket", side, x, y, dark(c, 0.25 * (x % 3 == 0)))
        for y in range(3, 11):
            for x in (10, 11, 12): F(x, y, dark(c, 0.25 * (y % 3 == 0)))
    if "bag" in extra:
        for i in range(16): F(i, 2 + i, (70, 48, 34)); s.put("jacket", "back", 15 - i, 2 + i, (70, 48, 34)); F(i, 3 + i, (54, 36, 26))
    s.im.save(OUT / f"{name}.png")


if __name__ == "__main__":
    OUT.mkdir(parents=True, exist_ok=True)
    person("m1", "#d09868", "#241a14", "#38363c", "#2b3f66", "#1c1a1e", "short", "hoodie", ("stubble", "sneakers"))
    person("m2", "#5a3a28", "#141012", "#8c8058", "#3a4030", "#5a3624", "crop", "shirt", ("beard",))
    person("m3", "#f0c8a0", "#3a2a1c", "#3f7f8c", "#26304a", "#202024", "curly", "print", ("sneakers",))
    person("m4", "#8a5a38", "#141210", "#c9a227", "#3a4148", "#e8e6e0", "short", "jacket", ("glasses", "sneakers"))
    person("m5", "#e6b088", "#8a5a2a", "#5a6a3a", "#4a3626", "#2a1c14", "short", "vest", ("beard", "beanie:#7a3a2a"))
    person("m6", "#ecc49c", "#a4a4a8", "#d8d0c0", "#cfc6b8", "#3a2a20", "crop", "suit", ("glasses",))
    person("f1", "#f0c8a0", "#d8603a", "#e8c93a", "#3b5490", "#f0f0f0", "long", "stripes", ("sneakers",), "#3f6a4a")
    person("f2", "#d09868", "#2a1a12", "#a03050", "#2e2030", "#d03050", "bun", "tee", ("lipstick", "skirt"))
    person("f3", "#5a3626", "#18100e", "#2f8f7c", "#1f2a30", "#f8c630", "afro", "jacket", ("sneakers", "lipstick"))
    person("f4", "#e8b48c", "#dedee6", "#8060a0", "#4c3c5c", "#30222e", "bob", "coat", ("scarf",))
    person("f5", "#f0c8a0", "#15161e", "#1c1c24", "#101014", "#141418", "bob", "jacket", ("shades",))
    person("g1", "#8a5a38", "#15120f", "#702a2a", "#1e1e24", "#e8e8e8", "crop", "hoodie", ("chain", "sneakers"))
    person("g2", "#6a4630", "#15120f", "#c04a3a", "#22262e", "#dcdcdc", "short", "jacket", ("chain", "band:#22262e"))
    person("g3", "#5a3626", "#15110f", "#b84838", "#22262e", "#d8dada", "short", "coat", ("beard", "beanie:#2a2e36"))
    person("s1", "#c88a5c", "#c8c8c8", "#6a5a48", "#3c342c", "#1a1612", "curly", "coat", ("beard", "beanie:#5a4a3a"))
    person("clerk", "#e0ac82", "#2c1c14", "#1f8a5b", "#2a2c34", "#1a1a1e", "short", "shirt", ("apron",))
    person("cook", "#e6b890", "#1c1816", "#f0ede6", "#3a3c44", "#1a1a1e", "crop", "shirt", ("apron", "cook"))
    person("dealer", "#b07a52", "#18120e", "#2a3038", "#1c1e24", "#101012", "short", "coat", ("shades", "beanie:#16181c", "stubble"))
    person("cop", "#e0ac82", "#2a1c14", "#27406a", "#1b2740", "#121418", "crop", "uniform", ("cap:#1b2740",))
    person("cop2", "#7a4e34", "#15110f", "#27406a", "#1b2740", "#121418", "bun", "uniform", ("cap:#1b2740",))
    person("swat", "#d8a47a", "#2a1c14", "#30353d", "#23272e", "#101216", "bald", "armor")
    for i, (c, wear) in enumerate((("#39704a", "hoodie"), ("#96302c", "jacket"), ("#b98a2c", "vest"), ("#64488f", "suit"))):
        dk = "#%02x%02x%02x" % dark(rgb(c), 0.45)
        person(f"gang{i}a", "#c08a60", "#1a1410", c, "#23262e", "#e6e6e6", "short", wear, ("chain", "band:" + c, "sneakers"))
        person(f"gang{i}b", "#7a4e34", "#120e0c", dk, "#2a3044", "#d8d8d8", "crop", "tee", ("cap:" + c, "chain", "stubble", "sneakers"))
        person(f"gang{i}c", "#e6b890", "#2a1a12", c, "#1c1e24", "#1a1a1e", "bun", "jacket", ("shades", "lipstick"))
    r = random.Random(20); SKIN = ["#f4d0ac", "#ecc098", "#e0ac82", "#d09868", "#b47c50", "#8a5a38", "#6a4630", "#50301f"]; HAIR = ["#15120f", "#241a14", "#3a2a1c", "#5a3a22", "#8a5a2a", "#c89a50", "#d8603a", "#a4a4a8", "#dedee6", "#7a2a5a", "#2a6a7a"]
    hue = lambda s, v: "#%02x%02x%02x" % tuple(round(x * 255) for x in colorsys.hsv_to_rgb(r.random(), s, v))
    for i in range(1, 41):
        styles = ["short", "crop", "curly", "afro", "bald", "mohawk"] if i % 2 else ["long", "bob", "bun", "curly", "afro"]; wear = r.choice(["tee", "stripes", "print", "shirt", "hoodie", "jacket", "coat", "suit", "vest"])
        extra = [e for e, p in (("glasses", .2), ("shades", .1), ("scarf", .12), ("bag", .25), ("sneakers", .55), ("chain", .08)) if r.random() < p]
        extra += (["beard"] if r.random() < .22 else ["stubble"] if r.random() < .3 else []) if i % 2 else (["lipstick"] if r.random() < .45 else []) + (["skirt"] if r.random() < .3 else [])
        if r.random() < .2: extra.append(("cap:" if r.random() < .6 else "beanie:") + hue(.6, .5))
        person(f"p{i:02}", r.choice(SKIN), r.choice(HAIR), hue(r.uniform(.15, .75), r.uniform(.35, .85)), r.choice(["#26304a", "#2b3f66", "#22242a", "#4a3a2c", "#5a5a60", "#3a4030", hue(.35, .4)]), r.choice(["#e8e6e0", "#1a1a1e", "#5a3624", hue(.6, .7)]), r.choice(styles), wear, tuple(extra), r.choice(["#3a2a1c", "#3f6a4a", "#3a5a80", "#5a4030"]))
    print(len(list(OUT.glob("*.png"))), "skins")
    # Their pictures for the creative tab: seen from the front, down to the belt.
    ICONS = OUT.parent / "item/person"; ICONS.mkdir(parents=True, exist_ok=True)
    for f in OUT.glob("*.png"):
        im = Image.open(f).convert("RGBA"); k = im.width // 64; bust = Image.new("RGBA", (16 * k, 20 * k))
        for u, v, w, h, x, y in ((20, 20, 8, 12, 4, 8), (44, 20, 4, 12, 0, 8), (36, 52, 4, 12, 12, 8), (8, 8, 8, 8, 4, 0), (20, 36, 8, 12, 4, 8), (44, 36, 4, 12, 0, 8), (52, 52, 4, 12, 12, 8), (40, 8, 8, 8, 4, 0)):
            if im.height == 2 * im.width and v == 8 and u == 40: continue
            bust.alpha_composite(im.crop((u * k, v * k, (u + w) * k, (v + h) * k)), (x * k, y * k))
        side = Image.new("RGBA", (20 * k, 20 * k)); side.alpha_composite(bust, (2 * k, 0)); side.resize((80, 80), Image.NEAREST).save(ICONS / f.name)
