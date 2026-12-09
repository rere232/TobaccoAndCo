"""Generate the README illustrations (recipe panels, production chains, item showcases).

Everything is rendered from the mod's real data: recipe JSONs, item/block models and textures
under src/main/resources, plus the vanilla assets read straight from the MDK's
"client-extra-aka-minecraft-resources" jar (run a Gradle build once so it exists).

    python tools/gen_readme_images.py

Output: docs/images/*.png
"""
from __future__ import annotations

import glob
import json
import math
import os
import zipfile
from functools import lru_cache

import numpy as np
from PIL import Image, ImageDraw

ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
RES = os.path.join(ROOT, "src", "main", "resources")
OUT = os.path.join(ROOT, "docs", "images")
S = 3  # GUI scale: 1 GUI pixel = S image pixels

_jars = glob.glob(os.path.join(ROOT, "build", "moddev", "artifacts", "*minecraft-resources*.jar"))
if not _jars:
    raise SystemExit("Vanilla resources jar not found: run './gradlew build' once first.")
JAR = zipfile.ZipFile(_jars[0])

# ------------------------------------------------------------------ asset access


def read(kind: str, ns: str, path: str) -> bytes | None:
    """kind = 'assets' or 'data'."""
    p = os.path.join(RES, kind, ns, *path.split("/"))  # the mod's own files win (also its c: / minecraft: tags)
    if os.path.isfile(p):
        with open(p, "rb") as f:
            return f.read()
    if ns == "tobacco":
        return None
    try:
        return JAR.read(f"{kind}/{ns}/{path}")
    except KeyError:
        return None


def split(ref: str, default_ns: str = "minecraft") -> tuple[str, str]:
    ref = ref.lstrip("#")
    return tuple(ref.split(":", 1)) if ":" in ref else (default_ns, ref)  # type: ignore


def load_json(kind: str, ref: str, folder: str):
    ns, path = split(ref)
    b = read(kind, ns, f"{folder}/{path}.json")
    return json.loads(b) if b else None


@lru_cache(None)
def texture(ref: str) -> Image.Image | None:
    ns, path = split(ref)
    b = read("assets", ns, f"textures/{path}.png")
    if not b:
        return None
    import io

    im = Image.open(io.BytesIO(b)).convert("RGBA")
    if im.height > im.width:  # animated strip: first frame
        im = im.crop((0, 0, im.width, im.width))
    return im


LANG = json.loads(read("assets", "tobacco", "lang/en_us.json"))
LANG.update(json.loads(JAR.read("assets/minecraft/lang/en_us.json")))


def name(item_id: str) -> str:
    ns, p = split(item_id)
    for k in (f"item.{ns}.{p}", f"block.{ns}.{p}"):
        if k in LANG:
            return LANG[k]
    return p.replace("_", " ").title()


# ------------------------------------------------------------------ colours used by the mod's tint handlers

DRINK_COLORS: dict[str, int] = {}


def _drink_colors():
    src = open(os.path.join(ROOT, "src/main/java/ch/rere232/tobacco/registry/ModItems.java"), encoding="utf-8").read()
    import re

    def strings(block):
        return re.findall(r'"([a-z_]+)"', block)

    alc = strings(re.search(r"ALCOHOLIC = List.of\((.*?)\);", src, re.S).group(1))
    soft = strings(re.search(r"SOFT = List.of\((.*?)\);", src, re.S).group(1))
    alc_c = [int(x, 16) for x in re.findall(r"0x([0-9A-Fa-f]{6})", re.search(r"int\[\] alc = \{(.*?)\};", src, re.S).group(1))]
    soft_c = [int(x, 16) for x in re.findall(r"0x([0-9A-Fa-f]{6})", re.search(r"int\[\] soft = \{(.*?)\};", src, re.S).group(1))]
    DRINK_COLORS.update(zip(alc, alc_c))
    DRINK_COLORS.update(zip(soft, soft_c))


_drink_colors()
LEAF_TINT = {"green_tobacco_leaf": 0x5F9E35, "dried_tobacco_leaf": 0xB07A38, "fermented_tobacco_leaf": 0x7A4D24,
             "chopped_tobacco": 0x7A4D24, "tobacco_powder": 0x7A4D24}


