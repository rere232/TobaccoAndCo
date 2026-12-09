"""Tiny pixel-art toolkit used by gen_textures.py (16x16, vanilla-like shading)."""
import math
import random

from PIL import Image

T = (0, 0, 0, 0)


def rgb(c, a=255):
    if isinstance(c, tuple):
        return c if len(c) == 4 else c + (a,)
    return ((c >> 16) & 255, (c >> 8) & 255, c & 255, a)


def shade(c, f):
    c = rgb(c)
    return (max(0, min(255, int(c[0] * f))), max(0, min(255, int(c[1] * f))), max(0, min(255, int(c[2] * f))), c[3])


def mix(a, b, t):
    a, b = rgb(a), rgb(b)
    return tuple(int(a[i] * (1 - t) + b[i] * t) for i in range(4))


def gray(c):
    c = rgb(c)
    v = int(0.3 * c[0] + 0.59 * c[1] + 0.11 * c[2])
    return (v, v, v, c[3])


class Sprite:
    def __init__(self, w=16, h=16):
        self.img = Image.new("RGBA", (w, h), T)
        self.w, self.h = w, h

    def put(self, x, y, c):
        if 0 <= x < self.w and 0 <= y < self.h:
            self.img.putpixel((int(x), int(y)), rgb(c))

    def get(self, x, y):
        return self.img.getpixel((x, y))

    def rect(self, x0, y0, x1, y1, c, shade_edges=False):
        for y in range(y0, y1 + 1):
            for x in range(x0, x1 + 1):
                col = rgb(c)
                if shade_edges:
                    if x == x0 or y == y0:
                        col = shade(c, 1.2)
                    if x == x1 or y == y1:
                        col = shade(c, 0.75)
                self.put(x, y, col)

    def ellipse(self, cx, cy, rx, ry, c, shading=True):
        for y in range(self.h):
            for x in range(self.w):
                dx, dy = (x + 0.5 - cx) / rx, (y + 0.5 - cy) / ry
                d = dx * dx + dy * dy
                if d <= 1:
                    col = rgb(c)
                    if shading:
                        col = shade(c, 1.15 - 0.35 * max(0, dx * 0.5 + dy * 0.7 + 0.3))
                    self.put(x, y, col)

    def line(self, x0, y0, x1, y1, c, width=1):
        n = int(max(abs(x1 - x0), abs(y1 - y0))) + 1
        for i in range(n):
            t = i / max(1, n - 1)
            x, y = x0 + (x1 - x0) * t, y0 + (y1 - y0) * t
            for w in range(width):
                self.put(round(x) + w, round(y), c)

    def stick(self, x0, y0, x1, y1, colors):
        """Diagonal 2px-wide cylinder; colors is a list sampled along the length: (light, dark) pairs."""
        n = int(max(abs(x1 - x0), abs(y1 - y0))) + 1
        for i in range(n):
            t = i / max(1, n - 1)
            x, y = round(x0 + (x1 - x0) * t), round(y0 + (y1 - y0) * t)
            light, dark = colors[min(len(colors) - 1, int(t * len(colors)))]
            self.put(x, y, light)
            self.put(x + 1, y, dark)

    def outline(self, color=0x2A2420):
        src = self.img.copy()
        for y in range(self.h):
            for x in range(self.w):
                if src.getpixel((x, y))[3] == 0:
                    for dx, dy in ((1, 0), (-1, 0), (0, 1), (0, -1)):
                        nx, ny = x + dx, y + dy
                        if 0 <= nx < self.w and 0 <= ny < self.h and src.getpixel((nx, ny))[3] > 0:
                            self.img.putpixel((x, y), rgb(color))
                            break
        return self

    def noise(self, amount=0.12, seed=1):
        r = random.Random(seed)
        for y in range(self.h):
            for x in range(self.w):
                c = self.get(x, y)
                if c[3]:
                    self.img.putpixel((x, y), shade(c, 1 - amount / 2 + amount * r.random()))
        return self

    def to_gray(self):
        for y in range(self.h):
            for x in range(self.w):
                c = self.get(x, y)
                if c[3]:
                    self.img.putpixel((x, y), gray(c))
        return self

    def save(self, path):
        path.parent.mkdir(parents=True, exist_ok=True)
        self.img.save(path)


