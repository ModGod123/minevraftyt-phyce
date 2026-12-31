"""Models the kit doesn't have: shop fittings, what the laptop sells, grass, and the bottles of the woods' air. Also draws their pictures. Run: python3 tools/props.py (needs numpy)"""
import math, random, sys
from pathlib import Path
import numpy as np
from PIL import Image
from hands import Piece, write

ROOT = Path(__file__).parent.parent / "src/main/resources/assets/phyce"
rgb = lambda h: tuple(int(h[i:i + 2], 16) / 255 for i in (1, 3, 5))
R = random.Random(7)


class Thing(Piece):
    """A piece whose faces are given one by one, counter-clockwise from outside."""
    def __init__(self, name="model"): super().__init__(name, (0, 0, 0))

    def face(self, pts, c, m=(150, 0, 0, 0)):
        b = len(self.p); u = np.subtract(pts[1], pts[0]); v = np.subtract(pts[2], pts[0]); n = np.cross(u, v); n = n / (np.linalg.norm(n) or 1)
        for q in pts: self.p.append(tuple(map(float, q))); self.c.append((*c, 1) if len(c) == 3 else c); self.m.append(m); self.n.append(tuple(map(float, n)))
        for k in range(1, len(pts) - 1): self.i += [b, b + k, b + k + 1]

    def box(self, x0, y0, z0, x1, y1, z1, c, b=0.012, m=(150, 0, 0, 0)):
        """A box with its edges taken off, so that they catch the light."""
        b = min(b, (x1 - x0) / 3, (y1 - y0) / 3, (z1 - z0) / 3); lo, hi = (x0, y0, z0), (x1, y1, z1); corner = {}
        for sx in (0, 1):
            for sy in (0, 1):
                for sz in (0, 1):
                    s = (sx, sy, sz); base = [hi[k] if s[k] else lo[k] for k in range(3)]; inn = [base[k] - b if s[k] else base[k] + b for k in range(3)]
                    corner[s] = [tuple(base[j] if j == k else inn[j] for j in range(3)) for k in range(3)]
        bright = tuple(min(1, v * 1.12) for v in c)
        for k in range(3):
            i, j = (k + 1) % 3, (k + 2) % 3
            for side in (0, 1):
                ring = []
                for a, d in ((0, 0), (1, 0), (1, 1), (0, 1)): s = [0, 0, 0]; s[k], s[i], s[j] = side, a, d; ring.append(corner[tuple(s)][k])
                self.face(ring if side else ring[::-1], c, m)
            for a in (0, 1):
                for d in (0, 1):  # the edge that runs along k
                    s0, s1 = [0, 0, 0], [0, 0, 0]; s0[i] = s1[i] = a; s0[j] = s1[j] = d; s1[k] = 1; q = [corner[tuple(s0)][i], corner[tuple(s1)][i], corner[tuple(s1)][j], corner[tuple(s0)][j]]; self.face(q if a != d else q[::-1], bright, m)
        for s, q in corner.items(): self.face(q if sum(s) % 2 else q[::-1], bright, m)

    def rod(self, a, b, r, c, seg=8, m=(90, 0, 0, 0)):
        d = np.subtract(b, a); d = d / np.linalg.norm(d); u = np.cross(d, (0, 1, 0) if abs(d[1]) < 0.9 else (1, 0, 0)); u = u / np.linalg.norm(u); v = np.cross(d, u); base = len(self.p)
        for e in (a, b):
            for s in range(seg): n = math.cos(2 * math.pi * s / seg) * u + math.sin(2 * math.pi * s / seg) * v; self.p.append(tuple(map(float, np.add(e, r * n)))); self.n.append(tuple(map(float, n))); self.c.append((*c, 1)); self.m.append(m)
        for s in range(seg): p, q = base + s, base + (s + 1) % seg; self.i += [p, q, p + seg, q, q + seg, p + seg]

    def lathe(self, x, z, prof, c, seg=20, m=(90, 0, 0, 0)):
        """prof: (height, radius[, color]) from the bottom up."""
        for k in range(len(prof) - 1):
            (y0, r0, *c0), (y1, r1, *c1) = prof[k], prof[k + 1]; col = c0[0] if c0 else c
            for s in range(seg):
                a, b = 2 * math.pi * s / seg, 2 * math.pi * (s + 1) / seg; P = lambda r, y, t: (x + r * math.cos(t), y, z + r * math.sin(t)); q = [P(r0, y0, b), P(r0, y0, a), P(r1, y1, a), P(r1, y1, b)]
                base = len(self.p); sl = r0 - r1; h = (y1 - y0) or 1e-6; ln = math.hypot(sl, h)
                if r0 < 1e-5: q = [q[0], q[2], q[3]]; ang = (b, a, b)
                elif r1 < 1e-5: q = [q[0], q[1], q[2]]; ang = (b, a, a)
                else: ang = (b, a, a, b)
                if h < 1e-4 and r1 < r0: nn = lambda t: (0, 1, 0)
                elif h < 1e-4: nn = lambda t: (0, -1, 0)
                else: nn = lambda t: (math.cos(t) * h / ln, sl / ln, math.sin(t) * h / ln)
                for pt, t in zip(q, ang): self.p.append(pt); self.c.append((*col, 1) if len(col) == 3 else col); self.m.append(m); self.n.append(nn(t))
                for t in range(1, len(q) - 1): self.i += [base, base + t, base + t + 1]


