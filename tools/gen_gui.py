"""GUI sprites for the machine, workstation and case screens.

Three themes, picked per block in client/GuiTheme.java:
  wood        artisan blocks: racks, barrels, presses, workstations, cases
  industrial  FE machines: brushed steel, rivets
  copper      brewing and distilling: hammered copper, brass

Sprites go to assets/tobacco/textures/gui/sprites/<theme>/ and use the 1.21 GUI sprite atlas: panels, insets,
gauges and buttons are nine-sliced (.mcmeta), fills are tiled, so one small texture covers any size.
Usage: python tools/gen_gui.py src/main/resources
"""
import json
import random
import sys
from pathlib import Path

from PIL import Image

ROOT = Path(sys.argv[1] if len(sys.argv) > 1 else "src/main/resources") / "assets" / "tobacco" / "textures" / "gui" / "sprites"


def rgb(c, a=255):
    return ((c >> 16) & 255, (c >> 8) & 255, c & 255, a)


def shade(c, f):
    r, g, b = (c >> 16) & 255, (c >> 8) & 255, c & 255
    return (min(255, int(r * f)) << 16) | (min(255, int(g * f)) << 8) | min(255, int(b * f))


def mix(a, b, t):
    return sum(int(((a >> s) & 255) * (1 - t) + ((b >> s) & 255) * t) << s for s in (16, 8, 0))


class Img:
    def __init__(self, w, h):
        self.w, self.h = w, h
        self.im = Image.new("RGBA", (w, h), (0, 0, 0, 0))

    def put(self, x, y, c, a=255):
        if 0 <= x < self.w and 0 <= y < self.h:
            self.im.putpixel((x, y), rgb(c, a))

    def rect(self, x0, y0, x1, y1, c, a=255):
        for y in range(y0, y1 + 1):
            for x in range(x0, x1 + 1):
                self.put(x, y, c, a)

    def bevel(self, x0, y0, x1, y1, light, dark, width=1):
        for i in range(width):
            for x in range(x0 + i, x1 - i + 1):
                self.put(x, y0 + i, light)
                self.put(x, y1 - i, dark)
            for y in range(y0 + i, y1 - i + 1):
                self.put(x0 + i, y, light)
                self.put(x1 - i, y, dark)

    def save(self, path, scaling=None):
        path.parent.mkdir(parents=True, exist_ok=True)
        self.im.save(path)
        meta = path.with_suffix(".png.mcmeta")
        if scaling:
            meta.write_text(json.dumps({"gui": {"scaling": scaling}}, indent=2), encoding="utf-8")
        elif meta.exists():
            meta.unlink()


def nine(w, h, border):
    return {"type": "nine_slice", "width": w, "height": h, "border": border}


def tile(w, h):
    return {"type": "tile", "width": w, "height": h}


# ------------------------------------------------------------------ surface textures

def planks(img, x0, y0, w, h, base, seed, board=8, stagger=True):
    """Horizontal boards with grain, seams every `board` px and staggered end joints."""
    rnd = random.Random(seed)
    for by in range(0, h, board):
        joint = rnd.randrange(8, max(9, w - 8)) if stagger else -1
        tone = rnd.uniform(0.93, 1.05)
        for y in range(by, min(h, by + board)):
            line = rnd.uniform(0.96, 1.04)
            for x in range(w):
                f = tone * line * rnd.uniform(0.97, 1.03)
                if y == by + board - 1:
                    f *= 0.72  # seam
                elif y == by:
                    f *= 1.08
                if x == joint and y != by + board - 1:
                    f *= 0.75
                if rnd.random() < 0.015:
                    f *= 0.85  # knot specks
                img.put(x0 + x, y0 + y, shade(base, f))