def leaf(base=0xC8C8C8, vein=0xF0F0F0, edge=0x8C8C8C, spots=None, seed=1):
    rnd = random.Random(seed)
    s = Sprite()
    ax, ay, bx, by = 2.0, 13.5, 13.5, 2.0
    length = math.hypot(bx - ax, by - ay)
    ux, uy = (bx - ax) / length, (by - ay) / length
    for y in range(16):
        for x in range(16):
            px, py = x + 0.5 - ax, y + 0.5 - ay
            t = (px * ux + py * uy) / length
            d = px * -uy + py * ux
            if 0.0 <= t <= 1.0:
                w = math.sin(math.pi * t ** 0.8) * 3.6
                if abs(d) <= w:
                    c = rgb(base)
                    if abs(d) > w - 1.0:
                        c = rgb(edge)
                    elif abs(d) < 0.55:
                        c = rgb(vein)
                    else:
                        c = shade(base, 0.92 + 0.16 * rnd.random())
                        if d > 0:
                            c = shade(c, 0.88)
                    s.put(x, y, c)
    s.put(1, 14, shade(vein, 0.8))
    s.put(2, 13, vein)
    if spots:
        for _ in range(7):
            x, y = rnd.randint(4, 11), rnd.randint(4, 11)
            if s.get(x, y)[3]:
                s.put(x, y, spots)
    return s


def grains(color, positions, seed=1):
    s = Sprite()
    for (x, y) in positions:
        s.put(x, y, color)
        s.put(x + 1, y, shade(color, 1.25))
        s.put(x, y + 1, shade(color, 0.75))
        s.put(x + 1, y + 1, shade(color, 0.95))
    return s


SEED_POS = [(5, 6), (9, 5), (7, 9), (11, 9), (4, 11), (8, 12), (10, 7)]


def pile(color, seed=3, height=6):
    """Small heap (powder, salt, ash, chopped tobacco)."""
    rnd = random.Random(seed)
    s = Sprite()
    for y in range(16 - height - 2, 15):
        half = int((y - (16 - height - 2)) * 1.1) + 1
        for x in range(8 - half, 8 + half):
            if 1 <= x <= 14:
                s.put(x, y, shade(color, 0.85 + 0.3 * rnd.random() - (0.15 if x > 8 else 0)))
    return s.outline(shade(color, 0.45))


def bottle(glass=0xA8D8E8, cork=0xB8865A, liquid=None, shape="bottle"):
    """Glass vessel. If liquid is None, draws the empty vessel; else only the liquid mask (for tint layers)."""
    s = Sprite()
    if shape == "bottle":
        body = [(x, y) for y in range(6, 15) for x in range(5, 11)]
        neck = [(x, y) for y in range(2, 6) for x in range(7, 9)]
        liq = [(x, y) for y in range(8, 14) for x in range(6, 10)]
        if liquid is None:
            for (x, y) in body + neck:
                s.put(x, y, shade(glass, 1.15 if x < 7 else 0.85) if x in (5, 10) or y in (6, 14) else rgb(glass, 150))
            s.rect(7, 1, 8, 2, cork)
        else:
            for (x, y) in liq:
                s.put(x, y, shade(0xFFFFFF, 1.1 if x == 6 else 0.9 if x == 9 else 1.0))
    elif shape == "mug":
        if liquid is None:
            s.rect(3, 4, 11, 14, 0x9C6B3C, True)
            for y in range(4, 15, 3):
                for x in range(3, 12):
                    s.put(x, y, shade(0x9C6B3C, 0.75))
            s.rect(12, 6, 13, 11, 0x7A522C)
            s.rect(12, 7, 12, 10, T)
            s.rect(4, 3, 10, 3, 0xEEEEEE)
        else:
            s.rect(4, 2, 10, 4, 0xFFFFFF)
            s.rect(4, 2, 10, 2, 0xF0F0F0)
    elif shape == "wine_glass":
        if liquid is None:
            for y in range(2, 9):
                w = 3 if y < 7 else 2 if y == 7 else 1
                s.put(8 - w, y, rgb(glass, 200))
                s.put(7 + w, y, rgb(glass, 200))
            s.rect(7, 9, 8, 12, rgb(glass, 220))
            s.rect(5, 13, 10, 13, rgb(glass, 220))
        else:
            for y in range(4, 8):
                w = 2 if y < 7 else 1
                s.rect(8 - w, y, 7 + w, y, 0xFFFFFF)
    elif shape == "shot_glass":
        if liquid is None:
            for y in range(6, 14):
                s.put(5, y, rgb(glass, 200))
                s.put(10, y, rgb(glass, 200))
            s.rect(5, 14, 10, 14, rgb(glass, 230))
        else:
            s.rect(6, 9, 9, 13, 0xFFFFFF)
    elif shape == "flask":  # wort / mash / wash
        if liquid is None:
            for y in range(7, 15):
                half = 4 if y > 8 else 3
                s.put(8 - half, y, rgb(glass, 220))
                s.put(7 + half, y, rgb(glass, 220))
            s.rect(4, 14, 11, 14, rgb(glass, 220))
            s.rect(6, 3, 9, 6, rgb(glass, 200))
            s.rect(6, 2, 9, 2, 0x8A6A44)
        else:
            for y in range(9, 14):
                half = 3
                s.rect(8 - half, y, 7 + half, y, 0xFFFFFF)
    return s


