"""Makes the first-person hands: assets/phyce/meshes/hand/right.glb and left.glb.

Wrist at the origin, fingers along -z, back of the hand up. Each finger is three pieces, so that they can bend; every piece turns about its own knuckle.
Skin and sleeve are white with soft shading and full "paint", so that the game can give them the color of the player's own skin. Run: python3 tools/hands.py
"""
import json, math, struct
from pathlib import Path

OUT = Path(__file__).parent.parent / "src/main/resources/assets/phyce/meshes/hand"


class Piece:
    def __init__(self, name, at):
        self.name, self.at = name, at
        self.p, self.n, self.c, self.m, self.i = [], [], [], [], []

    def tube(self, rings, shade, seg=20, rough=140):
        """rings: (center, half width, half height, tilt) from back to front; closed at both ends."""
        base = len(self.p)
        for (cx, cy, cz), w, h in rings:
            for s in range(seg):
                a = 2 * math.pi * s / seg
                # A little squarer than an ellipse: flesh over bone.
                ca, sa = math.cos(a), math.sin(a)
                k = (abs(ca) ** 2.5 + abs(sa) ** 2.5) ** (-1 / 2.5)
                self.p.append((cx + w * k * ca, cy + h * k * sa, cz))
                self.c.append(shade(ca, sa, cz))
                self.m.append((rough, 0, 0, 255))
                self.n.append([0, 0, 0])
        rows = len(rings)
        for r in range(rows - 1):
            for s in range(seg):
                a, b = base + r * seg + s, base + r * seg + (s + 1) % seg
                self.i += [a, b, a + seg, b, b + seg, a + seg]
        for r, turn in ((0, 1), (rows - 1, 0)):
            mid = len(self.p); c = rings[r][0]
            self.p.append(c); self.c.append(shade(0, 0, c[2])); self.m.append((rough, 0, 0, 255)); self.n.append([0, 0, 0])
            for s in range(seg):
                a, b = base + r * seg + s, base + r * seg + (s + 1) % seg
                self.i += [mid, b, a] if turn else [mid, a, b]

    def finish(self, mirror):
        if mirror:
            self.at = (-self.at[0], self.at[1], self.at[2]); self.p = [(-x, y, z) for x, y, z in self.p]
        else:
            self.i = [v for t in range(0, len(self.i), 3) for v in (self.i[t], self.i[t + 2], self.i[t + 1])]
        for t in range(0, len(self.i), 3):
            a, b, c = (self.p[v] for v in self.i[t:t + 3]); u = [b[k] - a[k] for k in range(3)]; v = [c[k] - a[k] for k in range(3)]
            f = (u[1] * v[2] - u[2] * v[1], u[2] * v[0] - u[0] * v[2], u[0] * v[1] - u[1] * v[0])
            for q in self.i[t:t + 3]:
                for k in range(3): self.n[q][k] += f[k]
        self.n = [tuple(x / (math.sqrt(sum(q * q for q in n)) or 1) for x in n) for n in self.n]


def finger(name, at, lengths, r, thumb=False):
    pieces, here = [], at
    for j, ln in enumerate(lengths):
        p = Piece(f"{name}{j}", here); r0, r1 = r * (1.04 - 0.06 * j), r * (1.04 - 0.06 * (j + 1)); rings = []
        for q in range(9):
            t = q / 8; z = 0.45 * r0 - t * (ln + (0.25 * r1 if j < 2 else 0) + 0.45 * r0)
            w = r0 + (r1 - r0) * t; w *= 1 + 0.035 * math.cos(2 * math.pi * t)       # thicker at the knuckles
            if j == 2: w *= math.sqrt(max(0.02, 1 - max(0, (t - 0.55) / 0.45) ** 2.4))  # the round tip
            if t == 0: w *= 0.75
            rings.append(((0, 0, z), w, w * (0.95 if j < 2 else 0.86)))

        def shade(ca, sa, z, j=j, ln=ln):
            crease = 0.1 * math.exp(-((z + ln) / 0.0035) ** 2) + 0.08 * math.exp(-(z / 0.004) ** 2)
            v = 0.9 + 0.08 * sa - (crease if j < 2 else 0.4 * crease)
            red = 0.05 if j == 2 or sa < -0.3 else 0.02
            return (min(1, v + red * 0.4), v - red, v - red * 1.2, 1)
        p.tube(rings, shade); pieces.append(p)
        if j == 2:
            nail = [((0, w0 + 0.0008, z0), ww, hh) for z0, w0, ww, hh in ((-ln * 0.36, r1 * 0.70, r1 * 0.40, 0.0006), (-ln * 0.45, r1 * 0.76, r1 * 0.62, 0.0014), (-ln * 0.72, r1 * 0.72, r1 * 0.64, 0.0014), (-ln * 0.93, r1 * 0.50, r1 * 0.5, 0.0008))]
            p.tube(nail, lambda ca, sa, z: (1.0, 0.93, 0.9, 1), 12, 70)
        here = (here[0], here[1], here[2] - ln)
    return pieces


