"""The police helicopter, assets/phyce/meshes/vehicle/helicopter.glb: the kit has none. Nose along -z, skids at y = 0. Run: python3 tools/helicopter.py"""
import math, sys
from pathlib import Path
sys.argv = [sys.argv[0]]
from hands import Piece, write

NAVY, WHITE, DARK, STEEL = (0.10, 0.14, 0.24), (0.86, 0.88, 0.9), (0.06, 0.065, 0.075), (0.5, 0.52, 0.55)

def solid(c, rough=90):
    return lambda ca, sa, z: (*(min(1, v * (0.9 + 0.1 * sa)) for v in c), 1)

def rod(piece, a, b, r, color, seg=10):
    """A round bar from a to b."""
    d = [b[k] - a[k] for k in range(3)]; ln = math.sqrt(sum(x * x for x in d)); d = [x / ln for x in d]
    up = (0, 1, 0) if abs(d[1]) < 0.9 else (1, 0, 0); u = (up[1] * d[2] - up[2] * d[1], up[2] * d[0] - up[0] * d[2], up[0] * d[1] - up[1] * d[0]); m = math.sqrt(sum(x * x for x in u)); u = [x / m for x in u]; v = [d[1] * u[2] - d[2] * u[1], d[2] * u[0] - d[0] * u[2], d[0] * u[1] - d[1] * u[0]]
    base = len(piece.p)
    for end in (a, b):
        for s in range(seg):
            t = 2 * math.pi * s / seg; piece.p.append(tuple(end[k] + r * (math.cos(t) * u[k] + math.sin(t) * v[k]) for k in range(3))); piece.c.append((*color, 1)); piece.m.append((90, 120, 0, 0)); piece.n.append([0, 0, 0])
    for s in range(seg):
        p, q = base + s, base + (s + 1) % seg; piece.i += [p, p + seg, q, q, p + seg, q + seg]

def blade(piece, w, l, t, color, tip, flat):
    """A thin wing out from the middle, both ways."""
    for way in (1, -1):
        base = len(piece.p)
        for k in range(7):
            x = way * l * k / 6; h = w * (1 if k < 5 else 0.8); c = tip if k >= 6 else color
            for a, b in ((-h, 0), (-h * 0.3, t), (h, 0), (-h * 0.3, -t)):
                piece.p.append((x, b, a) if flat else (b, a, x) if False else (b, x, a)); piece.c.append((*c, 1)); piece.m.append((110, 60, 0, 0)); piece.n.append([0, 0, 0])
        for k in range(6):
            for s in range(4):
                p, q = base + k * 4 + s, base + k * 4 + (s + 1) % 4; tri = [p, p + 4, q, q, p + 4, q + 4]
                piece.i += tri if (way > 0) == flat else [v for i in range(0, 6, 3) for v in (tri[i], tri[i + 2], tri[i + 1])]

body = Piece("body", (0, 0, 0))
paint = lambda ca, sa, z: ((*(WHITE if -0.25 < sa < 0.12 else NAVY), 1))
def tube(p, rings, shade, seg, rough, metal):
    n = len(p.m); p.tube(rings, shade, seg, rough); p.m[n:] = [(rough, metal, 0, 0)] * (len(p.m) - n)
hull = [((0, 1.12, -2.25), 0.12, 0.10), ((0, 1.1, -2.15), 0.42, 0.34), ((0, 1.12, -1.9), 0.62, 0.5), ((0, 1.18, -1.5), 0.78, 0.63), ((0, 1.28, -0.9), 0.88, 0.78), ((0, 1.36, -0.2), 0.92, 0.86), ((0, 1.38, 0.5), 0.9, 0.84), ((0, 1.44, 1.1), 0.72, 0.68), ((0, 1.56, 1.6), 0.42, 0.44), ((0, 1.62, 2.1), 0.26, 0.28), ((0, 1.7, 3.2), 0.2, 0.21), ((0, 1.8, 4.6), 0.13, 0.14), ((0, 1.84, 5.1), 0.07, 0.08)]
tube(body, list(reversed(hull)), paint, 40, 60, 90)
tube(body, list(reversed([((0, 2.18, -0.7), 0.1, 0.06), ((0, 2.2, -0.55), 0.34, 0.16), ((0, 2.24, 0), 0.42, 0.22), ((0, 2.22, 0.7), 0.38, 0.2), ((0, 2.1, 1.25), 0.16, 0.12)])), solid(NAVY), 24, 70, 90)
rod(body, (0, 2.3, 0), (0, 2.66, 0), 0.07, STEEL)
for x in (-0.95, 0.95):
    rod(body, (x, 0.06, -1.7), (x, 0.06, 1.35), 0.055, DARK); rod(body, (x, 0.06, -1.7), (x * 0.98, 0.22, -2.0), 0.055, DARK)
    for z in (-0.95, 0.7): rod(body, (x, 0.06, z), (x * 0.55, 0.75, z), 0.045, DARK)