def glow(k): return (120, 0, k, 0)
def goods(t, x0, x1, y, z, tall, colors, kinds):
    x = x0
    while x < x1 - 0.05:
        w = R.uniform(0.055, 0.13); h = R.uniform(0.6, 0.95) * tall; c = rgb(R.choice(colors)); k = R.choice(kinds); w = min(w, x1 - x)
        for row in (0, 0.13):
            if k == "box": t.box(x + 0.005, y, z + row, x + w - 0.005, y + h, z + row + 0.1, c, 0.006)
            elif k == "can": t.lathe(x + w / 2, z + row + 0.05, [(y, 0), (y, 0.03), (y + 0.008, 0.034), (y + 0.115, 0.034), (y + 0.125, 0.028, rgb("#c8ccd0")), (y + 0.125, 0)], c, 10, (60, 120, 0, 0))
            else: t.lathe(x + w / 2, z + row + 0.05, [(y, 0), (y, 0.036), (y + h * 0.55, 0.036), (y + h * 0.72, 0.014), (y + h * 0.95, 0.013, rgb("#d8c8a0")), (y + h * 0.95, 0)], c, 10, (30, 20, 0, 0))
        x += w


def counter():
    t = Thing(); wood, top = rgb("#6b4630"), rgb("#d8d2c4"); t.box(-1.2, 0.0, -0.36, 1.2, 0.08, 0.36, rgb("#2a2624")); t.box(-1.2, 0.08, -0.38, 1.2, 0.98, 0.38, wood, 0.015)
    for i in range(6): t.box(-1.16 + i * 0.39, 0.16, -0.395, -0.81 + i * 0.39, 0.9, -0.375, rgb("#80563b"), 0.008)
    t.box(-1.26, 0.98, -0.43, 1.26, 1.04, 0.43, top, 0.012, (60, 0, 0, 0)); t.box(0.42, 1.04, -0.22, 0.86, 1.14, 0.22, rgb("#24262b")); t.box(0.46, 1.14, -0.02, 0.82, 1.4, 0.06, rgb("#2e3138")); t.box(0.49, 1.18, 0.055, 0.79, 1.37, 0.066, rgb("#7fd8e8"), 0.003, glow(150))
    for i in range(5): t.box(-1.05 + i * 0.13, 1.04, -0.3, -0.95 + i * 0.13, 1.14 + 0.02 * (i % 2), -0.14, rgb(R.choice(["#d8472f", "#2f7fc0", "#f0c030", "#3f9a55"])), 0.006)
    t.lathe(-0.2, -0.1, [(1.04, 0), (1.04, 0.07), (1.2, 0.075), (1.2, 0.06), (1.05, 0.055), (1.05, 0)], rgb("#e8e2d4"), 18); return [t]