def cigarette(paper=0xFBF8F0, tip=0xE0903A, ember=0xFF6A1A, tip_len=3, length=11, thick=3, band=None, speckle=True):
    """Diagonal cigarette, bright paper: highlight row, body row(s), soft shadow row; cork filter with speckles."""
    rnd = random.Random(length * 7 + tip_len)
    s = Sprite()
    for k in range(length):
        x, y = 2 + k, 13 - k
        for w in range(thick):
            light = 1.06 if w == 0 else (0.9 if w == thick - 1 and thick > 2 else 1.0)
            if k < tip_len:
                c = shade(tip, light)
                if speckle and rnd.random() < 0.35:
                    c = shade(tip, 1.22 if rnd.random() < 0.5 else 0.82)
            else:
                c = shade(paper, light)
                if band and k == tip_len:
                    c = shade(band, light)
            s.put(x + w, y, c)
    # glowing end: ember, then a single ash pixel
    ex, ey = 2 + length, 13 - length
    if ember:
        for w in range(thick - 1):
            s.put(ex + w, ey + 1, ember if w == 0 else 0xFFC04A)
        s.put(ex, ey, 0xB8B0A8)
    return s.outline(0x5A4636)


def cigar(body=0x7A4A24, band=0xD4AF37, length=11, end=0x5A3418):
    s = Sprite()
    for k in range(length):
        x, y = 2 + k, 13 - k
        for w in range(3):
            c = shade(body, 1.15 - w * 0.18)
            if band and k == 3:
                c = shade(band, 1.1 - w * 0.15)
            s.put(x + w - 1, y + w - 1 if w else y, c)
    s.put(2 + length, 13 - length, end)
    return s.outline(0x2A1A0E)


def tin(color, lid=None, label=None):
    s = Sprite()
    s.ellipse(8, 9, 6, 4, color)
    s.rect(2, 8, 13, 10, shade(color, 0.8))
    s.ellipse(8, 8, 6, 3.2, lid if lid is not None else shade(color, 1.15))
    if label is not None:
        s.rect(6, 7, 9, 8, label)
    return s.outline(0x22201E)


def box(color, accent, w0=4, h0=3, w1=11, h1=14):
    s = Sprite()
    s.rect(w0, h0, w1, h1, color, True)
    s.rect(w0, h0, w1, h0 + 2, shade(color, 1.25))
    s.rect(w0 + 1, h0 + 5, w1 - 1, h0 + 7, accent)
    return s.outline(0x2A2420)


def jar(color, lid=0xB0B0B0):
    s = Sprite()
    s.rect(4, 5, 11, 14, (200, 220, 230, 160))
    s.rect(5, 7, 10, 13, color)
    s.rect(5, 7, 5, 13, shade(color, 1.2))
    s.rect(4, 3, 11, 4, lid, True)
    return s.outline(0x2A2A2A)


def pouch(color, tie=0x6A4A2A):
    s = Sprite()
    s.ellipse(8, 10, 5.5, 4.5, color)
    s.rect(6, 4, 9, 6, shade(color, 0.9))
    s.rect(5, 6, 10, 6, tie)
    return s.outline(0x2A2018)