def layer_tint(item: str, layer: int, target: str | None) -> int | None:
    ns, p = split(item)
    if ns != "tobacco":
        return None
    if p in LEAF_TINT:
        return LEAF_TINT[p]
    if layer == 1 and p in DRINK_COLORS:
        return DRINK_COLORS[p]
    if layer == 1 and p in ("wort", "mash", "wash"):
        base = DRINK_COLORS.get(split(target)[1], 0xC8A050) if target else 0xC8A050
        r, g, b = (base >> 16 & 255) * 3 // 4, (base >> 8 & 255) * 3 // 4, (base & 255) * 3 // 4
        return r << 16 | g << 8 | b
    return None


def tint(im: Image.Image, color: int) -> Image.Image:
    a = np.asarray(im).astype(np.float32)
    c = np.array([(color >> 16) & 255, (color >> 8) & 255, color & 255], np.float32) / 255
    a[..., :3] *= c
    return Image.fromarray(a.clip(0, 255).astype(np.uint8))


# ------------------------------------------------------------------ models


@lru_cache(None)
def resolve_model(ref: str) -> dict:
    """Merged model: textures, elements, display, generated flag."""
    out = {"textures": {}, "elements": None, "display": {}, "generated": False, "entity": False}
    chain = []
    cur = ref
    while cur:
        if cur in ("builtin/generated", "minecraft:builtin/generated"):
            out["generated"] = True
            break
        if cur in ("builtin/entity", "minecraft:builtin/entity"):
            out["entity"] = True
            break
        m = load_json("assets", cur, "models")
        if m is None:
            break
        if m.get("loader") == "neoforge:separate_transforms":
            m = m.get("perspectives", {}).get("gui") or m["base"]
        chain.append(m)
        if split(cur)[1] == "item/generated":
            out["generated"] = True
        cur = m.get("parent")
    for m in reversed(chain):
        out["textures"].update(m.get("textures", {}))
        if "elements" in m:
            out["elements"] = m["elements"]
        for k, v in m.get("display", {}).items():
            out["display"][k] = v
    return out


def resolve_tex(textures: dict, key: str) -> str | None:
    seen = 0
    while key and key.startswith("#") and seen < 10:
        key = textures.get(key[1:])
        seen += 1
    return key


FACE_CORNERS = {  # TL, TR, BR, BL as seen from outside the face
    "north": lambda a, b: [(b[0], b[1], a[2]), (a[0], b[1], a[2]), (a[0], a[1], a[2]), (b[0], a[1], a[2])],
    "south": lambda a, b: [(a[0], b[1], b[2]), (b[0], b[1], b[2]), (b[0], a[1], b[2]), (a[0], a[1], b[2])],
    "east": lambda a, b: [(b[0], b[1], b[2]), (b[0], b[1], a[2]), (b[0], a[1], a[2]), (b[0], a[1], b[2])],
    "west": lambda a, b: [(a[0], b[1], a[2]), (a[0], b[1], b[2]), (a[0], a[1], b[2]), (a[0], a[1], a[2])],
    "up": lambda a, b: [(a[0], b[1], a[2]), (b[0], b[1], a[2]), (b[0], b[1], b[2]), (a[0], b[1], b[2])],
    "down": lambda a, b: [(a[0], a[1], b[2]), (b[0], a[1], b[2]), (b[0], a[1], a[2]), (a[0], a[1], a[2])],
}
DEFAULT_UV = {
    "north": lambda a, b: [16 - b[0], 16 - b[1], 16 - a[0], 16 - a[1]],
    "south": lambda a, b: [a[0], 16 - b[1], b[0], 16 - a[1]],
    "east": lambda a, b: [16 - b[2], 16 - b[1], 16 - a[2], 16 - a[1]],
    "west": lambda a, b: [a[2], 16 - b[1], b[2], 16 - a[1]],
    "up": lambda a, b: [a[0], a[2], b[0], b[2]],
    "down": lambda a, b: [a[0], 16 - b[2], b[0], 16 - a[2]],
}
SHADE = {"up": 1.0, "down": 0.5, "north": 0.8, "south": 0.8, "east": 0.6, "west": 0.6}