def brushed(img, x0, y0, w, h, base, seed, dots=False):
    """Brushed metal: horizontal streaks, constant per row so it tiles cleanly."""
    rnd = random.Random(seed)
    for y in range(h):
        row = rnd.uniform(0.95, 1.05)
        for x in range(w):
            img.put(x0 + x, y0 + y, shade(base, row * rnd.uniform(0.985, 1.015)))
    if dots:
        for y in range(2, h, 6):
            for x in range(2 + (y // 6 % 2) * 3, w, 6):
                img.put(x0 + x, y0 + y, shade(base, 0.8))
                img.put(x0 + x + 1, y0 + y + 1, shade(base, 1.12))


def hammered(img, x0, y0, w, h, base, seed):
    """Hammered copper: soft dents and a few patina specks."""
    rnd = random.Random(seed)
    for y in range(h):
        for x in range(w):
            img.put(x0 + x, y0 + y, shade(base, rnd.uniform(0.96, 1.04)))
    for _ in range(w * h // 40):
        cx, cy = rnd.randrange(w), rnd.randrange(h)
        for dy in (-1, 0, 1):
            for dx in (-1, 0, 1):
                if abs(dx) + abs(dy) < 2:
                    xx, yy = (cx + dx) % w, (cy + dy) % h
                    img.put(x0 + xx, y0 + yy, shade(base, 0.9 if dy > 0 or dx > 0 else 1.1))
    for _ in range(w * h // 160):
        img.put(x0 + rnd.randrange(w), y0 + rnd.randrange(h), mix(base, 0x5FA88A, 0.55))


THEMES = {
    "wood": dict(frame=0x6B4526, edge=0x2E1C0D, center=0xC49A66, inset=0x8C6238, slot=0x5A3C22, accent=0xD9B24A,
                 arrow_full=0xF4E6C0, glow=0xF7D78A, surface="planks"),
    "industrial": dict(frame=0x4A5157, edge=0x1C2024, center=0xA3AAB1, inset=0x6C747B, slot=0x2F353A, accent=0xE2B42B,
                       arrow_full=0x7FDBFF, glow=0x9FE6FF, surface="brushed"),
    "copper": dict(frame=0x8A4724, edge=0x341508, center=0xCB8F62, inset=0x9C5732, slot=0x4C2412, accent=0xF0CC6A,
                   arrow_full=0xFFC870, glow=0xFFD890, surface="hammered"),
}


def surface(theme, img, x0, y0, w, h, base, seed):
    kind = THEMES[theme]["surface"]
    if kind == "planks":
        planks(img, x0, y0, w, h, base, seed)
    elif kind == "brushed":
        brushed(img, x0, y0, w, h, base, seed)
    else:
        hammered(img, x0, y0, w, h, base, seed)


def rivet(img, x, y, metal):
    img.put(x, y, shade(metal, 1.35))
    img.put(x + 1, y, shade(metal, 1.1))
    img.put(x, y + 1, shade(metal, 1.1))
    img.put(x + 1, y + 1, shade(metal, 0.6))


def gen_theme(name):
    t = THEMES[name]
    out = ROOT / name

    # ---- panel: 62x62, border 4 (outline, bevel, frame, lip) like vanilla, so text and slots get a margin
    S, B = 62, 4
    p = Img(S, S)
    if name == "wood":
        # frame boards running along each side
        planks(p, 0, 0, S, B, t["frame"], 11, board=B, stagger=False)
        planks(p, 0, S - B, S, B, t["frame"], 12, board=B, stagger=False)
        side = Img(S, B)
        planks(side, 0, 0, S, B, t["frame"], 13, board=B, stagger=False)
        rot = side.im.rotate(90, expand=True)
        p.im.paste(rot.crop((0, 0, B, S)), (0, 0), rot.crop((0, 0, B, S)))
        p.im.paste(rot.crop((0, 0, B, S)), (S - B, 0), rot.crop((0, 0, B, S)))
    elif name == "industrial":
        brushed(p, 0, 0, S, S, t["frame"], 14)
    else:
        hammered(p, 0, 0, S, S, t["frame"], 15)
    p.rect(0, 0, S - 1, 0, t["edge"]); p.rect(0, S - 1, S - 1, S - 1, t["edge"])
    p.rect(0, 0, 0, S - 1, t["edge"]); p.rect(S - 1, 0, S - 1, S - 1, t["edge"])
    p.bevel(1, 1, S - 2, S - 2, shade(t["frame"], 1.35), shade(t["frame"], 0.65))
    # lip around the center
    p.bevel(B - 1, B - 1, S - B, S - B, shade(t["frame"], 0.55), shade(t["frame"], 1.3))
    surface(name, p, B, B, S - 2 * B, S - 2 * B, t["center"], 21)
    # corner details (corners are never stretched)
    for cx, cy in ((1, 1), (S - 3, 1), (1, S - 3), (S - 3, S - 3)):
        if name == "wood":
            p.put(cx, cy, 0x2A2A2A); p.put(cx + 1, cy, 0x8A8A8A)
        else:
            rivet(p, cx, cy, 0xB8BEC4 if name == "industrial" else t["accent"])
    p.save(out / "panel.png", nine(S, S, B))

    # ---- inset: sunken work area, 24x24 border 3
    S = 24
    i = Img(S, S)
    surface(name, i, 0, 0, S, S, t["inset"], 31)
    i.bevel(0, 0, S - 1, S - 1, shade(t["inset"], 0.5), shade(t["center"], 1.15))
    i.bevel(1, 1, S - 2, S - 2, shade(t["inset"], 0.75), shade(t["inset"], 1.08))
    i.save(out / "inset.png", nine(S, S, 3))

    # ---- slots
    def slot(size, accent=None):
        s = Img(size, size)
        s.rect(0, 0, size - 1, size - 1, t["slot"])
        s.bevel(0, 0, size - 1, size - 1, shade(t["slot"], 0.55), shade(t["center"], 1.2))
        if accent is not None:
            s.bevel(1, 1, size - 2, size - 2, shade(accent, 0.75), accent)
            s.bevel(2, 2, size - 3, size - 3, shade(t["slot"], 0.6), shade(t["slot"], 1.25))
        else:
            s.bevel(1, 1, size - 2, size - 2, shade(t["slot"], 0.8), shade(t["slot"], 1.2))
        return s
    slot(18).save(out / "slot.png")
    slot(26, t["accent"]).save(out / "slot_large.png")

    # ---- progress arrow 24x17 (empty / full)
    def arrow(fill, outline):
        a = Img(24, 17)
        mask = [[False] * 24 for _ in range(17)]
        for x in range(16):
            for y in range(5, 12):
                mask[y][x] = True
        for k in range(9):
            for y in range(k, 17 - k):
                mask[y][15 + k] = True
        for y in range(17):
            for x in range(24):
                if not mask[y][x]:
                    continue
                border = any(not (0 <= y + dy < 17 and 0 <= x + dx < 24 and mask[y + dy][x + dx])
                             for dx, dy in ((1, 0), (-1, 0), (0, 1), (0, -1)))
                a.put(x, y, outline if border else (shade(fill, 1.12) if y < 8 else fill))
        return a
    arrow(shade(t["inset"], 0.78), shade(t["slot"], 0.7)).save(out / "arrow.png")
    arrow(t["arrow_full"], shade(t["arrow_full"], 0.55)).save(out / "arrow_full.png")

    # ---- buttons 20x20, border 3: normal, hover, disabled
    def button(base, outline):
        b = Img(20, 20)
        surface(name, b, 0, 0, 20, 20, base, 41)
        b.bevel(0, 0, 19, 19, outline, outline)
        b.bevel(1, 1, 18, 18, shade(base, 1.3), shade(base, 0.6))
        return b
    button(mix(t["frame"], t["center"], 0.45), t["edge"]).save(out / "button.png", nine(20, 20, 3))
    button(mix(t["frame"], t["center"], 0.6), t["glow"]).save(out / "button_hover.png", nine(20, 20, 3))
    button(shade(mix(t["frame"], t["center"], 0.3), 0.75), shade(t["edge"], 1.4)).save(out / "button_disabled.png", nine(20, 20, 3))

    # ---- gauge frame 10x10, border 2
    g = Img(10, 10)
    g.rect(0, 0, 9, 9, shade(t["slot"], 0.7))
    g.bevel(0, 0, 9, 9, shade(t["slot"], 0.45), shade(t["center"], 1.2))
    g.save(out / "gauge.png", nine(10, 10, 2))


def gen_common():
    out = ROOT / "common"

    # energy fill: red to amber with notches
    e = Img(8, 8)
    for y in range(8):
        for x in range(8):
            c = mix(0xC8281E, 0xF0A02A, x / 7 * 0.6)
            if y == 0:
                c = shade(c, 0.7)
            e.put(x, y, shade(c, 1.15 if x in (1, 2) else 1.0))
    e.save(out / "energy_fill.png", tile(8, 8))

    w = Img(8, 8)
    rnd = random.Random(5)
    for y in range(8):
        for x in range(8):
            c = mix(0x2A5ED8, 0x4FA0F0, (x in (1, 2)) * 0.6)
            if (x + y * 3) % 8 == 0:
                c = shade(c, 1.15)
            w.put(x, y, shade(c, rnd.uniform(0.97, 1.03)))
    w.save(out / "water_fill.png", tile(8, 8))

    # humidity fill (teal)
    h = Img(8, 8)
    for y in range(8):
        for x in range(8):
            h.put(x, y, mix(0x2E9C8A, 0x7FE0C8, (x in (1, 2)) * 0.6))
    h.save(out / "humidity_fill.png", tile(8, 8))

    # face tiles 16x16: none / input / output / both
    for mode, col in (("none", 0x5A5F63), ("input", 0x3B6FD9), ("output", 0xE0892E), ("both", 0x3BA24A)):
        f = Img(16, 16)
        f.rect(0, 0, 15, 15, col)
        f.bevel(0, 0, 15, 15, 0x1A1A1A, 0x1A1A1A)
        f.bevel(1, 1, 14, 14, shade(col, 1.35), shade(col, 0.65))
        f.save(out / f"face_{mode}.png")
    hl = Img(16, 16)
    hl.bevel(0, 0, 15, 15, 0xFFFFFF, 0xFFFFFF)
    hl.save(out / "face_highlight.png")

    # flame 14x14 (burn time)
    flame = [
        "......##......",
        ".....###......",
        ".....####.....",
        "....#####.....",
        "....######....",
        "...#######.#..",
        "...#########..",
        "..##########..",
        "..###########.",
        ".############.",
        ".############.",
        ".############.",
        "..##########..",
        "...########...",
    ]
    for nm, cols in (("flame", (0x6A6A6A, 0x4A4A4A)), ("flame_full", (0xFFD24A, 0xE8501E))):
        fl = Img(14, 14)
        for y, row in enumerate(flame):
            for x, ch in enumerate(row):
                if ch == "#":
                    fl.put(x, y, mix(cols[0], cols[1], (13 - y) / 13 if nm == "flame_full" else 0.5))
        fl.save(out / f"{nm}.png")

    # 16x16 redstone mode icons
    def torch(lit):
        s = Img(16, 16)
        stick = 0x8A6A3A
        s.rect(7, 6, 8, 14, stick)
        s.rect(7, 6, 7, 14, shade(stick, 1.2))
        head = 0xFF3A1E if lit else 0x5A1E14
        s.rect(6, 3, 9, 6, head)
        s.rect(7, 2, 8, 2, head)
        if lit:
            for (x, y) in ((5, 2), (10, 2), (4, 5), (11, 5), (7, 0), (8, 0)):
                s.put(x, y, 0xFFB08A, 180)
            s.rect(7, 3, 8, 4, 0xFFD0B0)
        return s
    torch(True).save(out / "redstone_high.png")
    torch(False).save(out / "redstone_low.png")
    # "always": a pile of redstone dust with an infinity loop
    d = Img(16, 16)
    rnd = random.Random(3)
    for y in range(16):
        for x in range(16):
            r = ((x - 7.5) / 6.5) ** 2 + ((y - 11) / 3.5) ** 2
            if r <= 1 and rnd.random() < 0.8:
                d.put(x, y, 0xB0221A if rnd.random() < 0.6 else 0x7A120C)
    loop = ["..##....##..", ".#..#..#..#.", "#....##....#", ".#..#..#..#.", "..##....##.."]
    for y, row in enumerate(loop):
        for x, ch in enumerate(row):
            if ch == "#":
                d.put(2 + x, 1 + y, 0xF0F0F0)
    d.save(out / "redstone_always.png")

    # 9x9 status icons
    icons = {
        "status_working": (0x3FBF4A, [".........", "........#", ".......##", "......##.", "#....##..", "##..##...", ".####....", "..##.....", "........."]),
        "status_power": (0xF0C02A, ["....###..", "...###...", "..###....", ".#######.", "....###..", "...###...", "..###....", ".##......", "#........"]),
        "status_sun": (0xF5C542, ["#...#...#", ".#..#..#.", "...###...", "..#####..", "#########", "..#####..", "...###...", ".#..#..#.", "#...#...#"]),
        "status_heat": (0xF0702A, ["....#....", "...##....", "...###...", "..####.#.", "..######.", ".#######.", ".#######.", "..#####..", "...###..."]),
        "status_redstone": (0xE0301E, ["....#....", "...###...", "...###...", "....#....", "....#....", "....#....", "....#....", "....#....", "...###..."]),
        "status_full": (0xE07A2A, ["#########", "#.......#", "#.#####.#", "#.#####.#", "#.#####.#", "#.#####.#", "#.#####.#", "#.......#", "#########"]),
        "status_idle": (0xB0B0B0, ["#########", ".#.....#.", "..#...#..", "...#.#...", "....#....", "...#.#...", "..#...#..", ".#.###.#.", "#########"]),
        "status_hand": (0xE8C08A, ["..#.#....", "..#.#.#..", "#.#.#.#..", "#.#.#.#.#", "#.#####.#", "#.......#", "##......#", ".##....#.", "..#####.."]),
        "status_warning": (0xE0B030, ["....#....", "...###...", "...#.#...", "..##.##..", "..##.##..", ".#######.", ".###.###.", "#########", "........."]),
    }
    for nm, (col, rows) in icons.items():
        s = Img(9, 9)
        for y, row in enumerate(rows):
            for x, ch in enumerate(row):
                if ch == "#":
                    s.put(x, y, shade(col, 1.15 if y < 4 else 0.95))
        s.save(out / f"{nm}.png")


for theme in THEMES:
    gen_theme(theme)
gen_common()
print("gui sprites written to", ROOT)