def hand(mirror):
    palm = Piece("palm", (0, 0, 0)); rings = []
    for z, x, y, w, h in ((0.012, 0, 0, 0.0245, 0.019), (-0.004, 0, 0, 0.0255, 0.0195), (-0.02, -0.001, 0, 0.0315, 0.0185), (-0.04, -0.001, 0, 0.0385, 0.0175), (-0.06, 0, 0, 0.0418, 0.016), (-0.078, 0.0005, 0, 0.0425, 0.0145), (-0.09, 0.001, -0.001, 0.0412, 0.0125), (-0.098, 0.001, -0.002, 0.038, 0.009)):
        rings.append(((x, y, z), w, h))

    def shade(ca, sa, z):
        v = 0.92 + 0.06 * sa; tendon = 0
        if sa > 0.2: tendon = 0.03 * math.cos(ca * 13) * min(1, max(0, (-z - 0.03) / 0.04))
        v += tendon; return (min(1, v + 0.01), v - 0.025, v - 0.03, 1)
    palm.tube(rings, shade, 36)
    # The ball of the thumb.
    palm.tube([((-0.026, -0.006, 0.0), 0.004, 0.004), ((-0.027, -0.007, -0.01), 0.014, 0.0125), ((-0.031, -0.008, -0.026), 0.0165, 0.0145), ((-0.034, -0.007, -0.042), 0.013, 0.0125), ((-0.035, -0.006, -0.052), 0.004, 0.004)], shade, 20)
    pieces = [palm]
    for name, x, y, z, ln, r in (("index", -0.0305, 0.001, -0.092, (0.044, 0.026, 0.0215), 0.0094), ("middle", -0.0095, 0.002, -0.0965, (0.049, 0.030, 0.0225), 0.0097), ("ring", 0.0115, 0.001, -0.0935, (0.045, 0.028, 0.0220), 0.0091), ("little", 0.0305, -0.001, -0.086, (0.035, 0.021, 0.0195), 0.0080)):
        pieces += finger(name, (x, y, z), ln, r)
    pieces += finger("thumb", (-0.034, -0.006, -0.036), (0.038, 0.032, 0.026), 0.0112)
    arm = Piece("arm", (0, 0, 0)); arm.tube([((0, 0, z), w, h) for z, w, h in ((-0.006, 0.0245, 0.019), (0.02, 0.0255, 0.0205), (0.06, 0.030, 0.026), (0.12, 0.036, 0.033))], lambda ca, sa, z: (0.95, 0.915, 0.905, 1), 28)
    sleeve = Piece("sleeve", (0, 0, 0)); fold = lambda z: 1 + 0.035 * math.sin(z * 95) + 0.02 * math.sin(z * 41 + 1)
    sleeve.tube([((0, 0, 0.066), 0.036, 0.032), ((0, 0, 0.062), 0.0405, 0.0365), ((0, 0, 0.074), 0.0425, 0.0385), ((0, 0, 0.082), 0.040, 0.036)] + [((0, 0, 0.082 + 0.0135 * q), (0.041 + 0.0014 * q) * fold(0.082 + 0.0135 * q), (0.0375 + 0.0014 * q) * fold(0.082 + 0.0135 * q)) for q in range(1, 30)], lambda ca, sa, z: ((lambda v: (v, v, v, 1))(0.86 + 0.09 * sa + 0.06 * math.sin(z * 95) - (0.22 if z < 0.0665 else 0))), 32, 235)
    pieces += [arm, sleeve]
    for p in pieces: p.finish(mirror)
    return pieces


def write(path, pieces):
    blob, views, acc, meshes, nodes = bytearray(), [], [], [], []

    def add(data, n, kind, comp, **more):
        while len(blob) % 4: blob.append(0)
        views.append({"buffer": 0, "byteOffset": len(blob), "byteLength": len(data)}); blob.extend(data)
        acc.append({"bufferView": len(views) - 1, "componentType": comp, "count": n, "type": kind, **more}); return len(acc) - 1
    by = lambda v: max(0, min(255, round(v * 255)))
    for p in pieces:
        lo, hi = [min(v[k] for v in p.p) for k in range(3)], [max(v[k] for v in p.p) for k in range(3)]
        meshes.append({"primitives": [{"attributes": {
            "POSITION": add(b"".join(struct.pack("<3f", *v) for v in p.p), len(p.p), "VEC3", 5126, min=lo, max=hi),
            "NORMAL": add(b"".join(struct.pack("<4b", *(round(x * 127) for x in v), 0) for v in p.n), len(p.n), "VEC3", 5120, normalized=True),
            "COLOR_0": add(b"".join(bytes(by(x) for x in v) for v in p.c), len(p.c), "VEC4", 5121, normalized=True),
            "_MATERIAL": add(b"".join(bytes(v) for v in p.m), len(p.m), "VEC4", 5121, normalized=True)},
            "indices": add(struct.pack(f"<{len(p.i)}H", *p.i), len(p.i), "SCALAR", 5123)}]})
        nodes.append({"mesh": len(meshes) - 1, "name": p.name, "translation": list(p.at)})
    while len(blob) % 4: blob.append(0)
    doc = json.dumps({"asset": {"version": "2.0", "generator": "PHYCE tools/hands.py"}, "scene": 0, "scenes": [{"nodes": list(range(len(nodes)))}], "nodes": nodes, "meshes": meshes, "accessors": acc, "bufferViews": views, "buffers": [{"byteLength": len(blob)}]}).encode()
    doc += b" " * (-len(doc) % 4)
    path.parent.mkdir(parents=True, exist_ok=True)
    path.write_bytes(struct.pack("<4sII", b"glTF", 2, 28 + len(doc) + len(blob)) + struct.pack("<I4s", len(doc), b"JSON") + doc + struct.pack("<I4s", len(blob), b"BIN\0") + blob)


if __name__ == "__main__":
  for side in ("right", "left"):
    ps = hand(side == "left"); write(OUT / f"{side}.glb", ps); print(side, sum(len(p.i) for p in ps) // 3, "triangles")
