"""Procedural 16x16 textures for every item and block of Tabac & Co.

Usage: python tools/gen_textures.py <resources dir>
Deterministic. Replace any PNG with hand-made art; re-running overwrites them, so delete the entry here first.
"""
import math
import random
import sys
from pathlib import Path

sys.path.insert(0, str(Path(__file__).parent))
import content as C  # noqa: E402
from sprites import (SEED_POS, Sprite, T, barrel_side, barrel_top, book, bottle, box, bush, cigar, cigarette,  # noqa: E402
                     grain_crop, grains, icon_overlay, jar, leaf, metal_panel, mix, pile, plant_cross, planks, pouch,
                     rgb, shade, stone_tex, tin)

ROOT = Path(sys.argv[1]) / "assets" / "tobacco" / "textures"
ITEM = ROOT / "item"
BLOCK = ROOT / "block"


def item(name, s):
    s.save(ITEM / f"{name}.png")


def block(name, s):
    s.save(BLOCK / f"{name}.png")


# =================================================================== tobacco materials (tinted grey)
item("green_tobacco_leaf", leaf(0xC8C8C8, 0xF4F4F4, 0x8A8A8A, seed=3))
item("dried_tobacco_leaf", leaf(0xD0D0D0, 0xF6F6F6, 0x909090, seed=4))
item("fermented_tobacco_leaf", leaf(0xBEBEBE, 0xE0E0E0, 0x7C7C7C, seed=5))
item("moldy_tobacco_leaf", leaf(0x6F7550, 0x8F9470, 0x4A4E33, spots=0xE6E8D8, seed=6))


def shreds(seed=8):
    rnd = random.Random(seed)
    s = Sprite()
    for _ in range(26):
        x, y = rnd.randint(3, 11), rnd.randint(6, 13)
        ln = rnd.randint(2, 4)
        horiz = rnd.random() < 0.5
        c = (200 + rnd.randint(-30, 30),) * 3
        for k in range(ln):
            s.put(x + (k if horiz else 0), y + (0 if horiz else k), c)
    return s.outline(0x5A5A5A)


item("chopped_tobacco", shreds())
item("tobacco_powder", pile(0xC8C8C8, seed=9, height=5))
for v, (_, _, _, leaf_c, dried, ferm) in C.VARIETIES.items():
    item(f"{v}_seeds", grains(shade(ferm, 0.9), SEED_POS))

s = Sprite()
s.stick(3, 14, 12, 2, [(0xA88A5A, 0x7A6038)])
s.put(13, 2, 0x8A6A3A)
s.outline(0x3A2A18)
item("tobacco_stalk", s)
item("ash", pile(0x8E8E8E, seed=11, height=4))
item("cigarette_butt", cigarette(length=5, ember=None, tip_len=3, paper=0xEDE6D6))
s = Sprite()
for (cx, cy, r) in ((6, 10, 3.2), (10, 8, 3.0), (8, 5, 2.6)):
    s.ellipse(cx, cy, r, r * 0.8, 0x4FB06A)
s.line(8, 15, 8, 8, 0x2E7A40)
item("mint", s.outline(0x1E4A2A))
item("salt", pile(0xF2F2F2, seed=12, height=5))
s = Sprite()
for (x, y) in ((3, 9), (7, 8), (10, 10), (5, 12)):
    s.rect(x, y, x + 3, y + 3, 0x2A2A2A, True)
item("hookah_charcoal", s.outline(0x101010))
item("glycerin", jar(0xF0E8B0, 0xDDDDDD))
s = Sprite()
s.rect(3, 4, 12, 12, 0xF4F4F0, True)
s.noise(0.1, 4)
item("cellulose", s.outline(0x9A9A90))
s = Sprite()
s.rect(6, 4, 9, 13, (210, 230, 240, 180))
s.rect(6, 8, 9, 13, 0xC08A20)
s.rect(6, 2, 9, 3, 0x6A4A2A)
item("nicotine_vial", s.outline(0x2A2A2A))
s = Sprite()
s.rect(5, 5, 10, 14, (210, 230, 240, 180))
s.rect(5, 8, 10, 14, 0x4AA0D8)
s.rect(7, 2, 8, 4, 0xEEEEEE)
item("e_liquid", s.outline(0x2A2A2A))
item("molasses", jar(0x5A3418))
s = Sprite()
s.rect(2, 3, 13, 12, 0x3A6EB8, True)
for x in range(3, 13, 2):
    s.line(x, 4, x, 11, 0x7AA8E0)
s.rect(5, 6, 10, 9, 0xE8F0FA)
item("manufacturing_plans", s.outline(0x1A2A48))
s = Sprite()
s.rect(2, 5, 13, 11, 0x9C6B3C, True)
for y in (7, 9):
    s.line(3, y, 12, y, 0x5A3A1E)