def shelf():
    t = Thing(); steel = rgb("#d6d2c8"); t.box(-0.8, 0, 0.18, 0.8, 1.95, 0.22, rgb("#b8b4aa"))
    for x in (-0.8, 0.76): t.box(x, 0, -0.22, x + 0.04, 1.95, 0.22, steel)
    for i, y in enumerate((0.1, 0.55, 1.0, 1.45)): t.box(-0.78, y, -0.22, 0.78, y + 0.03, 0.18, steel); t.box(-0.78, y - 0.02, -0.235, 0.78, y + 0.045, -0.222, rgb("#f0c030"), 0.004); goods(t, -0.74, 0.74, y + 0.03, -0.17, 0.34, ["#d8472f", "#2f7fc0", "#f0c030", "#3f9a55", "#e8e2d4", "#e08030", "#8a4ab0"], ["box", "box", "can", "bottle"])
    return [t]
def fridge():
    t = Thing(); w = rgb("#e6e8ea")
    t.box(-0.5, 0, -0.3, 0.5, 0.18, 0.36, rgb("#2b2e33")); t.box(-0.5, 0.18, 0.3, 0.5, 2.05, 0.36, w); t.box(-0.5, 0.18, -0.3, -0.46, 2.05, 0.3, w); t.box(0.46, 0.18, -0.3, 0.5, 2.05, 0.3, w); t.box(-0.5, 1.84, -0.34, 0.5, 2.08, 0.3, rgb("#c8261e"), 0.01, glow(60)); t.box(-0.46, 0.2, 0.28, 0.46, 1.84, 0.3, rgb("#f4fbff"), 0.002, glow(120))
    for y in (0.2, 0.6, 1.0, 1.4): t.box(-0.46, y, -0.24, 0.46, y + 0.015, 0.28, rgb("#c8ced4"), 0.004); goods(t, -0.43, 0.43, y + 0.015, -0.2, 0.3, ["#d8302a", "#2f9ad8", "#3f9a55", "#f0a030", "#e8e2d4"], ["can", "bottle"])
    for x in (-0.48, 0.42): t.box(x, 0.2, -0.335, x + 0.06, 1.84, -0.3, rgb("#3a3f46"))
    t.box(0.35, 0.8, -0.38, 0.38, 1.3, -0.35, rgb("#aeb4ba"), 0.006, (40, 200, 0, 0)); g = Thing("glass"); g.face([(-0.42, 0.2, -0.32), (-0.42, 1.84, -0.32), (0.42, 1.84, -0.32), (0.42, 0.2, -0.32)], (0.8, 0.92, 1, 0.16), (10, 0, 0, 0)); return [t, g]
def grill():
    t = Thing(); s = rgb("#aab0b6"); t.box(-0.9, 0, -0.4, 0.9, 0.9, 0.4, s, 0.015, (70, 180, 0, 0)); t.box(-0.95, 0.9, -0.45, 0.95, 0.95, 0.45, s, 0.01, (50, 200, 0, 0))
    for i, x in enumerate((-0.5, 0.35)): t.lathe(x, 0, [(0.95, 0.12), (1.0, 0.26), (1.1, 0.33), (1.11, 0.32), (1.01, 0.24), (0.98, 0), ], rgb("#26282c"), 28, (80, 160, 0, 0)); t.box(x - 0.02, 1.07, -0.62, x + 0.02, 1.1, -0.32, rgb("#7a4a2a"), 0.006); [t.box(x + R.uniform(-0.17, 0.13), 1.0, R.uniform(-0.15, 0.1), x + R.uniform(0.0, 0.2), 1.045, R.uniform(0.0, 0.2), rgb(R.choice(["#e0a050", "#5a9a3a", "#c85a2a", "#f0d890"])), 0.01) for _ in range(9)]
    for i in range(4): t.lathe(-0.6 + i * 0.4, -0.41, [(0.7, 0), (0.7, 0.03), (0.74, 0.03), (0.74, 0)], rgb("#c8302a"), 12)
    return [t]
