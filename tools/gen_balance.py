"""Product balance (sections 2 and 12): data/tobacco/smokables/*.json and data/tobacco/drinks/*.json.

Values are the quality-C values of the spec. Usage: python tools/gen_balance.py <resources dir>
"""
import json
import sys
from pathlib import Path

sys.path.insert(0, str(Path(__file__).parent))
import content as C  # noqa: E402

RES = Path(sys.argv[1])
D = RES / "data" / "tobacco"


def eff(effect, seconds, amp=0):
    if ":" not in effect:
        effect = ("tobacco:" if effect in C.MOD_EFFECTS else "minecraft:") + effect
    return {"effect": effect, "duration": seconds, "amplifier": amp}


def write(folder, item, **kw):
    obj = {"item": f"tobacco:{item}"}
    obj.update({k: v for k, v in kw.items() if v not in (None, [], False, 0) or k in ("nicotine",)})
    path = D / folder / f"{item}.json"
    path.parent.mkdir(parents=True, exist_ok=True)
    path.write_text(json.dumps(obj, indent=2) + "\n", encoding="utf-8")


def smoke(item, family, nicotine, harm, effects, smoked=True, flags=(), relief=0, clean_aid=False):
    write("smokables", item, family=family, nicotine=nicotine, harm=harm, smoked=smoked, effects=effects,
          relief=relief, clean_aid=clean_aid, flags=list(flags))


# ---------------------------------------------------------------- tobacco (section 2 table)
smoke("rolled_cigarette", "cigarette", 8, 2, [eff("haste", 60)])
smoke("bidi", "cigarette", 7, 3, [eff("speed", 40)])
smoke("unfiltered_cigarette", "cigarette", 14, 4, [eff("haste", 60, 1)])
smoke("factory_cigarette", "cigarette", 10, 2, [eff("haste", 90), eff("speed", 90)])
smoke("menthol_cigarette", "cigarette", 10, 2, [eff("haste", 90), eff("water_breathing", 15)])
smoke("slim_cigarette", "cigarette", 6, 1, [eff("haste", 45)])
smoke("crimson_cigarette", "cigarette", 16, 5, [eff("fire_resistance", 60), eff("haste", 60, 1)], flags=["ignite"])
smoke("cigarillo", "cigar", 12, 3, [eff("strength", 120)], flags=["cigar"])
smoke("classic_cigar", "cigar", 15, 3, [eff("resistance", 300), eff("concentration", 300)], flags=["cigar"])
smoke("luxury_cigar", "cigar", 18, 3, [eff("resistance", 480), eff("concentration", 480, 1), eff("luck", 480)], flags=["cigar"])
smoke("vintage_cigar", "cigar", 18, 2, [eff("resistance", 600), eff("concentration", 600, 1), eff("luck", 600), eff("regeneration", 600)], flags=["cigar"])
smoke("chorus_cigar", "cigar", 15, 3, [eff("slow_falling", 240), eff("concentration", 240, 1)], flags=["cigar"])
smoke("bamboo_pipe", "pipe", 10, 2, [eff("calm", 180)])
smoke("wooden_pipe", "pipe", 10, 2, [eff("calm", 240), eff("concentration", 240)])
smoke("meerschaum_pipe", "pipe", 10, 1, [eff("calm", 300, 1), eff("concentration", 300)])
# flavoured pipe tobacco: bonus on top of the pipe
smoke("honey_pipe_tobacco", "pipe", 0, 0, [eff("regeneration", 10)])
smoke("berry_pipe_tobacco", "pipe", 0, 0, [eff("saturation", 2)])
smoke("cocoa_pipe_tobacco", "pipe", 0, 0, [eff("haste", 60)])
smoke("apple_pipe_tobacco", "pipe", 0, 0, [eff("absorption", 60)])
# hookah: one puff
smoke("apple_molasses", "hookah", 6, 1, [eff("regeneration", 10)])
smoke("mint_molasses", "hookah", 6, 1, [eff("clarity", 30)])
smoke("watermelon_molasses", "hookah", 6, 1, [eff("saturation", 2)])
smoke("glow_berry_molasses", "hookah", 6, 1, [eff("night_vision", 120)])
smoke("chorus_molasses", "hookah", 6, 1, [eff("slow_falling", 60)])
smoke("loose_snus", "snus", 10, 0, [eff("haste", 120)], smoked=False, flags=["bad_breath", "water_ok"])
smoke("portion_snus", "snus", 12, 0, [eff("haste", 180), eff("concentration", 180)], smoked=False, flags=["bad_breath", "water_ok"])
smoke("nicopod_4mg", "pouch", 6, 0, [eff("concentration", 120)], smoked=False, flags=["bad_breath", "water_ok"], relief=300, clean_aid=True)
smoke("nicopod_8mg", "pouch", 12, 0, [eff("concentration", 180, 1)], smoked=False, flags=["bad_breath", "water_ok"])
smoke("nicopod_16mg", "pouch", 20, 0, [eff("concentration", 240, 2)], smoked=False, flags=["bad_breath", "water_ok"])
smoke("snuff", "snuff", 6, 0, [eff("clarity", 30)], smoked=False, flags=["sneeze"])
smoke("menthol_snuff", "snuff", 6, 0, [eff("clarity", 60), eff("warmth", 60)], smoked=False, flags=["sneeze"])
smoke("chewing_tobacco", "chew", 10, 0, [eff("strength", 90)], smoked=False, flags=["spit", "bad_breath"])
smoke("e_cigarette", "vape", 4, 0.5, [eff("haste", 20)])
smoke("disposable_puff", "vape", 4, 0.5, [eff("haste", 20)])
smoke("nicotine_patch", "quit_aid", 2, 0, [], smoked=False, relief=1200, clean_aid=True)
smoke("nicotine_gum", "quit_aid", 5, 0, [], smoked=False, relief=300, clean_aid=True)

