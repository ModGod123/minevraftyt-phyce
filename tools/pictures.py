"""Paints the title page's pictures from the mod's own screenshots.
First run the game test "title", then: python3 tools/pictures.py build/run/clientGameTest/screenshots (needs numpy and Pillow)"""
import sys
from pathlib import Path
import numpy as np
from PIL import Image

OUT = Path(__file__).parent.parent / "src/main/resources/assets/phyce/textures/gui/title"


def box(a, r):
    """The mean of every (r+1) by (r+1) square, by its lower right corner."""
    s = np.pad(a, ((1, 0), (1, 0)) + ((0, 0),) * (a.ndim - 2)).cumsum(0).cumsum(1); n = r + 1
    return (s[n:, n:] - s[:-n, n:] - s[n:, :-n] + s[:-n, :-n]) / n ** 2


def paint(a, r=4):
    """Kuwahara's filter: each point takes the color of the calmest of the four squares it is a corner of, which leaves flat strokes and sharp edges."""
    h, w, _ = a.shape; p = np.pad(a, ((r, r), (r, r), (0, 0)), "edge"); grey = p.mean(2); m = box(p, r); v = box(grey ** 2, r) - box(grey, r) ** 2
    sides = [(0, 0), (0, r), (r, 0), (r, r)]; V = np.stack([v[y:y + h, x:x + w] for y, x in sides]); M = np.stack([m[y:y + h, x:x + w] for y, x in sides]); best = V.argmin(0)
    return np.take_along_axis(M, best[None, ..., None], 0)[0]


if __name__ == "__main__":
    OUT.mkdir(parents=True, exist_ok=True)
    for name in ("story", "dealer", "sandbox", "walk"):
        im = Image.open(next(Path(sys.argv[1]).glob(f"*bare-{name}.png"))).convert("RGB").resize((1280, 720), Image.LANCZOS); a = np.asarray(im, float)
        # As bright as the others, however dark the hour.
        top = np.percentile(a.max(2), 99); a = 255 * np.clip(a / top, 0, 1) ** min(1, np.log(0.36) / np.log(a.mean() / top)); grey = a.mean(2, keepdims=True); a = paint(np.clip(grey + (a - grey) * 1.15, 0, 255), 3)
        # A second, larger brush in the corners, away from what the picture is about.
        b = paint(a, 7); y, x = np.mgrid[-1:1:720j, -1:1:1280j]; k = np.clip((np.hypot(x * 0.9, y) - 0.45) / 0.6, 0, 1)[..., None]; a = a * (1 - k) + b * k
        Image.fromarray(np.clip(a, 0, 255).astype(np.uint8)).save(OUT / f"{name}.png", optimize=True)