def book(color, accent=0xE8E0C8):
    s = Sprite()
    s.rect(3, 2, 12, 14, color, True)
    s.rect(4, 3, 4, 13, shade(color, 0.7))
    s.rect(12, 3, 12, 13, accent)
    s.rect(6, 5, 10, 6, accent)
    return s.outline(0x201A14)


def plant_cross(stage, stages, leaf_c, flower=None, stem=None, height_max=15, topped=False, wide=6, seed=1):
    """Generic cross-model crop sprite for a growth stage."""
    s = Sprite()
    stem = stem or shade(leaf_c, 0.75)
    leaf_l = shade(leaf_c, 1.25)
    leaf_d = shade(leaf_c, 0.8)
    if stage == 0:
        s.put(7, 15, stem)
        s.put(7, 14, stem)
        s.put(6, 13, leaf_c)
        s.put(8, 13, leaf_l)
        return s
    frac = stage / (stages - 1)
    height = max(3, round(height_max * frac))
    top = 16 - height
    for y in range(top, 16):
        s.put(7, y, stem)
        s.put(8, y, shade(stem, 0.85))
    n_pairs = max(1, min(4, (height + 1) // 3))
    for i in range(n_pairs):
        y0 = 15 - i * 3 - 1
        size = max(2, min(wide, 2 + round((stages - 1) * frac) - i))
        for side in (-1, 1):
            for k in range(size):
                x = 7 + (side * (k + 1)) + (1 if side > 0 else 0)
                droop = (k * k) // 6
                for t in range(2 if k < size - 1 else 1):
                    yy = y0 - 1 + droop + t
                    c = leaf_c if t == 0 else leaf_d
                    if k == 0:
                        c = leaf_l
                    s.put(x, yy, c)
                    if k < size - 2:
                        s.put(x, yy - 1, leaf_l if (k + i) % 2 else leaf_c)
    if flower is not None and stage >= stages - 2 and not topped:
        for (x, y) in [(6, top), (9, top), (7, top - 1), (8, top + 1), (5, top + 1), (10, top + 1)]:
            s.put(x, y, flower if (x + y) % 2 else shade(flower, 0.8))
    elif topped:
        s.put(7, top, shade(leaf_c, 1.4))
        s.put(8, top, shade(leaf_c, 1.4))
    return s


def grain_crop(stage, stages, color, head):
    """Barley / rice: tufts of thin stems with ears at the top."""
    s = Sprite()
    frac = stage / (stages - 1)
    h = max(2, round(14 * frac))
    for i, x in enumerate((3, 5, 7, 8, 10, 12)):
        hh = h - (i % 3)
        for y in range(16 - hh, 16):
            s.put(x, y, color if y % 2 else shade(color, 0.85))
        if stage >= stages - 3 and hh > 4:
            for y in range(16 - hh, 16 - hh + 3):
                s.put(x, y, head)
                s.put(x + (1 if i % 2 else -1), y + 1, shade(head, 0.85))
    return s


def bush(stage, leaf_c, berry=None):
    s = Sprite()
    r = 3 + stage * 1.2
    s.ellipse(8, 16 - r, r + 1, r, leaf_c)
    s.noise(0.25, seed=stage + 3)
    if berry is not None and stage >= 2:
        rnd = random.Random(stage)
        for _ in range(4 + stage * 2):
            x, y = rnd.randint(3, 12), rnd.randint(int(16 - 2 * r), 14)
            if s.get(x, y)[3]:
                s.put(x, y, berry)
    return s


def planks(base, seed=1):
    rnd = random.Random(seed)
    s = Sprite()
    for y in range(16):
        for x in range(16):
            c = shade(base, 0.9 + 0.15 * rnd.random())
            if y % 4 == 3:
                c = shade(base, 0.65)
            s.put(x, y, c)
    for row in range(4):
        x = (row * 7 + 3) % 16
        for y in range(row * 4, row * 4 + 3):
            s.put(x, y, shade(base, 0.7))
    return s


def metal_panel(base, seed=1, rivets=True):
    rnd = random.Random(seed)
    s = Sprite()
    for y in range(16):
        for x in range(16):
            c = shade(base, 0.95 + 0.08 * rnd.random())
            if x in (0, 15) or y in (0, 15):
                c = shade(base, 0.7)
            if x in (1,) or y in (1,):
                c = shade(base, 1.15)
            s.put(x, y, c)
    if rivets:
        for (x, y) in ((2, 2), (13, 2), (2, 13), (13, 13)):
            s.put(x, y, shade(base, 1.35))
            s.put(x + 1, y + 1, shade(base, 0.6))
    return s


def stone_tex(base, seed=1):
    rnd = random.Random(seed)
    s = Sprite()
    for y in range(16):
        for x in range(16):
            s.put(x, y, shade(base, 0.85 + 0.25 * rnd.random()))
    return s


def barrel_side(wood, hoop=0x5A5A5A):
    s = planks(wood, seed=7)
    for x in range(16):
        for y in (3, 12):
            s.put(x, y, hoop)
            s.put(x, y + 1, shade(hoop, 0.7))
    for x in (0, 15):
        for y in range(16):
            s.put(x, y, shade(wood, 0.6))
    return s


def barrel_top(wood):
    s = Sprite()
    s.rect(0, 0, 15, 15, shade(wood, 0.55))
    s.ellipse(8, 8, 7.5, 7.5, wood, shading=False)
    for y in range(16):
        for x in range(16):
            if s.get(x, y)[3] and (x % 4 == 0):
                s.put(x, y, shade(wood, 0.8))
    s.ellipse(8, 8, 1.5, 1.5, shade(wood, 0.5), shading=False)
    return s


def icon_overlay(s, icon, color):
    """Pictograms for machine fronts (drawn in the central 8x8)."""
    c = rgb(color)
    d = shade(color, 0.6)
    ox, oy = 4, 4
    pts = ICONS.get(icon, ICONS["gear"])
    for y, row in enumerate(pts):
        for x, ch in enumerate(row):
            if ch == "#":
                s.put(ox + x, oy + y, c)
            elif ch == "+":
                s.put(ox + x, oy + y, d)
    return s


ICONS = {
    "gear": ["..#..#..", ".######.", "##+..+##", ".#.##.#.", ".#.##.#.", "##+..+##", ".######.", "..#..#.."],
    "leaf": ["......##", "....####", "..###+#.", ".##+##..", ".#+##...", "##.#....", "#.......", "........"],
    "flame": ["...#....", "...##...", "..###...", "..####..", ".##+##..", ".#+++#..", ".##+##..", "..###..."],
    "drop": ["...#....", "...#....", "..###...", "..###...", ".#####..", ".##+##..", ".#####..", "..###..."],
    "bolt": ["....##..", "...##...", "..##....", ".######.", "....##..", "...##...", "..##....", ".##....."],
    "bottle": ["...##...", "...##...", "..####..", ".######.", ".#++++#.", ".#++++#.", ".######.", "........"],
    "cigarette": ["........", "........", "......#.", "#######+", "+++++++#", "........", "........", "........"],
    "box": ["........", ".######.", ".#++++#.", ".######.", ".#....#.", ".#....#.", ".######.", "........"],
    "press": ["########", "...##...", "...##...", "..####..", ".#....#.", ".######.", ".######.", "........"],
    "sun": ["#..#..#.", ".#.#.#..", "..###...", "#######.", "..###...", ".#.#.#..", "#..#..#.", "........"],
    "battery": ["..##....", ".####...", ".#++#...", ".####...", ".#++#...", ".####...", ".#++#...", ".####..."],
    "grain": ["...#....", "..#+#...", "...#....", "..#+#...", "...#....", "..#+#...", "...#....", "...#...."],
    "coin": ["..###...", ".#+++#..", "#+###+#.", "#+#.#+#.", "#+###+#.", ".#+++#..", "..###...", "........"],
    "column": ["..##....", ".####...", "..##....", ".####...", "..##....", ".####...", ".####...", "######.."],
    "snow": ["...#....", ".#.#.#..", "..###...", "#######.", "..###...", ".#.#.#..", "...#....", "........"],
    "x": ["#......#", ".#....#.", "..#..#..", "...##...", "...##...", "..#..#..", ".#....#.", "#......#"],
}
