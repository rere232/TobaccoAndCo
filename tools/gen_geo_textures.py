"""Textures of the animated (GeckoLib) consumable models.

Every family model made in Blockbench maps its faces onto the same 64x64 material atlas: 16 cells of 16x16,
one material each. Each item gets its own atlas (same layout, its own colours), plus a glow mask for the ember
and LED cells (GeckoLib AutoGlowingGeoLayer).

Usage: python tools/gen_geo_textures.py <resources dir>
"""
import random
import sys
from pathlib import Path

sys.path.insert(0, str(Path(__file__).parent))
import content as C  # noqa: E402
from PIL import Image  # noqa: E402
from sprites import mix, rgb, shade  # noqa: E402

OUT = Path(sys.argv[1]) / "assets" / "tobacco" / "textures" / "item" / "geo"

# material ids (cell index = row * 4 + column)
PAPER, TIP, EMBER, ASH, WRAPPER, BAND, TIN, LID, LABEL, PLASTIC, LED, GLASS, LIQUID, WOOD, DARK, POUCH = range(16)
GLOWING = (EMBER, LED)

DEFAULT = {
    PAPER: (0xFBF8F0, "paper"), TIP: (0xD9A35B, "speckle"), EMBER: (0xFF6A1A, "ember"), ASH: (0x9A9A9A, "speckle"),
    WRAPPER: (0x7A4A24, "leaf"), BAND: (0xC0392B, "band"), TIN: (0xB8BEC4, "metal"), LID: (0xD0D6DC, "metal"),
    LABEL: (0xE8E0C8, "label"), PLASTIC: (0x2A2A30, "plain"), LED: (0x6AD0FF, "ember"), GLASS: (0xB8E0EA, "glass"),
    LIQUID: (0xC27A2E, "liquid"), WOOD: (0x7A4A24, "wood"), DARK: (0x2A2420, "plain"), POUCH: (0xF4F0E8, "fabric"),
}