# Fins on the tail.
for a, b, w in (((0, 1.8, 4.75), (0, 2.75, 5.25), 0.22), ((0, 1.75, 4.8), (0, 1.25, 5.1), 0.16)):
    base = len(body.p)
    for (x, y, z), k in ((a, 1), (b, 0.6)):
        for dx, dz in ((0, -w * k), (0.03, 0), (0, w * k), (-0.03, 0)): body.p.append((x + dx, y, z + dz)); body.c.append((*WHITE, 1)); body.m.append((70, 60, 0, 0)); body.n.append([0, 0, 0])
    for s in range(4):
        p, q = base + s, base + (s + 1) % 4; body.i += [p, q, p + 4, q, q + 4, p + 4] if b[1] > a[1] else [p, p + 4, q, q, p + 4, q + 4]
    body.i += [base + 4, base + 6, base + 5, base + 4, base + 7, base + 6] if b[1] < a[1] else [base + 4, base + 5, base + 6, base + 4, base + 6, base + 7]
rod(body, (-0.75, 1.72, 4.3), (0.75, 1.72, 4.3), 0.045, NAVY)
tube(body, list(reversed([((0, 0.55, -1.72), 0.05, 0.05), ((0, 0.55, -1.7), 0.17, 0.17), ((0, 0.57, -1.4), 0.14, 0.14), ((0, 0.57, -1.36), 0.05, 0.05)])), solid(DARK), 18, 60, 120)
lamp = len(body.p); tube(body, list(reversed([((0, 0.55, -1.75), 0.1, 0.1), ((0, 0.55, -1.735), 0.14, 0.14)])), lambda ca, sa, z: (1, 0.96, 0.85, 1), 18, 60, 0); body.m[lamp:] = [(60, 0, 255, 0)] * (len(body.m) - lamp)

glass = Piece("glass", (0, 0, 0))
base = 0
for i, (z, y, w, h) in enumerate(((-2.12, 1.2, 0.40, 0.33), (-1.85, 1.27, 0.655, 0.51), (-1.5, 1.31, 0.80, 0.62), (-0.95, 1.38, 0.90, 0.76), (-0.35, 1.42, 0.935, 0.83))):
    for s in range(17):
        a = math.pi * (0.03 + 0.94 * s / 16); glass.p.append((w * math.cos(a), y + h * math.sin(a) * 0.98, z)); glass.c.append((0.09, 0.13, 0.17, 0.82)); glass.m.append((14, 0, 0, 0)); glass.n.append([0, 0, 0])
for i in range(4):
    for s in range(16):
        p, q = i * 17 + s, i * 17 + s + 1; glass.i += [p, p + 17, q, q, p + 17, q + 17]
rotor = Piece("rotor", (0, 2.66, 0)); blade(rotor, 0.14, 4.6, 0.018, DARK, (0.9, 0.75, 0.15), True)
base = Piece("x", (0, 0, 0)); blade(base, 0.14, 4.6, 0.018, DARK, (0.9, 0.75, 0.15), True); n = len(rotor.p)
rotor.p += [(-z, y, x) for x, y, z in base.p]; rotor.c += base.c; rotor.m += base.m; rotor.n += base.n; rotor.i += [n + v for v in base.i]
rod(rotor, (0, -0.06, 0), (0, 0.09, 0), 0.15, STEEL, 14)
tail = Piece("tail", (0.17, 1.86, 5.0)); blade(tail, 0.05, 0.62, 0.012, DARK, (0.8, 0.12, 0.1), False)
for p in (body, glass, rotor, tail): p.finish(False)
write(Path(__file__).parent.parent / "src/main/resources/assets/phyce/meshes/vehicle/helicopter.glb", [body, glass, rotor, tail])
print(sum(len(p.i) for p in (body, glass, rotor, tail)) // 3, "triangles")