def blade(t, x, z, h, w, lean, a, c0, c1, n=5):
    d, e = (math.cos(a), math.sin(a)), (-math.sin(a), math.cos(a)); P = lambda k, s: (x + d[0] * lean * k * k + e[0] * w * s * (1 - k ** 1.5), h * k * (1 - 0.18 * lean * k), z + d[1] * lean * k * k + e[1] * w * s * (1 - k ** 1.5))
    for k in range(n):
        a0, a1 = k / n, (k + 1) / n; c = tuple(c0[j] + (c1[j] - c0[j]) * a1 for j in range(3))
        for q in ([P(a0, -1), P(a0, 1), P(a1, 1), P(a1, -1)], [P(a0, 1), P(a0, -1), P(a1, -1), P(a1, 1)]): t.face(q, c, (210, 0, 0, 0)); 
def grass():
    t = Thing()
    for _ in range(46): blade(t, R.gauss(0, 0.13), R.gauss(0, 0.13), R.uniform(0.25, 0.62), 0.014, R.uniform(0.05, 0.3), R.random() * 6.28, rgb("#234a22"), rgb(R.choice(["#7fae4a", "#93b85a", "#6a9a40"])), 4)
    return [t]
def fern():
    t = Thing()
    for i in range(11):
        a = i * 2.4 + R.uniform(-0.2, 0.2); ln = R.uniform(0.42, 0.6); d = (math.cos(a), math.sin(a)); e = (-d[1], d[0]); H = lambda k: ln * (1.25 * k - 0.95 * k * k)
        for s in range(13):
            k = (s + 1) / 14; w = 0.13 * math.sin(math.pi * min(1, k * 0.9 + 0.12)) * ln * 1.6; x, y, z = d[0] * ln * k, H(k) + 0.03, d[1] * ln * k; c = tuple(rgb("#2c5a2a")[j] * (1 - k) + rgb("#7fb04a")[j] * k for j in range(3))
            for side in (-1, 1):
                q = [(x - d[0] * 0.018, y, z - d[1] * 0.018), (x + d[0] * 0.018, y, z + d[1] * 0.018), (x + d[0] * 0.03 + e[0] * w * side, y - 0.025, z + d[1] * 0.03 + e[1] * w * side)]; t.face(q, c, (200, 0, 0, 0)); t.face(q[::-1], c, (200, 0, 0, 0))
    return [t]
def bottle():
    t = Thing(); t.lathe(0, 0, [(0.0, 0), (0.0, 0.034), (0.006, 0.038), (0.085, 0.038), (0.1, 0.03), (0.1, 0)], (0.95, 0.95, 0.95), 24, (40, 0, 170, 255))
    for i in range(16): a = i * 0.9; r = 0.018 + 0.008 * math.sin(i); y = 0.02 + i * 0.0045; t.lathe(r * math.cos(a), r * math.sin(a), [(y - 0.004, 0), (y, 0.004), (y + 0.004, 0)], (1, 1, 1), 6, (40, 0, 255, 0))
    t.lathe(0, 0, [(0.138, 0.012), (0.142, 0.0165), (0.165, 0.0165), (0.168, 0.014), (0.168, 0)], rgb("#a87a4c"), 16, (210, 0, 0, 0)); t.box(-0.024, 0.03, -0.0425, 0.024, 0.066, -0.041, rgb("#efe6cc"), 0.001)
    g = Thing("glass"); g.lathe(0, 0, [(0.0, 0.041), (0.09, 0.041), (0.112, 0.03), (0.124, 0.0155), (0.142, 0.0155), (0.146, 0.018), (0.15, 0.0155)], (0.85, 0.95, 1, 0.28), 24, (10, 0, 0, 0)); return [t, g]