item("cigar_mold", s.outline(0x3A2410))
for mod, col in (("speed_module", 0xD94A3A), ("efficiency_module", 0x3AA84A)):
    s = Sprite()
    s.rect(3, 3, 12, 12, 0x2A3A2A, True)
    s.rect(5, 5, 10, 10, col, True)
    for x in (4, 7, 10):
        s.put(x, 2, 0xD4AF37)
        s.put(x, 13, 0xD4AF37)
    item(mod, s.outline(0x101010))

# =================================================================== tobacco products
item("rolled_cigarette", cigarette(paper=0xF7F0DC, tip=0xE6C48A, tip_len=2, speckle=False))
item("bidi", cigarette(paper=0x8A6A3A, tip=0x6A4A24, tip_len=0, length=10, band=0xD94A3A, speckle=False))
item("unfiltered_cigarette", cigarette(tip=0x8A5A2A, tip_len=1, speckle=False))
item("factory_cigarette", cigarette(tip=0xE0903A, tip_len=4))
item("menthol_cigarette", cigarette(tip=0xF4FBF6, tip_len=4, band=0x2EC46A, speckle=False))
item("slim_cigarette", cigarette(length=12, thick=2, tip=0xF2E2C8, tip_len=4, band=0xD4AF37, speckle=False))
item("crimson_cigarette", cigarette(paper=0xC0303A, tip=0x3A1A1A, ember=0xFFB040, speckle=False))
item("cigarillo", cigar(0x6A4024, None, length=9))
item("classic_cigar", cigar(0x7A4A24, 0xC0392B))
item("unaged_cigar", cigar(0x6E6A30, None))
item("luxury_cigar", cigar(0x5A3418, 0xD4AF37, length=12))
item("vintage_cigar", cigar(0x4A2A14, 0xF2D060, length=12))
item("chorus_cigar", cigar(0x6E4A7A, 0xE8D0F0))
item("gold_banded_cigar", cigar(0x7A4A24, 0xF5D040))


def pipe(bowl, stem):
    s = Sprite()
    s.rect(9, 5, 13, 11, bowl, True)
    s.rect(10, 5, 12, 6, shade(bowl, 0.4))
    s.line(2, 12, 9, 10, stem, width=1)
    s.line(2, 13, 9, 11, shade(stem, 0.7), width=1)
    return s.outline(0x201810)


item("bamboo_pipe", pipe(0xC8B060, 0xA8963A))
item("wooden_pipe", pipe(0x7A4A24, 0x3A2414))
item("meerschaum_pipe", pipe(0xF0E8D4, 0x2A1A10))
for flav, col in (("honey", 0xE8B030), ("berry", 0xB02A4A), ("cocoa", 0x5A3420), ("apple", 0x6AB03A)):
    item(f"{flav}_pipe_tobacco", pouch(col))
for flav, col in (("apple", 0xD94A3A), ("mint", 0x5AC08A), ("watermelon", 0xF2667A), ("glow_berry", 0xF5C542), ("chorus", 0xB07CC6)):
    item(f"{flav}_molasses", jar(col))
item("loose_snus", tin(0x3A5A8A, label=0xE8E8E8))
s = Sprite()
s.rect(4, 6, 11, 11, 0xF4F0E8, True)
s.rect(5, 7, 10, 10, 0xE8E0D0)
item("portion_snus", s.outline(0x6A6A60))
item("nicopod_4mg", tin(0xE8E8E8, 0x6AC06A))
item("nicopod_8mg", tin(0xE8E8E8, 0xE8A03A))
item("nicopod_16mg", tin(0xE8E8E8, 0xD93A3A))
item("snuff", tin(0x8A5A2A, label=0xD4B070))
item("menthol_snuff", tin(0x2A8A5A, label=0xD8F0E0))
s = Sprite()
for k in range(9):
    x, y = 3 + k, 12 - k // 2 - (k % 2)
    s.rect(x, y, x + 1, y + 2, 0x5A3418 if k % 2 else 0x6E4220)
item("chewing_tobacco", s.outline(0x201008))
s = Sprite()
s.stick(3, 13, 12, 4, [(0x3A3A44, 0x22222A), (0x6A6A78, 0x44444E)])
s.put(13, 3, 0x6AD0FF)
item("e_cigarette", s.outline(0x101014))
s = Sprite()
s.rect(6, 3, 9, 13, 0xE84A8A, True)
s.rect(6, 3, 9, 5, 0x4AD0E8)
item("disposable_puff", s.outline(0x2A1020))
s = Sprite()
s.rect(6, 3, 9, 13, 0x8A8A8A, True)
item("empty_puff", s.outline(0x2A2A2A))
s = Sprite()
s.rect(3, 4, 12, 11, 0xE8C8A0, True)
s.rect(5, 6, 10, 9, 0xD4B088)
item("nicotine_patch", s.outline(0x8A6A4A))
s = Sprite()
s.rect(2, 4, 13, 11, (220, 230, 235, 200), True)
for x in (4, 8):
    for y in (5, 8):
        s.rect(x, y, x + 2, y + 1, 0xF4F4F4, True)
item("nicotine_gum", s.outline(0x6A6A70))
item("cigarette_pack", box(0xC0392B, 0xF4F0E8))
item("menthol_cigarette_pack", box(0x2A8A5A, 0xF4F0E8))
item("slim_cigarette_pack", box(0xE8E8F0, 0x8A7AC8))