# ---------------------------------------------------------------- drinks (section 12 table)
DRINK_EFFECTS = {
    "mead": [eff("regeneration", 60)], "cider": [eff("speed", 90)], "berry_wine": [eff("saturation", 2)],
    "blonde_beer": [eff("strength", 120)], "wheat_beer": [eff("strength", 120), eff("saturation", 2)],
    "amber_beer": [eff("strength", 120), eff("warmth", 120)], "stout": [eff("strength", 120), eff("resistance", 120)],
    "ipa": [eff("strength", 90, 1)], "nether_beer": [eff("fire_resistance", 180), eff("strength", 180)],
    "red_wine": [eff("regeneration", 180), eff("conviviality", 180)], "white_wine": [eff("regeneration", 180), eff("water_breathing", 180)],
    "rose_wine": [eff("regeneration", 120), eff("speed", 120)], "sparkling_wine": [eff("conviviality", 180, 1), eff("jump_boost", 180)],
    "mulled_wine": [eff("warmth", 180, 1), eff("regeneration", 180)],
    "grand_cru": [eff("regeneration", 360, 1), eff("conviviality", 360, 1), eff("luck", 360)],
    "sake": [eff("concentration", 120), eff("clarity", 120)],
    "vodka": [eff("warmth", 60, 1), eff("courage", 60)], "whisky": [eff("courage", 120), eff("resistance", 120)],
    "single_malt": [eff("courage", 240, 1), eff("resistance", 240), eff("concentration", 240)],
    "white_rum": [eff("speed", 60, 1)], "aged_rum": [eff("speed", 180), eff("dolphins_grace", 180)],
    "gin": [eff("clarity", 90), eff("night_vision", 90)], "tequila": [eff("courage", 60), eff("haste", 60)],
    "kirsch": [eff("regeneration", 60), eff("luck", 60)], "apple_brandy": [eff("warmth", 60), eff("regeneration", 60)],
    "marc_brandy": [eff("courage", 60)],
    "absinthe": [eff("concentration", 120, 1), eff("night_vision", 120), eff("hallucination", 120)],
    "pastis": [eff("clarity", 120), eff("warmth", 120)], "fire_water": [eff("fire_resistance", 120), eff("strength", 120, 1)],
    "chorus_liqueur": [eff("slow_falling", 120), eff("concentration", 120)], "mint_liqueur": [eff("clarity", 60), eff("speed", 60)],
    "cocoa_cream": [eff("saturation", 2), eff("courage", 60)], "glow_berry_liqueur": [eff("night_vision", 180), eff("glow", 180)],
    "mojito": [eff("speed", 180), eff("clarity", 180), eff("conviviality", 180)], "gin_tonic": [eff("night_vision", 180), eff("concentration", 180)],
    "grog": [eff("warmth", 180, 1), eff("regeneration", 180)], "sailors_coffee": [eff("haste", 120), eff("courage", 120)],
    "rotgut": [eff("poison", 30), eff("blindness", 30)],
    "alcohol_free_beer": [eff("strength", 30)], "red_grape_juice": [], "white_grape_juice": [], "apple_juice": [], "cherry_juice": [],
    "sparkling_water": [], "mint_tea": [],
}
for d, (en, fr, de, color, points, family) in C.DRINKS.items():
    flags = []
    if family in ("spirit", "brandy"):
        flags.append("spirit")
    if family == "wine" or d == "berry_wine":
        flags.append("wine")
    if family == "cocktail":
        flags.append("cocktail")
    if d in ("whisky", "single_malt", "white_rum", "aged_rum"):
        flags.append("whisky_or_rum")
    if d == "absinthe":
        flags.append("hallucinate")
    if d == "fire_water":
        flags.append("fire_water")
    if d == "rotgut":
        flags.append("rotgut")
    relief = {"mint_tea": 120, "alcohol_free_beer": 120}.get(d, 60 if family == "soft" else 0)
    write("drinks", d, family=family, alcohol=points, effects=DRINK_EFFECTS[d], relief=relief,
          clean_aid=family == "soft", flags=flags, nicotine=0)

print("balance written")