def packet(c, mark):
    t = Thing(); t.box(-0.05, 0, -0.004, 0.05, 0.14, 0.004, rgb(c), 0.003); t.box(-0.05, 0.128, -0.0055, 0.05, 0.14, 0.0055, rgb("#f4ecd8"), 0.002); t.box(-0.036, 0.03, -0.0062, 0.036, 0.095, -0.0045, rgb("#f4ecd8"), 0.002)
    for i in range(5): a = 0.5 + i * 0.53; blade_flat(t, 0, 0.042, -0.0068, a, 0.036, rgb(mark))
    return [t]
def blade_flat(t, x, y, z, a, ln, c):
    d = (math.cos(a), math.sin(a)); e = (-d[1], d[0]); q = [(x, y, z), (x + d[0] * ln * 0.5 + e[0] * ln * 0.14, y + d[1] * ln * 0.5 + e[1] * ln * 0.14, z), (x + d[0] * ln, y + d[1] * ln, z), (x + d[0] * ln * 0.5 - e[0] * ln * 0.14, y + d[1] * ln * 0.5 - e[1] * ln * 0.14, z)]; t.face(q, c); 
def sack(c, label, w=0.17, h=0.27, d=0.075):
    t = Thing(); seg, rows = 28, 14
    P = lambda s, r: (lambda a, v: (lambda k, f: ((w * k * f[0]), v * h, d * k * f[1]))((math.sin(math.pi * min(1, max(0.0, v * 0.86 + 0.12))) ** 0.35) * (1 + 0.03 * math.sin(a * 5 + v * 9)), (math.copysign(abs(math.cos(a)) ** 0.6, math.cos(a)), math.copysign(abs(math.sin(a)) ** 0.8, math.sin(a)))))(2 * math.pi * s / seg, r / rows)
    for r in range(rows):
        for s in range(seg): t.face([P(s + 1, r), P(s, r), P(s, r + 1), P(s + 1, r + 1)], rgb(label) if 4 <= r < 9 and 15 <= s < 27 else rgb(c), (190, 0, 0, 0))
    t.box(-w * 0.82, h * 0.97, -0.008, w * 0.82, h * 1.06, 0.008, rgb(c), 0.003); return [t]
def jug():
    t = Thing(); t.lathe(0, 0, [(0, 0), (0, 0.055), (0.01, 0.062), (0.15, 0.062), (0.185, 0.045), (0.21, 0.02), (0.225, 0.02)], rgb("#3f8a4a"), 24, (70, 0, 0, 0)); t.lathe(0, 0, [(0.222, 0.026), (0.255, 0.026), (0.255, 0)], rgb("#f0c030"), 18); t.lathe(0, 0, [(0.045, 0.0632), (0.125, 0.0632)], rgb("#f4ecd8"), 24)
    for i in range(5): blade_flat(t, 0, 0.055, -0.0655, 0.5 + i * 0.53, 0.05, rgb("#3f8a4a"))
    return [t]
def bags():
    t = Thing()
    for i in range(9): y = i * 0.007; a = R.uniform(-0.012, 0.012); t.box(-0.08 + a, y, -0.055 - a, 0.08 + a, y + 0.006, 0.055 - a, (0.86, 0.9, 0.93), 0.002, (30, 0, 0, 0)); t.box(-0.08 + a, y + 0.001, 0.045 - a, 0.08 + a, y + 0.0068, 0.05 - a, rgb("#c8302a"), 0.001)
    return [t]
def pot():
    t = Thing(); c = rgb("#b5623c"); t.lathe(0, 0, [(0, 0), (0, 0.105), (0.19, 0.145), (0.19, 0.162), (0.235, 0.168), (0.235, 0.146), (0.2, 0.138), (0.2, 0, rgb("#2e2018"))], c, 28, (200, 0, 0, 0))
    for i in range(26): a = R.random() * 6.28; r = R.uniform(0, 0.125); t.lathe(r * math.cos(a), r * math.sin(a), [(0.197, 0), (0.202, R.uniform(0.006, 0.014)), (0.21, 0)], rgb(R.choice(["#3a2a1e", "#4a3626", "#271b14"])), 6, (230, 0, 0, 0))
    return [t]