# =================================================================== accessories
s = Sprite()
for y in range(3, 13):
    for x in range(3, 13):
        s.put(x, y, 0xF4EFE1 if (x + y) % 5 else 0xE6DFCB)
s.rect(3, 4, 12, 4, 0xD8C98E)
s.rect(13, 5, 13, 14, 0xD9D1BB)
s.rect(5, 14, 13, 14, 0xB8AE93)
item("rolling_paper", s)
s = Sprite()
s.ellipse(8, 8, 4, 3.5, 0xEFE9D8)
item("filter", s.outline(0x6F6652))
s = Sprite()
for ox in (0, 3, 6):
    for k in range(9):
        s.put(3 + ox + k // 3, 13 - k, 0xD9B47A if k % 2 else 0xC39A5E)
    for (dx, dy) in ((3, 3), (4, 3), (3, 4), (4, 4), (3, 2)):
        s.put(ox + 3 + dx - 3 + 3, dy, 0xB3261E if dy >= 3 else 0xE04A3A)
item("matches", s)
s = Sprite()
s.rect(5, 6, 10, 14, 0xC23B32, True)
s.rect(5, 3, 10, 5, 0xB0B6BC, True)
s.put(6, 2, 0xFFB43A)
s.put(6, 1, 0xFFE27A)
item("lighter", s.outline(0x3A1210))


def cutter(metal):
    s = Sprite()
    s.ellipse(8, 8, 5, 3, metal)
    s.ellipse(8, 8, 2, 1.4, T, shading=False)
    s.rect(1, 7, 3, 9, shade(metal, 0.8), True)
    s.rect(13, 7, 15, 9, shade(metal, 0.8), True)
    return s.outline(0x202020)


item("cigar_cutter", cutter(0xC0C6CC))
item("golden_cigar_cutter", cutter(0xE8C040))
s = Sprite()
s.line(2, 13, 13, 3, 0x1E1E1E)
s.line(3, 13, 14, 3, 0x3A3A3A)
s.rect(12, 2, 14, 4, 0xD4AF37)
item("cigarette_holder", s)
s = Sprite()
s.line(2, 13, 13, 3, 0xB8902A)
s.line(3, 13, 14, 3, 0xF2D060)
s.rect(12, 2, 14, 4, 0xFFF0A0)
item("golden_cigarette_holder", s)
item("cigarette_case", box(0xC0C6CC, 0x8A9096, 2, 4, 13, 12))
s = Sprite()
s.rect(5, 2, 10, 14, 0x6A4024, True)
s.rect(5, 2, 10, 4, 0xD4AF37)
item("cigar_case", s.outline(0x201008))
item("snuff_box", tin(0xB08A3A, label=0x6A4A2A))
item("snus_box", tin(0x2A2A2A, label=0xC0C0C0))
s = Sprite()
s.rect(5, 5, 11, 13, 0xA0A6AC, True)
s.rect(6, 2, 9, 4, 0x8A9096)
s.rect(1, 8, 4, 12, 0x7A4A24, True)
item("smoker", s.outline(0x202020))
s = Sprite()
s.ellipse(9, 6, 4.5, 4.5, 0x6A4A2A)
s.ellipse(9, 6, 3.2, 3.2, (190, 220, 240, 200), shading=False)
s.line(2, 14, 6, 9, 0x3A2414, width=2)
item("magnifier", s)
item("withdrawal_notebook", book(0x3A7A4A))
item("sobriety_notebook", book(0x3A5A9A))
item("quest_book", book(0x8A2E1E, 0xE8C060))

# =================================================================== alcohol ingredients
item("barley_seeds", grains(0xC8A860, SEED_POS))
s = Sprite()
for x in (5, 8, 11):
    s.line(x - 2, 15, x, 5, 0xB89A4A)
    for y in range(2, 7):
        s.put(x + (y % 2), y, 0xE0C060)
item("barley", s.outline(0x5A4A20))
s = grains(0xD8C080, SEED_POS)
for (x, y) in SEED_POS[:4]:
    s.put(x, y - 1, 0x8AC04A)
item("sprouted_barley", s)
item("malt", grains(0xC88A3A, SEED_POS + [(6, 3)]))
item("roasted_malt", grains(0x5A3418, SEED_POS + [(6, 3)]))
s = Sprite()
s.line(3, 12, 12, 10, 0x8A6A3A, width=2)
s.line(6, 11, 5, 14, 0x7A5A2A)
s.line(9, 10, 10, 14, 0x7A5A2A)
s.put(12, 9, 0x6AB03A)
item("hops_rhizome", s.outline(0x3A2A18))
s = Sprite()
s.ellipse(8, 9, 4, 5.5, 0x8AC84A)
for y in range(5, 14, 2):
    for x in range(5, 12):
        if s.get(x, y)[3]:
            s.put(x, y, 0x6AA03A)
s.line(8, 2, 8, 4, 0x4A7A2A)
item("hops", s.outline(0x2A4A1A))


def grapes(color):
    s = Sprite()
    for (x, y) in ((5, 5), (8, 5), (11, 5), (6, 8), (9, 8), (7, 11), (10, 11), (8, 14)):
        s.ellipse(x, y, 1.9, 1.9, color)
    s.line(8, 1, 8, 3, 0x5A3A1A)
    s.put(9, 2, 0x4A8A2A)
    return s.outline(shade(color, 0.35))


item("red_grapes", grapes(0x6A1A4A))
item("white_grapes", grapes(0xB8D060))
item("rice", grains(0xF2EEE0, SEED_POS))
s = Sprite()
for a in range(5):
    ang = math.pi * (0.15 + a * 0.175)
    s.line(8, 14, 8 + math.cos(ang) * 6, 14 - math.sin(ang) * 7, 0x5A9A8A)
item("agave_pup", s.outline(0x2A4A40))
s = Sprite()
s.ellipse(8, 9, 5, 5.5, 0xC8B860)
for y in range(5, 14, 2):
    for x in range(4, 13, 2):
        if s.get(x, y)[3]:
            s.put(x, y, 0x8AA850)
item("agave_heart", s.outline(0x4A4A20))
s = Sprite()
for (x, y) in ((5, 6), (9, 5), (7, 9), (11, 9), (5, 12), (9, 12)):
    s.ellipse(x, y, 1.8, 1.8, 0x3A4A8A)
item("juniper_berries", s.outline(0x1A2040))
item("wormwood_seeds", grains(0x6A7A5A, SEED_POS))
s = Sprite()
s.line(8, 15, 8, 3, 0x8A9A80)
for y in range(4, 14, 2):
    s.line(8, y, 4 if y % 4 else 12, y - 2, 0xB0C0A8)
item("wormwood", s.outline(0x3A4A38))
item("anise_seeds", grains(0x8A7A4A, SEED_POS))
s = Sprite()
for k in range(5):
    ang = k * 2 * math.pi / 5
    s.line(8, 8, 8 + math.cos(ang) * 5, 8 + math.sin(ang) * 5, 0x8A5A2A)
s.put(8, 8, 0x5A3418)
item("anise", s.outline(0x3A2410))
s = Sprite()
s.ellipse(5, 11, 3, 3, 0xC0182A)
s.ellipse(11, 11, 3, 3, 0xA01020)
s.line(5, 8, 8, 2, 0x4A6A2A)
s.line(11, 8, 8, 2, 0x4A6A2A)
item("cherries", s.outline(0x400810))
item("yeast", pile(0xE8D8A8, seed=21, height=5))
item("marc", pile(0x5A1A3A, seed=22, height=5))
item("spent_grain", pile(0x9A7A4A, seed=23, height=5))
s = Sprite()
s.rect(5, 5, 10, 11, 0xC8A070, True)
s.noise(0.2, 5)
item("cork", s.outline(0x5A4020))
s = Sprite()
s.rect(5, 4, 10, 14, 0xC0C6CC, True)
s.rect(6, 2, 9, 3, 0xA0A6AC)
s.rect(5, 8, 10, 8, 0x8A9096)
item("shaker", s.outline(0x2A2A2A))
item("mug", bottle(shape="mug"))
item("wine_glass", bottle(shape="wine_glass"))
item("shot_glass", bottle(shape="shot_glass"))
s = bottle(shape="mug")
for y in range(16):
    for x in range(16):
        c = s.get(x, y)
        if c[3] and c[:3] != (238, 238, 238):
            s.put(x, y, mix(c, 0xE8C040, 0.7))
item("golden_mug", s)
s = Sprite()
s.ellipse(8, 9, 5.5, 5.5, 0x7A5030)
s.rect(7, 2, 9, 4, 0x5A3A20)
s.line(3, 4, 12, 13, 0x3A2414)
item("canteen", s.outline(0x2A1808))
s = Sprite()
s.ellipse(8, 8, 6, 6.5, 0x9C6B3C)
for y in (4, 12):
    s.line(3, y, 12, y, 0x5A5A5A)
item("keg", s.outline(0x3A2410))
for liquid in ("wort", "mash", "wash"):
    item(liquid, bottle(shape="flask"))
    item(f"{liquid}_liquid", bottle(shape="flask", liquid=True))

# drinks: shared vessels + liquid masks (tinted per drink)
for shape in ("bottle", "mug", "wine_glass", "shot_glass"):
    item(f"drink_{shape}", bottle(shape=shape))
    item(f"drink_{shape}_liquid", bottle(shape=shape, liquid=True))

# =================================================================== crops & plants
TOBACCO_PAL = {
    "crimson": (0xB0303A, 0xF0A040, 0x6A1A1A),
    "chorus": (0x9C6FAE, 0xE8D0F0, 0x5A3A6A),
}
for v, info in C.VARIETIES.items():
    leaf_c, flower, stem = TOBACCO_PAL.get(v, (info[3], 0xE88FB5, shade(info[3], 0.75)))
    for st in range(8):
        block(f"{v}_tobacco_stage{st}", plant_cross(st, 8, leaf_c, flower, stem, seed=st))
    for st in range(5, 8):
        block(f"{v}_tobacco_stage{st}_topped", plant_cross(st, 8, leaf_c, flower, stem, topped=True, seed=st))
for st in range(8):
    block(f"barley_stage{st}", grain_crop(st, 8, 0x8AA850, 0xE0C060))
    block(f"rice_stage{st}", grain_crop(st, 8, 0x6AA850, 0xF0ECD8))
    block(f"wormwood_stage{st}", plant_cross(st, 8, 0x9AAA90, 0xE8E070, wide=4))
    block(f"anise_stage{st}", plant_cross(st, 8, 0x6AA850, 0xF4F4F0, wide=4))
for st in range(4):
    s = Sprite()
    for a in range(3 + st * 2):
        ang = math.pi * (0.1 + a * 0.8 / max(1, 2 + st * 2))
        ln = 3 + st * 2.5
        s.line(8, 15, 8 + math.cos(ang) * ln, 15 - math.sin(ang) * ln * 1.1, 0x5A9A8A)
    block(f"agave_stage{st}", s)
    block(f"juniper_bush_stage{st}", bush(st, 0x3A6A4A, 0x3A4A8A))
    block(f"mint_stage{st}", bush(st, 0x4FB06A, None))
block("wild_barley", grain_crop(7, 8, 0x8AA850, 0xE0C060))
block("wild_hops", bush(3, 0x5A9A3A, 0x9AD050))
block("wild_grapevine", bush(3, 0x4A8A3A, 0x6A1A4A))
block("wild_wormwood", plant_cross(6, 8, 0x9AAA90, 0xE8E070, wide=4))
block("wild_anise", plant_cross(6, 8, 0x6AA850, 0xF4F4F0, wide=4))
block("wild_tobacco", plant_cross(6, 8, 0x5F9E35, 0xE88FB5))

# trellis + plant overlays
s = Sprite()
for x in (2, 13):
    s.rect(x, 0, x + 1, 15, 0x8A6238, True)
for y in (3, 8, 13):
    s.rect(2, y, 14, y, 0xA07848)
block("trellis", s)
for plant, (leaf_c, fruit) in {"hops": (0x5A9A3A, 0x9AD050), "red_grape": (0x4A8A3A, 0x6A1A4A), "white_grape": (0x4A8A3A, 0xB8D060)}.items():
    for age in range(4):
        rnd = random.Random(age * 7 + len(plant))
        s = Sprite()
        density = 10 + age * 18
        for _ in range(density):
            x, y = rnd.randint(1, 14), rnd.randint(16 - 4 - age * 4, 15)
            s.put(x, y, shade(leaf_c, 0.8 + 0.4 * rnd.random()))
        if age == 3:
            for _ in range(8):
                x, y = rnd.randint(3, 12), rnd.randint(3, 13)
                s.rect(x, y, x + 1, y + 1, fruit)
        block(f"trellis_{plant}_{age}", s)

# =================================================================== machines & blocks
MATERIALS = {
    "wood": lambda seed: planks(0xA2824E, seed),
    "metal": lambda seed: metal_panel(0x9AA0A6, seed),
    "copper": lambda seed: metal_panel(0xC2703A, seed),
    "stone": lambda seed: stone_tex(0x8A8A8A, seed),
    "rusty": lambda seed: metal_panel(0x8A5A3A, seed).noise(0.35, seed),
    "glass": lambda seed: metal_panel(0x7AC0C8, seed, rivets=False),
}
MACHINE_ICONS = {
    "drying_shed": ("leaf", 0xD9B060), "chopper": ("gear", 0xE0E0E0), "combustion_generator": ("flame", 0xFF8A2A),
    "battery": ("battery", 0x3AD94A), "snus_press": ("press", 0x4A7AD9), "flavor_infuser": ("drop", 0xD94AA0),
    "cigarette_machine": ("cigarette", 0xF4F0E8), "packager": ("box", 0xD9A03A), "extraction_still": ("drop", 0xE0B030),
    "filler": ("bottle", 0x6AD0FF), "vending_machine": ("coin", 0xF2D060), "humidor": ("snow", 0xA0E0FF),
    "screw_press": ("press", 0x7A1A4A), "germinator": ("grain", 0x8AC84A), "brew_kettle": ("flame", 0xF2C14E),
    "pot_still": ("column", 0xF0E0B0), "hydraulic_press": ("press", 0xD94A3A), "steel_vat": ("snow", 0xE0F0FF),
    "distillation_column": ("column", 0x6AD0FF), "bottler": ("bottle", 0x8AE08A), "beer_tap": ("bottle", 0xF2C14E),
    "wine_cellar": ("bottle", 0x9A1A3A), "broken_cigarette_machine": ("x", 0xB03030),
}
for i, (bid, (en, fr, de, kind, mat)) in enumerate(C.BLOCKS.items()):
    if kind in ("bbmodel",):
        continue
    base = MATERIALS.get(mat, MATERIALS["wood"])
    if kind == "machine":
        block(f"{bid}_side", base(i))
        block(f"{bid}_top", base(i + 100))
        icon, col = MACHINE_ICONS.get(bid, ("gear", 0xE0E0E0))
        front = base(i + 200)
        front.rect(3, 3, 12, 12, shade(rgb(0x2A2A2A), 1), False)
        block(f"{bid}_front", icon_overlay(front, icon, col))
        lit = base(i + 200)
        lit.rect(3, 3, 12, 12, 0x3A2A1A)
        block(f"{bid}_front_on", icon_overlay(lit, icon, shade(col, 1.3)))
    elif kind in ("barrel", "aging_barrel"):
        wood = {"oak": 0xA2824E, "dark_oak": 0x4A3018, "cherry": 0xE0A8A0, "birch": 0xD8C890, "nether": 0x6A2A4A}.get(mat, 0x8A6238)
        block(f"{bid}_side", barrel_side(wood))
        block(f"{bid}_top", barrel_top(wood))
    elif kind in ("station", "table"):
        block(f"{bid}_side", base(i))
        top = base(i + 100)
        accent = {"pipe_workshop": 0x6A4024, "electronics_bench": 0x2A6A3A, "bar_counter": 0x7A1A2A,
                  "tobacconist_counter": 0x3A2A5A, "cigar_table": 0x2A1A10}.get(bid, 0x3E6B3A)
        top.rect(2, 2, 13, 13, accent)
        top.noise(0.15, i)
        block(f"{bid}_top", top)
        front = base(i + 200)
        front.rect(4, 6, 11, 10, shade(accent, 1.3), True)
        block(f"{bid}_front", front)
    else:
        block(bid, base(i))

# hookah, ashtray, sign, tank, cable, salt pan, charger, mortar, keg
s = Sprite()
s.rect(0, 0, 15, 15, (120, 200, 210, 140))
s.rect(0, 10, 15, 15, (70, 140, 200, 220))
block("hookah_glass", s)
block("hookah_metal", metal_panel(0xC8A040, 5, rivets=False))
block("ashtray", stone_tex(0x5A5A60, 3))
block("ashtray_inside", pile(0x6A6A6A, seed=31, height=6))
s = Sprite()
s.rect(0, 0, 15, 15, 0xF4F4F4)
s.ellipse(8, 8, 7, 7, 0xD02A2A, shading=False)
s.ellipse(8, 8, 5.5, 5.5, 0xF4F4F4, shading=False)
for k in range(-4, 5):
    s.put(8 + k, 8 - k, 0xD02A2A)
    s.put(8 + k, 9 - k, 0xD02A2A)
s.rect(5, 7, 10, 8, 0x2A2A2A)
block("no_smoking_sign", s)
s = Sprite()
s.rect(0, 0, 15, 15, (180, 210, 220, 110))
for x in (0, 15):
    s.rect(x, 0, x, 15, 0x8A9096)
s.rect(0, 0, 15, 0, 0x8A9096)
s.rect(0, 15, 15, 15, 0x8A9096)
block("liquid_tank_side", s)
block("liquid_tank_top", metal_panel(0x9AA0A6, 9))
# insulated copper cable: dark rubber sheath with copper bands
s = Sprite()
for y in range(16):
    for x in range(16):
        c = 0x2E2A28 if (x + y) % 5 else 0x3A3532
        if x in (0, 15) or y in (0, 15):
            c = 0x1E1A18
        s.put(x, y, c)
for y in (3, 4, 11, 12):
    for x in range(1, 15):
        s.put(x, y, 0xD07A3A if y in (3, 11) else 0x9A5226)
block("copper_cable", s)
s = stone_tex(0x9A9A9A, 6)
s.rect(2, 2, 13, 13, 0xE8ECEE)
s.noise(0.08, 2)
block("salt_pan_top", s)
block("keg_side", barrel_side(0x9C6B3C))
block("keg_top", barrel_top(0x9C6B3C))

# drying rack & rolling table (used by the Blockbench models)
s = Sprite()
rnd = random.Random(21)
for y in range(16):
    for x in range(16):
        c = shade(0x7A5A33, 0.85 + 0.25 * rnd.random())
        s.put(x, y, shade(c, 0.8) if x % 5 == 0 else c)
block("drying_rack_frame", s)
s = Sprite()
for y in range(16):
    for x in range(16):
        if x in (0, 15) or y in (0, 15):
            s.put(x, y, 0x6B4E2B)
        elif x % 3 == 1 or y % 3 == 1:
            s.put(x, y, 0xD8C9A3 if ((x // 3) + (y // 3)) % 2 else 0xB8A780)
block("drying_rack_mesh", s)
side = planks(0xA2824E, 31)
side.rect(4, 6, 11, 10, 0x8A6B40)
side.rect(4, 6, 11, 6, 0x6E5330)
side.rect(4, 10, 11, 10, 0x6E5330)
side.put(7, 8, 0xD7C47A)
side.put(8, 8, 0xD7C47A)
block("rolling_table_side", side)
block("rolling_table_bottom", planks(0x8F7144, 32))
top = planks(0xA2824E, 33)
top.rect(2, 2, 13, 13, 0x3E6B3A)
top.noise(0.1, 3)
block("rolling_table_top", top)

# =================================================================== GUI, effects, villagers
icons = Sprite(126, 9)
LEAF = ["...##....", "..####...", ".######..", ".#######.", "########.", ".#######.", "..#####..", "...###...", "..#......"]
BOTTLE = ["...##....", "...##....", "...##....", "..####...", ".######..", ".######..", ".######..", ".######..", "..####..."]


def draw(ox, shape, fill, border, half=False):
    for y, row in enumerate(shape):
        for x, ch in enumerate(row):
            if ch == "#":
                inner = 0 < x < 8 and 0 < y < 8 and row[x - 1] == "#" and row[x + 1] == "#" \
                        and shape[y - 1][x] == "#" and shape[y + 1][x] == "#"
                c = border
                if inner:
                    c = fill if fill is not None and (not half or x <= 4) else 0x3B3B3B
                icons.put(ox + x, y, c)


draw(0, LEAF, None, 0x1D2B12)
draw(9, LEAF, 0x6FB43F, 0x1D2B12, True)
draw(18, LEAF, 0x6FB43F, 0x1D2B12)
draw(27, LEAF, 0xD1443A, 0x4A0F0B)
for i, c in enumerate((0xE8D36A, 0xE89A3A, 0xD9532C, 0x8E1F1F)):
    for y in range(9):
        for x in range(9):
            d = math.hypot(x - 4, y - 4)
            if d <= 3.6:
                icons.put(36 + i * 9 + x, y, 0x1A1A1A if d > 2.7 else c)
draw(72, BOTTLE, None, 0x2A1A10)
draw(81, BOTTLE, 0xC27A2E, 0x2A1A10, True)
draw(90, BOTTLE, 0xC27A2E, 0x2A1A10)
draw(99, BOTTLE, 0x9E2A5A, 0x2A0A1A)
icons.save(ROOT / "gui" / "nicotine_icons.png")

EFFECT_COLORS = {"concentration": 0x7FB3D5, "calm": 0xA3C99A, "clarity": 0xE8F4F8, "cough": 0x8C8C8C, "short_breath": 0x6E7B8B,
                 "bad_breath": 0x9C8B3E, "withdrawal": 0x5A5A5A, "warmth": 0xE2683C, "courage": 0xD9822B, "conviviality": 0xE6B85C,
                 "glow": 0xF5D26B, "drunkenness": 0x8E3F6B, "hangover": 0x7A7F4A, "alcohol_withdrawal": 0x4A3F5A,
                 "hallucination": 0x9CCB3A, "gentleman": 0x6B4423, "new_lungs": 0xBFE3F0, "steel_liver": 0xB0B7BF}
for eid, col in EFFECT_COLORS.items():
    s = Sprite(18, 18)
    s.ellipse(9, 9, 7, 7, col)
    s.ellipse(9, 9, 3, 3, shade(col, 1.3))
    s.outline(shade(col, 0.4))
    s.save(ROOT / "mob_effect" / f"{eid}.png")

PROF_COLORS = {"tobacco_planter": (0x6A8A3A, 0xB07A38), "tobacconist": (0x3A2A5A, 0xD4AF37),
               "winemaker": (0x6A1A3A, 0x8AC04A), "tavern_keeper": (0x7A4A24, 0xF2C14E)}
for pid, (apron, accent) in PROF_COLORS.items():
    for folder in ("villager", "zombie_villager"):
        s = Sprite(64, 64)
        # apron over the body (front of the body texture: x 20-28, y 20-32) and robe (x 20-28, y 38-56)
        for y in range(20, 32):
            for x in range(20, 28):
                s.put(x, y, apron)
        for y in range(38, 56):
            for x in range(20, 28):
                s.put(x, y, shade(apron, 0.9))
        for x in range(20, 28):
            s.put(x, 24, accent)
        # hat brim on the head top
        for y in range(0, 8):
            for x in range(8, 16):
                s.put(x, y, accent)
        s.save(ROOT / "entity" / folder / "profession" / f"{pid}.png")

print("textures written to", ROOT)

# =================================================================== materials for the 3D item models (Blockbench)
block("pipe_briar", planks(0x5A3418, 41))
block("pipe_bamboo", planks(0xC8B060, 42))
s = stone_tex(0xEFE8D6, 43)
block("pipe_meerschaum", s)
block("pipe_stem", stone_tex(0x2A2420, 44))
s = Sprite()
s.rect(0, 0, 15, 15, 0x3A3A3A)
for (x, y) in ((3, 4), (7, 9), (11, 5), (5, 12), (12, 11), (9, 2)):
    s.rect(x, y, x + 1, y + 1, 0xFF6A1A)
block("pipe_ember", s)
block("cigar_wrapper", planks(0x7A4A24, 45))
s = Sprite()
s.rect(0, 0, 15, 15, 0xC0392B)
s.rect(0, 6, 15, 9, 0xD4AF37)
block("cigar_band", s)
s = Sprite()
s.rect(0, 0, 15, 15, 0x8A8A8A)
s.noise(0.3, 7)
block("cigar_ash", s)


# =================================================================== shared part materials for the Blockbench machine models
def brushed(base, seed, streak=0.04):
    rnd = random.Random(seed)
    sp = Sprite()
    for y in range(16):
        row = 1 + rnd.uniform(-streak, streak)
        for x in range(16):
            sp.put(x, y, shade(base, row * (0.97 + 0.05 * rnd.random())))
    return sp


block("part_steel", brushed(0xA4ABB2, 101))
block("part_dark_steel", brushed(0x3E444A, 102))
block("part_brass", brushed(0xC8A040, 103, 0.08))
s = brushed(0xC0703A, 104, 0.02)
s.noise(0.06, 104)
block("part_copper", s)
s = brushed(0x8A5A3A, 105, 0.1)
rnd = random.Random(105)
for _ in range(40):
    s.put(rnd.randrange(16), rnd.randrange(16), rnd.choice((0xA0522D, 0x6B3A1E, 0x5A6A5A, 0xB06030)))
block("part_rust", s)
block("part_wood", planks(0x9C7040, 106))
block("part_wood_dark", planks(0x5A3A1E, 107))
block("part_wood_light", planks(0xC8A070, 108))
# glass (cutout): opaque frame-less pane with glints; the centre stays see-through
s = Sprite()
for y in range(16):
    for x in range(16):
        if x in (0, 15) or y in (0, 15):
            s.put(x, y, (200, 230, 240, 255))
for k in range(4):
    s.put(3 + k, 9 - k, (235, 250, 255, 255))
    s.put(5 + k, 12 - k, (220, 242, 250, 255))
block("part_glass", s)
s = Sprite()
for y in range(16):
    for x in range(16):
        s.put(x, y, 0x2A2A2A if (x // 2) % 2 else 0x1E1E1E)
block("part_rubber", s)
s = Sprite()
s.rect(0, 0, 15, 15, 0x10241A)
for y in (3, 6, 9, 12):
    for x in range(2, 14):
        if (x * 7 + y) % 5:
            s.put(x, y, 0x5AE08A)
block("part_screen", s)
s = brushed(0xE6E2DA, 109, 0.02)
rnd = random.Random(109)
x, y = 0, 3
for _ in range(24):
    s.put(x % 16, y % 16, 0xB8B2A8)
    x += 1
    y += rnd.choice((-1, 0, 1))
block("part_marble", s)
s = brushed(0x2E5A3A, 110, 0.03)
s.noise(0.05, 110)
block("part_felt", s)
for nm, col in (("part_bottle_green", 0x2E6A3A), ("part_bottle_amber", 0x8A4A1A)):
    s = Sprite()
    for y in range(16):
        for x in range(16):
            s.put(x, y, shade(col, 1.35 if x in (3, 4) else 0.8 if x > 11 else 1.0))
    block(nm, s)
s = Sprite()
s.rect(0, 0, 15, 15, 0xF2EEE4)
s.rect(0, 0, 15, 4, 0xC0392B)
s.rect(4, 8, 11, 11, 0xD4AF37)
block("part_pack", s)
s = Sprite()
s.rect(0, 0, 15, 15, 0x6A4A2A)
rnd = random.Random(111)
for _ in range(28):
    x, y = rnd.randrange(16), rnd.randrange(16)
    s.put(x, y, 0x8AC04A)
    s.put(x, y - 1, 0xB0E070)
block("part_sprouts", s)
s = stone_tex(0xE8ECEE, 112)
block("part_salt", s)
s = Sprite()
s.rect(0, 0, 15, 15, 0xD03A2A)
s.rect(1, 1, 14, 14, 0xFF6A4A)
s.rect(4, 4, 11, 11, 0xFFD0B0)
block("part_led_red", s)
s = Sprite()
s.rect(0, 0, 15, 15, 0x2A9A3A)
s.rect(1, 1, 14, 14, 0x5AE06A)
s.rect(4, 4, 11, 11, 0xC0FFC8)
block("part_led_green", s)
s = stone_tex(0xC8B8A0, 113)
for x in range(16):
    s.put(x, 0, 0xA89880)
block("part_ceramic", s)
s = Sprite()
s.rect(0, 0, 15, 15, 0x3A3A3E)
for y in range(1, 15, 3):
    s.rect(1, y, 14, y, 0x5A5A60)
block("part_vent", s)
for nm, col in (("part_water", 0x3A6ED8), ("part_liquid_amber", 0xC27A2E), ("part_liquid_green", 0x5AB06A)):
    s = Sprite()
    rnd = random.Random(len(nm) * 31)
    for y in range(16):
        for x in range(16):
            s.put(x, y, shade(col, 1.2 if y < 2 else 0.95 + 0.08 * rnd.random()))
    block(nm, s)