def rot_matrix(axis: str, deg: float) -> np.ndarray:
    r = math.radians(deg)
    c, s = math.cos(r), math.sin(r)
    if axis == "x":
        return np.array([[1, 0, 0], [0, c, -s], [0, s, c]])
    if axis == "y":
        return np.array([[c, 0, s], [0, 1, 0], [-s, 0, c]])
    return np.array([[c, -s, 0], [s, c, 0], [0, 0, 1]])


def render_elements(model: dict, size: int, ss: int = 4) -> Image.Image:
    gui = model["display"].get("gui", {})
    rx, ry, rz = gui.get("rotation", [30, 225, 0])
    sc = gui.get("scale", [0.625] * 3)[0]
    tx, ty, _ = gui.get("translation", [0, 0, 0])
    view = rot_matrix("x", rx) @ rot_matrix("y", ry) @ rot_matrix("z", rz)
    W = size * ss
    px = W / 16.0
    color = np.zeros((W, W, 4), np.float32)
    zbuf = np.full((W, W), -1e9, np.float32)
    yy, xx = np.mgrid[0:W, 0:W].astype(np.float32) + 0.5

    for el in model["elements"]:
        a, b = el["from"], el["to"]
        erot = el.get("rotation")
        for fname, face in el.get("faces", {}).items():
            tref = resolve_tex(model["textures"], face.get("texture", ""))
            tex = texture(tref) if tref else None
            if tex is None:
                continue
            pts = np.array(FACE_CORNERS[fname](a, b), np.float64)
            if erot and erot.get("angle"):
                o = np.array(erot.get("origin", [8, 8, 8]))
                pts = (rot_matrix(erot["axis"], erot["angle"]) @ (pts - o).T).T + o
            v = (view @ (pts - 8).T).T * sc
            sx = (v[:, 0] + tx) * px + W / 2
            sy = -(v[:, 1] + ty) * px + W / 2
            sz = v[:, 2]
            e1 = np.array([sx[1] - sx[0], sy[1] - sy[0]])
            e2 = np.array([sx[3] - sx[0], sy[3] - sy[0]])
            det = e1[0] * e2[1] - e1[1] * e2[0]
            if det <= 1e-6:
                continue  # back face or edge-on
            uv = face.get("uv") or DEFAULT_UV[fname](a, b)
            corners = [(uv[0], uv[1]), (uv[2], uv[1]), (uv[2], uv[3]), (uv[0], uv[3])]
            r = (face.get("rotation", 0) // 90) % 4
            corners = corners[r:] + corners[:r]
            u0 = np.array(corners[0])
            du1 = np.array(corners[1]) - u0
            du2 = np.array(corners[3]) - u0
            x0, x1 = int(max(0, sx.min())), int(min(W, sx.max() + 1))
            y0, y1 = int(max(0, sy.min())), int(min(W, sy.max() + 1))
            if x1 <= x0 or y1 <= y0:
                continue
            X = xx[y0:y1, x0:x1] - sx[0]
            Y = yy[y0:y1, x0:x1] - sy[0]
            s = (X * e2[1] - Y * e2[0]) / det
            t = (Y * e1[0] - X * e1[1]) / det
            inside = (s >= 0) & (s <= 1) & (t >= 0) & (t <= 1)
            depth = sz[0] + s * (sz[1] - sz[0]) + t * (sz[3] - sz[0])
            tw, th = tex.size
            U = np.clip(((u0[0] + s * du1[0] + t * du2[0]) / 16 * tw).astype(int), 0, tw - 1)
            V = np.clip(((u0[1] + s * du1[1] + t * du2[1]) / 16 * th).astype(int), 0, th - 1)
            ta = np.asarray(tex).astype(np.float32)
            samp = ta[V, U]
            m = inside & (samp[..., 3] > 25) & (depth > zbuf[y0:y1, x0:x1])
            shade = SHADE[fname]
            zbuf[y0:y1, x0:x1][m] = depth[m]
            region = color[y0:y1, x0:x1]
            region[m, :3] = samp[m, :3] * shade
            region[m, 3] = 255
    img = Image.fromarray(color.clip(0, 255).astype(np.uint8))
    return img.resize((size, size), Image.BOX)


@lru_cache(None)
def icon(item: str, size: int = 16 * S, target: str | None = None) -> Image.Image:
    ns, p = split(item)
    model = resolve_model(f"{ns}:item/{p}")
    if model["elements"] and not model["generated"]:
        return render_elements(model, size)
    layers = []
    i = 0
    while f"layer{i}" in model["textures"]:
        t = texture(resolve_tex(model["textures"], model["textures"][f"layer{i}"]))
        if t is not None:
            c = layer_tint(item, i, target)
            layers.append(tint(t, c) if c is not None else t)
        i += 1
    if not layers:  # geo / entity-rendered item: fall back to its flat texture
        t = texture(f"{ns}:item/{p}") or texture(f"{ns}:block/{p}")
        layers = [t] if t else [Image.new("RGBA", (16, 16), (255, 0, 255, 255))]
    base = Image.new("RGBA", layers[0].size)
    for l in layers:
        base.alpha_composite(l.resize(base.size, Image.NEAREST))
    return base.resize((size, size), Image.NEAREST)


# ------------------------------------------------------------------ Minecraft font


class Font:
    def __init__(self):
        import io

        self.sheet = Image.open(io.BytesIO(JAR.read("assets/minecraft/textures/font/ascii.png"))).convert("RGBA")
        a = np.asarray(self.sheet)[..., 3]
        self.widths = {}
        for c in range(256):
            gx, gy = (c % 16) * 8, (c // 16) * 8
            cols = np.where(a[gy:gy + 8, gx:gx + 8].max(axis=0) > 0)[0]
            self.widths[c] = (cols.max() + 1 if len(cols) else 3) + 1
        self.widths[32] = 4

    def width(self, text: str) -> int:
        return sum(self.widths.get(ord(ch), 6) for ch in text) - 1

    def draw(self, img: Image.Image, x: int, y: int, text: str, color=(64, 64, 64), shadow=False):
        """x, y in GUI pixels."""
        if shadow:
            self.draw(img, x + 1, y + 1, text, tuple(c // 4 for c in color))
        for ch in text:
            c = ord(ch) if ord(ch) < 256 else ord("?")
            glyph = self.sheet.crop(((c % 16) * 8, (c // 16) * 8, (c % 16) * 8 + 8, (c // 16) * 8 + 8))
            mask = glyph.split()[3]
            solid = Image.new("RGBA", glyph.size, color + (255,))
            g = Image.new("RGBA", glyph.size)
            g.paste(solid, (0, 0), mask)
            g = g.resize((8 * S, 8 * S), Image.NEAREST)
            img.alpha_composite(g, (x * S, y * S))
            x += self.widths.get(c, 6)


FONT = Font()

# ------------------------------------------------------------------ GUI primitives (coordinates in GUI pixels)

BG = (198, 198, 198)
DARK = (55, 55, 55)
SLOT = (139, 139, 139)
WHITE = (255, 255, 255)


def rect(d: ImageDraw.ImageDraw, x, y, w, h, c):
    d.rectangle([x * S, y * S, (x + w) * S - 1, (y + h) * S - 1], fill=c)


def panel(w: int, h: int) -> Image.Image:
    img = Image.new("RGBA", (w * S, h * S), (0, 0, 0, 0))
    d = ImageDraw.Draw(img)
    rect(d, 1, 0, w - 2, h, (0, 0, 0))
    rect(d, 0, 1, w, h - 2, (0, 0, 0))
    rect(d, 1, 1, w - 2, h - 2, WHITE)
    rect(d, 3, 3, w - 4, h - 4, (85, 85, 85))
    rect(d, 3, 3, w - 6, h - 6, BG)
    rect(d, 2, 2, 1, 1, WHITE)
    rect(d, w - 3, h - 3, 1, 1, (85, 85, 85))
    return img


def slot(img: Image.Image, x: int, y: int, item: str | None = None, count: int = 1, big: bool = False,
         target: str | None = None, note: str | None = None):
    n = 26 if big else 18
    d = ImageDraw.Draw(img)
    rect(d, x, y, n, n, DARK)
    rect(d, x + 1, y + 1, n - 1, n - 1, WHITE)
    rect(d, x + 1, y + 1, n - 2, n - 2, SLOT)
    if item:
        off = (n - 16) // 2
        img.alpha_composite(icon(item, 16 * S, target), ((x + off) * S, (y + off) * S))
        if count > 1 or note:
            txt = note or str(count)
            # drawn last (in save) so the next slot does not cover it, like in-game stack counts
            _overlays.setdefault(id(img), []).append((x + off + 17 - FONT.width(txt), y + off + 9, txt))


_overlays: dict[int, list] = {}


def arrow(img: Image.Image, x: int, y: int, color=(139, 139, 139)):
    """22x15 crafting-style arrow."""
    d = ImageDraw.Draw(img)
    rect(d, x, y + 6, 15, 4, color)
    for i in range(8):
        rect(d, x + 14 + i, y + i, 1, 16 - 2 * i, color)


def plus(img: Image.Image, x: int, y: int):
    d = ImageDraw.Draw(img)
    rect(d, x + 2, y, 2, 6, (100, 100, 100))
    rect(d, x, y + 2, 6, 2, (100, 100, 100))


def save(img: Image.Image, fname: str):
    os.makedirs(OUT, exist_ok=True)
    for x, y, txt in _overlays.pop(id(img), []):
        FONT.draw(img, x, y, txt, WHITE, shadow=True)
    img.save(os.path.join(OUT, fname), optimize=True)
    print("wrote", fname)


# ------------------------------------------------------------------ recipes


def ingredient(ing) -> tuple[str | None, int, str | None]:
    """-> (item id, count, target component)."""
    if isinstance(ing, list):
        ing = ing[0]
    count = ing.get("count", 1)
    if "item" in ing:
        return ing["item"], count, None
    if "items" in ing:
        items = ing["items"]
        item = items[0] if isinstance(items, list) else items
        return item, count, (ing.get("components") or {}).get("tobacco:target")
    if "tag" in ing:
        return tag_first(ing["tag"]), count, None
    return None, count, None


PREFERRED = {"minecraft:planks": "minecraft:oak_planks", "minecraft:coals": "minecraft:coal",
             "minecraft:logs": "minecraft:oak_log", "minecraft:wool": "minecraft:white_wool"}


def tag_first(tag: str) -> str:
    if tag in PREFERRED:
        return PREFERRED[tag]
    t = load_json("data", tag, "tags/item")
    v = t["values"][0] if t else "minecraft:barrier"
    v = v["id"] if isinstance(v, dict) else v
    return tag_first(v[1:]) if v.startswith("#") else v


def recipe(path: str) -> dict:
    return json.loads(read("data", "tobacco", f"recipe/{path}.json"))


def fmt_time(ticks: int) -> str:
    if ticks >= 24000:
        d = ticks / 24000
        return f"{d:g} day" + ("s" if d != 1 else "")
    sec = ticks / 20
    return f"{sec:g} s" if sec < 60 else f"{sec / 60:g} min"


def title_bar(img, w, text, sub=None):
    FONT.draw(img, 7, 6, text, (64, 64, 64))
    if sub:
        FONT.draw(img, w - 7 - FONT.width(sub), 6, sub, (110, 110, 110))


def crafting_panel(path: str) -> Image.Image:
    r = recipe(path)
    res = r["result"]
    shapeless = r["type"].endswith("shapeless")
    sub = "Shapeless" if shapeless else "Crafting"
    w, h = max(136, 14 + FONT.width(name(res["id"])) + 10 + FONT.width(sub)), 79
    img = panel(w, h)
    title_bar(img, w, name(res["id"]), sub)
    gx, gy = 8, 18
    grid = [[None] * 3 for _ in range(3)]
    if shapeless:
        for i, ing in enumerate(r["ingredients"]):
            grid[i // 3][i % 3] = ingredient(ing)
    else:
        pat = r["pattern"]
        for yi, row in enumerate(pat):
            for xi, ch in enumerate(row):
                if ch != " ":
                    grid[yi][xi] = ingredient(r["key"][ch])
    for yi in range(3):
        for xi in range(3):
            g = grid[yi][xi]
            slot(img, gx + xi * 18, gy + yi * 18, g[0] if g else None, target=g[2] if g else None)
    arrow(img, 70, 37)
    slot(img, 100, 32, res["id"], res.get("count", 1), big=True)
    return img


def machines_of(r: dict) -> list[str]:
    m = r.get("machine") or r.get("station")
    return [m] if isinstance(m, str) else list(m)


def process_panel(path: str, show_outputs: int | None = None) -> Image.Image:
    r = recipe(path)
    station = r["type"] == "tobacco:station"
    ins = [ingredient(i) for i in r["inputs"]]
    tools = [ingredient(i) for i in r.get("tools", [])]
    if station:
        outs = [(r["result"]["id"], r["result"].get("count", 1), None, None)]
    else:
        outs = []
        for o in r["outputs"]:
            it = o["item"]
            tgt = (it.get("components") or {}).get("tobacco:target")
            chance = o.get("chance")
            outs.append((it["id"], it.get("count", 1), tgt, f"{int(chance * 100)}%" if chance else None))
    if show_outputs:
        outs = outs[:show_outputs]
    machines = machines_of(r)

    n_in = len(ins) + len(tools)
    w = 7 + n_in * 18 + (5 if tools else 0) + 8 + 40 + 8 + len(outs) * 18 + (8 if len(outs) == 1 else 0) + 8
    title = name(outs[0][0]) + (f" ({name(outs[0][2])})" if outs[0][2] else "")
    w = max(w, 14 + FONT.width(title) + 10 + FONT.width(name("tobacco:" + machines[0])))
    h = 18 + 36 + 22 + (10 if r.get("water") else 0)
    img = panel(w, h)
    title_bar(img, w, title, name("tobacco:" + machines[0]))
    row = 38
    x = 7
    for it, c, tgt in ins:
        slot(img, x, row, it, c, target=tgt)
        x += 18
    if tools:
        x += 5
        for it, c, tgt in tools:
            slot(img, x, row, it, c, target=tgt)
            FONT.draw(img, x + 9 - FONT.width("tool") // 2, row + 20, "tool", (110, 110, 110))
            x += 18
    x += 8
    # machine icons above the arrow, time below
    mw = len(machines) * 18
    for i, m in enumerate(machines):
        img.alpha_composite(icon("tobacco:" + m, 16 * S), ((x + 20 - mw // 2 + i * 18 + 1) * S, (row - 20) * S))
    arrow(img, x + 9, row + 1)
    t = fmt_time(r["time"]) if r.get("time") else ""
    FONT.draw(img, x + 20 - FONT.width(t) // 2, row + 20, t, (64, 64, 64))
    if r.get("water"):
        wt = f"+{r['water']} mB water"
        FONT.draw(img, x + 20 - FONT.width(wt) // 2, row + 30, wt, (40, 80, 170))
    x += 40 + 8
    for i, (it, c, tgt, note) in enumerate(outs):
        if len(outs) == 1:
            slot(img, x, row - 4, it, c, big=True, target=tgt)
        else:
            slot(img, x, row, it, c, target=tgt)
            if note:
                FONT.draw(img, x + 9 - FONT.width(note) // 2, row + 20, note, (110, 110, 110))
            x += 18
    return img


def chain(steps: list, fname: str):
    """steps: [item, (machine, label), item, (machine, label), item, ...]; item may be (id, target)."""
    items = steps[0::2]
    links = steps[1::2]
    seg = 50
    w = 7 + len(items) * 18 + len(links) * seg + 7
    h = 66
    img = panel(w, h)
    x, row = 7, 26
    for i, it in enumerate(items):
        iid, tgt = (it if isinstance(it, tuple) else (it, None))
        slot(img, x, row, iid, target=tgt)
        lbl = name(iid)
        x += 18
        if i < len(links):
            machine, label = links[i]
            img.alpha_composite(icon(machine, 16 * S), ((x + seg // 2 - 8) * S, (row - 19) * S))
            arrow(img, x + seg // 2 - 11, row + 1)
            FONT.draw(img, x + seg // 2 - FONT.width(label) // 2, row + 21, label, (64, 64, 64))
            x += seg
    save(img, fname)


def showcase(items: list[str], cols: int, fname: str, title: str):
    rows = math.ceil(len(items) / cols)
    w, h = 14 + cols * 18, 20 + rows * 18 + 7
    img = panel(w, h)
    FONT.draw(img, 7, 6, title, (64, 64, 64))
    for i, it in enumerate(items):
        slot(img, 7 + (i % cols) * 18, 18 + (i // cols) * 18, it)
    save(img, fname)


def block_showcase(blocks: list[str], cols: int, fname: str, title: str, cell: int = 32):
    rows = math.ceil(len(blocks) / cols)
    w, h = 14 + cols * cell, 20 + rows * cell + 7
    img = panel(w, h)
    FONT.draw(img, 7, 6, title, (64, 64, 64))
    for i, b in enumerate(blocks):
        img.alpha_composite(icon(b, cell * S), ((7 + (i % cols) * cell) * S, (18 + (i // cols) * cell) * S))
    save(img, fname)


def tag_items(tag: str) -> list[str]:
    t = load_json("data", tag, "tags/item")
    out = []
    for v in t["values"]:
        v = v["id"] if isinstance(v, dict) else v
        out += tag_items(v[1:]) if v.startswith("#") else [v]
    return out


# ------------------------------------------------------------------ main


def main():
    for p in ["drying_rack", "rolling_table", "rolling_paper", "matches", "screw_press", "wooden_vat",
              "pot_still", "combustion_generator", "cigarette_machine", "quest_book"]:
        save(crafting_panel(p), f"craft_{p}.png")

    for p in ["rolling_table/rolled_cigarette", "rolling_table/bidi", "chopper/chopped_tobacco",
              "fermentation_barrel/fermented_leaves", "cigarette_machine/factory_cigarettes",
              "filler/nicopod_8mg", "germinator/yeast", "screw_press/apple_juice", "wooden_vat/cider",
              "brew_kettle/wort_blonde_beer", "pot_still/gin", "bar_counter/mojito"]:
        save(process_panel(p), f"recipe_{p.split('/')[1]}.png")

    chain(["tobacco:green_tobacco_leaf", ("tobacco:drying_rack", "1 day"), "tobacco:dried_tobacco_leaf",
           ("tobacco:fermentation_barrel", "3 days"), "tobacco:fermented_tobacco_leaf",
           ("tobacco:chopper", "5 s"), "tobacco:chopped_tobacco", ("tobacco:rolling_table", "+ paper"),
           "tobacco:rolled_cigarette"], "chain_tobacco.png")
    chain(["minecraft:apple", ("tobacco:screw_press", "8 s"), "tobacco:apple_juice",
           ("tobacco:wooden_vat", "+ yeast"), "tobacco:cider", ("tobacco:pot_still", "cut"), "tobacco:apple_brandy",
           ("tobacco:oak_aging_barrel", "aging"), "tobacco:apple_brandy"], "chain_cider.png")
    chain(["tobacco:barley", ("tobacco:germinator", "1 day"), "tobacco:sprouted_barley",
           ("tobacco:drying_rack", "dry"), "tobacco:malt", ("tobacco:brew_kettle", "+ hops"),
           ("tobacco:wort", "tobacco:blonde_beer"), ("tobacco:wooden_vat", "+ yeast"), "tobacco:blonde_beer"],
           "chain_beer.png")

    showcase(tag_items("tobacco:products"), 12, "showcase_products.png", "Tobacco products")
    drinks = [f"tobacco:{os.path.splitext(f)[0]}" for f in sorted(os.listdir(os.path.join(RES, "data/tobacco/drinks")))]
    showcase(drinks, 12, "showcase_drinks.png", "Drinks")

    block_showcase([f"tobacco:{b}" for b in [
        "drying_rack", "mortar", "fermentation_barrel", "drying_shed", "chopper", "combustion_generator", "battery",
        "salt_pan", "snus_press", "flavor_infuser", "cigarette_machine", "packager", "extraction_still", "filler",
        "vending_machine", "humidor", "hookah", "rolling_table", "cigar_table", "pipe_workshop", "electronics_bench"]],
        7, "showcase_tobacco_machines.png", "Tobacco machines and workstations")
    block_showcase([f"tobacco:{b}" for b in [
        "screw_press", "wooden_vat", "germinator", "brew_kettle", "pot_still", "oak_aging_barrel",
        "hydraulic_press", "steel_vat", "distillation_column", "bottler", "beer_tap", "wine_cellar", "bar_counter"]],
        7, "showcase_alcohol_machines.png", "Alcohol machines")


if __name__ == "__main__":
    main()