def drip():
    t = Thing(); P = lambda i: ((0.1 + 0.004 * math.sin(i * 0.5)) * math.cos(i * 0.33), 0.01 + i * 0.0006, (0.1 + 0.004 * math.sin(i * 0.5)) * math.sin(i * 0.33))
    for i in range(78): t.rod(P(i), P(i + 1), 0.0075, rgb("#2a2f34"))
    for i in range(0, 78, 13): x, y, z = P(i); t.lathe(x, z, [(y, 0.011), (y + 0.03, 0.011), (y + 0.04, 0.003), (y + 0.05, 0)], rgb("#e0522f"), 10)
    t.lathe(0, 0, [(0, 0), (0, 0.045), (0.06, 0.045), (0.066, 0.036), (0.066, 0)], rgb("#e8e6e0"), 20); t.box(-0.02, 0.066, -0.015, 0.02, 0.068, 0.015, rgb("#5fd8a0"), 0.0005, glow(180)); return [t]
def scissors():
    t = Thing(); s = rgb("#c4cad0")
    for k in (-1, 1):
        for i in range(8): x0, x1 = k * (-0.016 + 0.0055 * i) * 0.6, 0; y = 0.1 + i * 0.016; w = 0.011 * (1 - i / 8.5); t.box(k * (0.003 + i * 0.0022) - w / 2, y, -0.003 * k - 0.0015, k * (0.003 + i * 0.0022) + w / 2, y + 0.0165, -0.003 * k + 0.0015, s, 0.0006, (30, 230, 0, 0))
        for i in range(26):
            a = 2 * math.pi * i / 26; t.lathe(k * 0.034 + 0.024 * math.cos(a), 0, [(0.036 + 0.034 * math.sin(a) - 0.006, 0), (0.036 + 0.034 * math.sin(a), 0.0065), (0.036 + 0.034 * math.sin(a) + 0.006, 0)], rgb("#a03050"), 7)
        for i in range(5): t.lathe(k * (0.022 - i * 0.004), 0, [(0.066 + i * 0.008 - 0.006, 0), (0.066 + i * 0.008, 0.006), (0.066 + i * 0.008 + 0.006, 0)], rgb("#a03050"), 7)
    t.lathe(0, 0, [(0.098, 0), (0.104, 0.007), (0.11, 0)], rgb("#e0b040"), 10, (40, 220, 0, 0)); return [t]
def press():
    t = Thing(); iron = rgb("#3a4048"); t.box(-0.16, 0, -0.11, 0.16, 0.035, 0.11, iron, 0.008, (90, 160, 0, 0)); t.box(-0.13, 0.035, 0.05, -0.09, 0.3, 0.09, iron, 0.006, (90, 160, 0, 0)); t.box(0.09, 0.035, 0.05, 0.13, 0.3, 0.09, iron, 0.006, (90, 160, 0, 0)); t.box(-0.15, 0.27, 0.0, 0.15, 0.32, 0.1, iron, 0.008, (90, 160, 0, 0)); t.lathe(0, 0.03, [(0.13, 0), (0.13, 0.05), (0.15, 0.05), (0.15, 0.016), (0.4, 0.016), (0.4, 0)], rgb("#c4cad0"), 16, (30, 220, 0, 0)); t.box(-0.13, 0.36, 0.022, 0.13, 0.378, 0.038, rgb("#c4cad0"), 0.004, (30, 220, 0, 0))
    for x in (-0.13, 0.13): t.lathe(x, 0.03, [(0.348, 0), (0.355, 0.018), (0.383, 0.018), (0.39, 0)], rgb("#c8302a"), 12)
    for i in range(4):
        for j in range(3): t.lathe(-0.08 + i * 0.053, -0.05 + j * 0.05 - 0.02, [(0.036, 0.016), (0.048, 0.013), (0.053, 0)], rgb("#ff7fa8"), 10, (20, 0, 40, 0))
    return [t]