def cell(img, mat, color, pattern, seed):
    rnd = random.Random(seed)
    ox, oy = (mat % 4) * 16, (mat // 4) * 16
    base = rgb(color)
    for y in range(16):
        for x in range(16):
            c = base
            if pattern == "paper":
                c = shade(base, 0.96 + 0.06 * rnd.random()) if (x + y) % 5 else shade(base, 0.93)
            elif pattern == "speckle":
                c = shade(base, 0.85 + 0.3 * rnd.random())
            elif pattern == "ember":
                c = mix(base, 0xFFE08A, rnd.random() * 0.5) if rnd.random() < 0.6 else shade(base, 0.7)
            elif pattern == "leaf":
                c = shade(base, 0.85 + 0.25 * rnd.random())
                if y % 4 == 0:
                    c = shade(base, 0.75)
            elif pattern == "band":
                c = rgb(0xD4AF37) if 6 <= y <= 9 else base
            elif pattern == "metal":
                c = shade(base, 1.15 if y < 3 else 0.9 if y > 12 else 1.0)
            elif pattern == "label":
                c = base if 3 <= y <= 12 else shade(base, 0.8)
            elif pattern == "glass":
                c = rgb(base, 150 if (x + y) % 7 else 210)
            elif pattern == "liquid":
                c = shade(base, 1.1 if y < 2 else 0.95 + 0.08 * rnd.random())
            elif pattern == "wood":
                c = shade(base, 0.88 + 0.2 * rnd.random())
                if x % 5 == 0:
                    c = shade(base, 0.7)
            elif pattern == "fabric":
                c = shade(base, 0.92 if (x // 2 + y // 2) % 2 else 1.0)
            img.putpixel((ox + x, oy + y), c)


def atlas(name, overrides=None, seed=1):
    mats = dict(DEFAULT)
    for k, v in (overrides or {}).items():
        mats[k] = v if isinstance(v, tuple) else (v, mats[k][1])
    img = Image.new("RGBA", (64, 64), (0, 0, 0, 0))
    glow = Image.new("RGBA", (64, 64), (0, 0, 0, 0))
    for m, (color, pattern) in mats.items():
        cell(img, m, color, pattern, seed * 31 + m)
    for m in GLOWING:
        ox, oy = (m % 4) * 16, (m // 4) * 16
        for y in range(16):
            for x in range(16):
                glow.putpixel((ox + x, oy + y), img.getpixel((ox + x, oy + y)))
    OUT.mkdir(parents=True, exist_ok=True)
    img.save(OUT / f"{name}.png")
    glow.save(OUT / f"{name}_glowmask.png")


# ---------------------------------------------------------------- tobacco products
atlas("rolled_cigarette")
atlas("bidi", {PAPER: (0x8A6A3A, "leaf"), TIP: 0x6A4A24, BAND: (0xD94A3A, "plain")})
atlas("unfiltered_cigarette", {TIP: (0xF3EEE2, "paper")})
atlas("factory_cigarette", {TIP: 0xE09A3A})
atlas("menthol_cigarette", {TIP: (0xE8F0E8, "paper"), BAND: (0x3AB86A, "plain")})
atlas("slim_cigarette", {TIP: (0xF0E0D0, "paper")})
atlas("crimson_cigarette", {PAPER: (0x9E2A2A, "paper"), TIP: 0x3A1A1A, EMBER: 0xFFB040})
atlas("cigarillo", {WRAPPER: 0x6A4024})
atlas("classic_cigar")
atlas("luxury_cigar", {WRAPPER: 0x5A3418, BAND: 0xD4AF37})
atlas("vintage_cigar", {WRAPPER: 0x4A2A14, BAND: 0xF2D060})
atlas("chorus_cigar", {WRAPPER: 0x6E4A7A, BAND: 0xE8D0F0, EMBER: 0xD07AFF})
atlas("gold_banded_cigar", {BAND: 0xF5D040})
atlas("wooden_pipe", {WOOD: 0x5A3418})
atlas("bamboo_pipe", {WOOD: 0xC8B060})
atlas("meerschaum_pipe", {WOOD: (0xEFE8D6, "speckle")})
atlas("loose_snus", {TIN: 0x3A5A8A, LID: 0x4A6A9A, POUCH: (0x5A3A22, "speckle")})
atlas("portion_snus", {TIN: 0x2A2A2A, LID: 0x3A3A3A})
atlas("nicopod_4mg", {TIN: 0xE8E8E8, LID: 0x6AC06A})
atlas("nicopod_8mg", {TIN: 0xE8E8E8, LID: 0xE8A03A})
atlas("nicopod_16mg", {TIN: 0xE8E8E8, LID: 0xD93A3A})
atlas("snuff", {TIN: 0x8A5A2A, LID: 0xA07040, POUCH: (0x6A4424, "speckle")})
atlas("menthol_snuff", {TIN: 0x2A8A5A, LID: 0x3AA06A, POUCH: (0x8A7A5A, "speckle")})
atlas("chewing_tobacco", {POUCH: (0xC8B080, "fabric"), WRAPPER: 0x5A3418})
atlas("e_cigarette", {PLASTIC: 0x3A3A44, TIN: 0x8A9096, LED: 0x6AD0FF})
atlas("disposable_puff", {PLASTIC: 0xE84A8A, TIN: 0x4AD0E8, LED: 0xFF80C0})
atlas("nicotine_patch", {POUCH: (0xE8C8A0, "fabric"), LABEL: 0xF4F4F4})
atlas("nicotine_gum", {GLASS: (0xDDE6EA, "glass"), LABEL: 0x3A8AD0, POUCH: (0xF4F4F4, "plain")})

# ---------------------------------------------------------------- drinks: one atlas per drink, shared by the 4 vessels
for d, info in C.DRINKS.items():
    color = info[3]
    over = {LIQUID: color, GLASS: (0x9AC8B0, "glass") if info[5] in ("wine", "beer", "fermented") else (0xC8E4EC, "glass")}
    if info[5] == "beer":
        over[LABEL] = 0xF8F4E8  # foam
    atlas(d, over)

print("geo textures written to", OUT)