def picture(pieces, path, paint=(1, 1, 1), size=64, yaw=0.6, pitch=0.42):
    S = size * 4; img = np.zeros((S, S, 4)); depth = np.full((S, S), -1e9); cy, sy, cp, sp = math.cos(yaw), math.sin(yaw), math.cos(pitch), math.sin(pitch); M = np.array([[-cy, 0, sy], [-sy * -sp * -1, cp, -cy * -sp * -1], [-sy * cp, sp, -cy * cp]]); M[1] = np.cross(M[2], M[0])
    P = [np.array(p.p) @ M.T for p in pieces]; allp = np.concatenate(P); lo, hi = allp.min(0), allp.max(0); k = S * 0.9 / max(hi[0] - lo[0], hi[1] - lo[1]); mid = (lo + hi) / 2; L = np.array([-0.35, 0.8, 0.5]); L = L / np.linalg.norm(L)
    for p, q in sorted(zip(pieces, P), key=lambda a: a[0].name == "glass"):
        xy = (q[:, :2] - mid[:2]) * [k, -k] + S / 2; N = np.array(p.n) @ M.T; C = np.array(p.c); mat = np.array(p.m)
        for t in range(0, len(p.i), 3):
            a, b, c = p.i[t:t + 3]; A, B, D = xy[a], xy[b], xy[c]; area = (B[0] - A[0]) * (D[1] - A[1]) - (B[1] - A[1]) * (D[0] - A[0])
            if abs(area) < 1e-9 or (area > 0 and p.name != "glass"): continue
            x0, x1 = int(max(0, min(A[0], B[0], D[0]))), int(min(S - 1, max(A[0], B[0], D[0]) + 1)); y0, y1 = int(max(0, min(A[1], B[1], D[1]))), int(min(S - 1, max(A[1], B[1], D[1]) + 1)); X, Y = np.meshgrid(np.arange(x0, x1 + 1) + 0.5, np.arange(y0, y1 + 1) + 0.5)
            u = ((B[0] - X) * (D[1] - Y) - (B[1] - Y) * (D[0] - X)) / area; v = ((D[0] - X) * (A[1] - Y) - (D[1] - Y) * (A[0] - X)) / area; w = 1 - u - v; z = u * q[a, 2] + v * q[b, 2] + w * q[c, 2]; inside = (u >= -1e-6) & (v >= -1e-6) & (w >= -1e-6) & (z > depth[y0:y1 + 1, x0:x1 + 1])
            if not inside.any(): continue
            n = N[a] + N[b] + N[c]; n = n / (np.linalg.norm(n) or 1); n = n if n[2] > 0 else -n; col = C[[a, b, c]].mean(0); tint = np.array(paint) if mat[a][3] else np.ones(3); g = mat[a][2] / 255; lit = (0.42 + 0.62 * max(0, n @ L)) * (1 - g) + 1.05 * g; spec = max(0, (2 * (n @ L) * n - L)[2]) ** 24 * (1 - mat[a][0] / 255) * 0.7; rgbv = np.clip(col[:3] * tint * lit + spec, 0, 1); al = col[3] + spec
            tile = img[y0:y1 + 1, x0:x1 + 1]
            if p.name == "glass": tile[inside, :3] = tile[inside, :3] * (1 - al) + rgbv * al; tile[inside, 3] = np.maximum(tile[inside, 3], min(1, al + 0.15))
            else: tile[inside, :3] = rgbv; tile[inside, 3] = 1; depth[y0:y1 + 1, x0:x1 + 1][inside] = z[inside]
    im = Image.fromarray((np.clip(img, 0, 1) * 255).astype(np.uint8), "RGBA"); im = Image.alpha_composite(Image.new("RGBA", im.size), im).resize((size, size), Image.LANCZOS); path.parent.mkdir(parents=True, exist_ok=True); im.save(path)


def static(seed):
    """The television's picture: snow, with a word in it."""
    t = Thing(); r = random.Random(seed); w, h = 42, 30; font = {"A": "0e11111f111111", "G": "0e11101713110f", "I": "0e04040404040e", "N": "11191915131311"}; on = set()
    for i, ch in enumerate("AGAIN"):
        for y in range(7):
            for x in range(5):
                if int(font[ch][y * 2:y * 2 + 2], 16) >> (4 - x) & 1: on.add((6 + i * 6 + x, 18 - y))
    for x in range(w):
        for y in range(h):
            v = 0.97 if (x, y) in on else r.choice((0.05, 0.12, 0.2, 0.35, 0.5)) * (0.35 if 4 < x < 37 and 10 < y < 20 else 1); X = 0.42 - x * 0.02; Y = 0.53 + y * 0.02; t.face([(X, Y, -0.226), (X - 0.02, Y, -0.226), (X - 0.02, Y + 0.02, -0.226), (X, Y + 0.02, -0.226)], (v, v, v * 1.04 if v < 0.9 else 1), glow(200))
    return [t]
def tube():
    t = Thing(); t.box(-0.39, -0.01, -0.11, 0.39, 0.001, 0.11, rgb("#c08aff"), 0.002, glow(255)); return [t]

def lens():
    t = Thing(); n = 20; t.face([(0.13 * math.cos(2 * math.pi * i / n), 0.13 * math.sin(2 * math.pi * i / n), 0.004) for i in range(n)], (1, 1, 1), (20, 0, 255, 255)); return [t]


ALL = {"counter": counter, "shelf": shelf, "fridge": fridge, "grill": grill, "grass": grass, "fern": fern, "bottle": bottle, "seeds": lambda: packet("#2f5a48", "#2f8a5a"), "cutting": lambda: packet("#5a3a68", "#8a4ab0"), "soil": lambda: sack("#4a3424", "#d8b070"), "sugar": lambda: sack("#f0ece4", "#ff9ac0", 0.09, 0.16, 0.05), "feed": jug, "bags": bags, "drip": drip, "blades": scissors, "press": press, "pot": pot}
if __name__ == "__main__":
    import json
    woods = json.load(open(ROOT.parent.parent / "data/phyce/woods.json")); woods = woods["woods"] if isinstance(woods, dict) else woods; sheet = Image.new("RGBA", (128 * 6, 128 * 6), (60, 44, 72, 255)); n = 0
    index = json.load(open(ROOT / "meshes/index.json"))
    for name, make in ALL.items():
        ps = make(); picture(ps, ROOT / f"textures/item/own/{name}.png")
        if name in ("counter", "shelf", "fridge", "grill"):  # like the kit's furniture they look along +z
            for p in ps: p.p = [(-x, y, -z) for x, y, z in p.p]; p.n = [(-x, y, -z) for x, y, z in p.n]
        write(ROOT / f"meshes/own/{name}.glb", ps); P = [[p.p[i][k] for p in ps for i in range(len(p.p))] for k in range(3)]; index[f"own/{name}"] = {"triangles": sum(len(p.i) for p in ps) // 3, "size": [round(max(v) - min(v), 3) for v in P], "nodes": [p.name for p in ps], "info": {}}
        i = Image.open(ROOT / f"textures/item/own/{name}.png").resize((128, 128)); sheet.alpha_composite(i, (n % 6 * 128, n // 6 * 128)); n += 1
    for name, ps in [("tube", tube()), ("lens", lens())] + [(f"static_{i}", static(i)) for i in range(4)]: write(ROOT / f"meshes/hand/{name}.glb", ps)
    air = bottle()
    for i, w in enumerate(woods):
        g = w["glow"] if isinstance(w["glow"], str) else f"#{w['glow']:06x}"; picture(air, ROOT / f"textures/item/own/air_{i + 1}.png", rgb(g)); im = Image.open(ROOT / f"textures/item/own/air_{i + 1}.png").resize((128, 128))
        if n < 36: sheet.alpha_composite(im, (n % 6 * 128, n // 6 * 128)); n += 1
    sheet.save("/tmp/props.png"); (ROOT / "meshes/index.json").write_text(json.dumps(index))
