"""Every recipe: crafting, smelting, workstations (tobacco:station) and machines (tobacco:processing).

Usage: python tools/gen_recipes.py <resources dir>
build() is also used by gen_progression.py to unlock crafting recipes per tier.
"""
import json
import sys
from pathlib import Path

NS = "tobacco"
DAY = 24000


# ---------------------------------------------------------------- ingredient helpers
def i(x, count=None):
    d = {"item": x if ":" in x else f"{NS}:{x}"}
    if count:
        d["count"] = count
    return d


def tg(x, count=None):
    d = {"tag": x}
    if count:
        d["count"] = count
    return d


def comp(item, components, count=None):
    d = {"type": "neoforge:components", "items": item if ":" in item else f"{NS}:{item}", "components": components}
    if count:
        d["count"] = count
    return d


def variety(item, v, count=None):
    return comp(item, {f"{NS}:variety": v}, count)


def target(item, drink, count=None):
    return comp(item, {f"{NS}:target": f"{NS}:{drink}"}, count)


WATER_BOTTLE = {"type": "neoforge:components", "items": "minecraft:potion", "components": {"minecraft:potion_contents": {"potion": "minecraft:water"}}}


def res(x, count=1, components=None):
    d = {"id": x if ":" in x else f"{NS}:{x}", "count": count}
    if components:
        d["components"] = components
    return d


def with_target(item, drink, count=1):
    return res(item, count, {f"{NS}:target": f"{NS}:{drink}"})


RECIPES = []  # (id, json, tier)


def add(rid, obj, tier=None):
    RECIPES.append((rid, obj, tier))


def shaped(rid, pattern, key, result, count=1, tier=None, category="misc"):
    add(rid, {"type": "minecraft:crafting_shaped", "category": category, "pattern": pattern,
              "key": {k: (v if isinstance(v, dict) else (tg(v[1:]) if v.startswith("#") else i(v))) for k, v in key.items()},
              "result": res(result, count)}, tier)


def shapeless(rid, ingredients, result, count=1, tier=None, category="misc"):
    ings = [x if isinstance(x, dict) else (tg(x[1:]) if x.startswith("#") else i(x)) for x in ingredients]
    add(rid, {"type": "minecraft:crafting_shapeless", "category": category, "ingredients": ings, "result": res(result, count)}, tier)


def smelt(rid, ingredient, result, xp=0.1, time=200):
    for kind, t in (("smelting", time), ("smoking", time // 2), ("campfire_cooking", time * 3)):
        add(f"{rid}_{kind}", {"type": f"minecraft:{kind}", "category": "food", "ingredient": i(ingredient), "result": res(result),
                              "experience": xp, "cookingtime": t})


def station(rid, st, inputs, result, tools=(), filter_ok=False, copy=True):
    add(f"{st}/{rid}", {"type": f"{NS}:station", "station": st, "inputs": inputs, "tools": list(tools), "result": result,
                        "accepts_filter": filter_ok, "copy_components": copy})


def process(rid, machines, inputs, outputs, time, water=0, copy=False, quality=0, from_target=False):
    machines = machines if isinstance(machines, list) else [machines]
    outs = [o if "item" in o else {"item": o} for o in outputs]
    obj = {"type": f"{NS}:processing", "machine": machines if len(machines) > 1 else machines[0], "inputs": inputs,
           "outputs": outs, "time": time}
    if water:
        obj["water"] = water
    if copy:
        obj["copy_components"] = True
    if quality:
        obj["quality_bonus"] = quality
    if from_target:
        obj["result_from_target"] = True
    add(f"{machines[0]}/{rid}", obj)


def chance(item_json, c):
    return {"item": item_json, "chance": c}


# ================================================================ crafting: accessories & ingredients (T1)
shapeless("rolling_paper", ["minecraft:paper"], "rolling_paper", 4, "T1")
shapeless("filter_from_wool", ["minecraft:white_wool"], "filter", 8, "T1")
shapeless("filter_from_charcoal", ["minecraft:charcoal", "minecraft:paper"], "filter", 4, "T1")
shapeless("matches", ["minecraft:stick", "#minecraft:coals"], "matches", 4, "T1")
shapeless("lighter", ["minecraft:iron_ingot", "minecraft:flint", "minecraft:copper_ingot"], "lighter", 1, "T1", "tools")
shaped("drying_rack", ["WWW", "SSS", "S S"], {"W": "minecraft:string", "S": "minecraft:stick"}, "drying_rack", tier="T1")
shaped("rolling_table", ["PP", "##", "##"], {"P": "minecraft:paper", "#": "#minecraft:planks"}, "rolling_table", tier="T1")
shaped("mortar", [" S", "C ", "CC"], {"S": "minecraft:stick", "C": "minecraft:cobblestone"}, "mortar", tier="T1")
shaped("ashtray", ["B B", "BBB"], {"B": "minecraft:brick"}, "ashtray", tier="T1")
shaped("magnifier", [" G", "S "], {"G": "minecraft:glass_pane", "S": "minecraft:stick"}, "magnifier", tier="T1", category="tools")
shapeless("quest_book", ["minecraft:book", "#c:seeds"], "quest_book", 1, category="misc")
shapeless("menthol_snuff", ["snuff", "mint"], "menthol_snuff", 1, "T1")
shapeless("mint_tea", [WATER_BOTTLE, "mint"], "mint_tea", 1, "T1")
shaped("trellis", ["S S", "TST", "S S"], {"S": "minecraft:stick", "T": "minecraft:string"}, "trellis", 2, "A1")
shapeless("empty_puff_recycling", ["empty_puff"], "minecraft:copper_ingot", 1)
shapeless("hookah_charcoal", ["minecraft:charcoal", "minecraft:charcoal"], "hookah_charcoal", 2, "T3")
shapeless("glycerin", ["#minecraft:candles", "minecraft:slime_ball"], "glycerin", 2, "T4")
shapeless("cellulose", ["minecraft:paper", "minecraft:bone_meal"], "cellulose", 2, "T3")

# ---------------------------------------------------------------- T2 craftsmanship
shaped("fermentation_barrel", ["I", "B", "I"], {"I": "minecraft:iron_ingot", "B": "minecraft:barrel"}, "fermentation_barrel", tier="T2")
shaped("drying_shed", ["LLL", "S S", "LSL"], {"L": "#minecraft:logs", "S": "drying_rack"}, "drying_shed", tier="T2")
shaped("chopper", ["IXI", "###"], {"I": "minecraft:iron_ingot", "X": "minecraft:shears", "#": "#minecraft:planks"}, "chopper", tier="T2")
shaped("cigar_table", ["LP", "##", "##"], {"L": "minecraft:leather", "P": "minecraft:paper", "#": "#minecraft:planks"}, "cigar_table", tier="T2")
shaped("pipe_workshop", ["FI", "##", "##"], {"F": "minecraft:flint", "I": "minecraft:iron_ingot", "#": "#minecraft:planks"}, "pipe_workshop", tier="T2")
shaped("cigar_mold", ["###", "S S"], {"#": "#minecraft:planks", "S": "minecraft:stick"}, "cigar_mold", tier="T2", category="tools")
shaped("cigar_cutter", ["I I", " N "], {"I": "minecraft:iron_ingot", "N": "minecraft:iron_nugget"}, "cigar_cutter", tier="T2", category="tools")
shaped("cigarette_holder", ["  N", " S ", "B  "], {"N": "minecraft:gold_nugget", "S": "minecraft:stick", "B": "minecraft:black_dye"}, "cigarette_holder", tier="T2")
shaped("cigarette_case", ["NNN", "N N", "NNN"], {"N": "minecraft:iron_nugget"}, "cigarette_case", tier="T2")
shaped("cigar_case", ["L", "P", "L"], {"L": "minecraft:leather", "P": "#minecraft:planks"}, "cigar_case", tier="T2")
shaped("snuff_box", ["GIG"], {"G": "minecraft:gold_nugget", "I": "minecraft:iron_ingot"}, "snuff_box", tier="T2")
shaped("snus_box", ["NPN"], {"N": "minecraft:iron_nugget", "P": "minecraft:paper"}, "snus_box", tier="T2")
shaped("smoker", [" I ", "LCL"], {"I": "minecraft:iron_ingot", "L": "minecraft:leather", "C": "minecraft:coal"}, "smoker", tier="T2", category="tools")
shaped("tobacconist_counter", ["PPP", "#C#", "###"], {"P": "minecraft:paper", "#": "#minecraft:planks", "C": "minecraft:chest"}, "tobacconist_counter", tier="T2")
shaped("no_smoking_sign", ["RIR", " S "], {"R": "minecraft:red_dye", "I": "minecraft:iron_ingot", "S": "minecraft:stick"}, "no_smoking_sign", tier="T2")

# ---------------------------------------------------------------- T3 manufacturing (plans kept as a crafting remainder)
PLANS = "manufacturing_plans"
shaped("combustion_generator", ["ICI", "IFI", "IRI"], {"I": "minecraft:iron_ingot", "C": "minecraft:copper_ingot", "F": "minecraft:furnace", "R": "minecraft:redstone"},
       "combustion_generator", tier="T3")
shaped("battery", ["CRC", "CBC", "CRC"], {"C": "minecraft:copper_ingot", "R": "minecraft:redstone", "B": "minecraft:redstone_block"}, "battery", tier="T3")
shaped("copper_cable", ["CCC"], {"C": "minecraft:copper_ingot"}, "copper_cable", 8, "T3")
shaped("snus_press", ["IPI", "IXI", "IRI"], {"I": "minecraft:iron_ingot", "P": PLANS, "X": "minecraft:piston", "R": "minecraft:redstone"}, "snus_press", tier="T3")
shaped("flavor_infuser", ["IPI", "GBG", "IRI"], {"I": "minecraft:iron_ingot", "P": PLANS, "G": "minecraft:glass", "B": "minecraft:brewing_stand", "R": "minecraft:redstone"},
       "flavor_infuser", tier="T3")
shaped("cigarette_machine", ["IPI", "XRX", "III"], {"I": "minecraft:iron_ingot", "P": PLANS, "X": "minecraft:piston", "R": "minecraft:redstone"}, "cigarette_machine", tier="T3")
shaped("packager", ["IPI", "XCX", "IRI"], {"I": "minecraft:iron_ingot", "P": PLANS, "X": "minecraft:piston", "C": "minecraft:paper", "R": "minecraft:redstone"}, "packager", tier="T3")
shaped("hookah", [" B ", "CGC", " G "], {"B": "minecraft:bowl", "C": "minecraft:copper_ingot", "G": "minecraft:glass"}, "hookah", tier="T3")
shaped("humidor", ["DDD", "GSG", "DDD"], {"D": "minecraft:dark_oak_planks", "G": "minecraft:glass", "S": "minecraft:sponge"}, "humidor", tier="T3")
shaped("speed_module", ["RGR", "GSG", "RGR"], {"R": "minecraft:redstone", "G": "minecraft:gold_ingot", "S": "minecraft:sugar"}, "speed_module", tier="T3")
shaped("efficiency_module", ["RGR", "GLG", "RGR"], {"R": "minecraft:redstone", "G": "minecraft:gold_ingot", "L": "minecraft:lapis_lazuli"}, "efficiency_module", tier="T3")
shaped("salt_pan", ["S S", "SSS"], {"S": "minecraft:stone_slab"}, "salt_pan", tier="T1")

# ---------------------------------------------------------------- T4 laboratory
shaped("extraction_still", ["CPC", "GBG", "CRC"], {"C": "minecraft:copper_ingot", "P": PLANS, "G": "minecraft:glass", "B": "minecraft:cauldron", "R": "minecraft:redstone"},
       "extraction_still", tier="T4")
shaped("filler", ["IPI", "HRH", "III"], {"I": "minecraft:iron_ingot", "P": PLANS, "H": "minecraft:hopper", "R": "minecraft:redstone"}, "filler", tier="T4")
shaped("electronics_bench", ["CRC", "III", "I I"], {"C": "minecraft:copper_ingot", "R": "minecraft:redstone", "I": "minecraft:iron_ingot"}, "electronics_bench", tier="T4")
shaped("vending_machine", ["IGI", "ERE", "III"], {"I": "minecraft:iron_ingot", "G": "minecraft:glass", "E": "minecraft:emerald", "R": "minecraft:redstone"},
       "vending_machine", tier="T4")
shaped("liquid_tank", ["IGI", "G G", "IGI"], {"I": "minecraft:iron_ingot", "G": "minecraft:glass"}, "liquid_tank", tier="A4")

# ---------------------------------------------------------------- alcohol machines & containers
shaped("screw_press", ["SLS", "# #", "###"], {"S": "minecraft:stick", "L": "#minecraft:logs", "#": "#minecraft:planks"}, "screw_press", tier="A1")
shaped("wooden_vat", ["# #", "#I#", "###"], {"#": "#minecraft:planks", "I": "minecraft:iron_ingot"}, "wooden_vat", tier="A1")
shaped("keg", ["I#I", "# #", "I#I"], {"I": "minecraft:iron_nugget", "#": "#minecraft:planks"}, "keg", tier="A1")
shaped("mug", ["# #", "#N#", "## "], {"#": "#minecraft:planks", "N": "minecraft:iron_nugget"}, "mug", 2, "A1")
shaped("wine_glass", ["G G", " G ", " G "], {"G": "minecraft:glass_pane"}, "wine_glass", 2, "A2")
shaped("shot_glass", ["G G", "GGG"], {"G": "minecraft:glass_pane"}, "shot_glass", 4, "A3")
shaped("canteen", [" S ", "L L", " L "], {"S": "minecraft:string", "L": "minecraft:leather"}, "canteen", tier="A1")
shaped("germinator", ["# #", "#D#", "###"], {"#": "#minecraft:planks", "D": "minecraft:dirt"}, "germinator", tier="A2")
shaped("brew_kettle", ["C C", "CKC", "CCC"], {"C": "minecraft:copper_ingot", "K": "minecraft:cauldron"}, "brew_kettle", tier="A2")
for wood, planks in (("oak", "minecraft:oak_planks"), ("dark_oak", "minecraft:dark_oak_planks"), ("cherry", "minecraft:cherry_planks"),
                     ("birch", "minecraft:birch_planks")):
    shaped(f"{wood}_aging_barrel", ["#S#", "# #", "#S#"], {"#": planks, "S": "minecraft:iron_nugget"}, f"{wood}_aging_barrel", tier="A2")
shaped("nether_aging_barrel", ["#S#", "# #", "#S#"], {"#": "#minecraft:crimson_stems", "S": "minecraft:iron_nugget"}, "nether_aging_barrel", tier="A5")
shaped("pot_still", [" C ", "C C", "CKC"], {"C": "minecraft:copper_ingot", "K": "minecraft:cauldron"}, "pot_still", tier="A2")
shaped("bar_counter", ["BBB", "###", "###"], {"B": "minecraft:glass_bottle", "#": "#minecraft:planks"}, "bar_counter", tier="A3")
shaped("shaker", ["I", "I", "N"], {"I": "minecraft:iron_ingot", "N": "minecraft:iron_nugget"}, "shaker", tier="A3", category="tools")
shaped("hydraulic_press", ["IXI", "IRI", "III"], {"I": "minecraft:iron_ingot", "X": "minecraft:piston", "R": "minecraft:redstone"}, "hydraulic_press", tier="A3")
shaped("steel_vat", ["I I", "IRI", "III"], {"I": "minecraft:iron_ingot", "R": "minecraft:redstone"}, "steel_vat", tier="A3")
shaped("distillation_column", ["CGC", "CRC", "CIC"], {"C": "minecraft:copper_ingot", "G": "minecraft:glass", "R": "minecraft:redstone", "I": "minecraft:iron_ingot"},
       "distillation_column", tier="A3")
shaped("bottler", ["IGI", "XRX", "III"], {"I": "minecraft:iron_ingot", "G": "minecraft:glass_bottle", "X": "minecraft:piston", "R": "minecraft:redstone"}, "bottler", tier="A3")
shaped("beer_tap", ["CBC", "IRI", "III"], {"C": "minecraft:copper_ingot", "B": "minecraft:bucket", "I": "minecraft:iron_ingot", "R": "minecraft:redstone"}, "beer_tap", tier="A3")
shaped("wine_cellar", ["DGD", "DRD", "DDD"], {"D": "minecraft:dark_oak_planks", "G": "minecraft:glass", "R": "minecraft:redstone"}, "wine_cellar", tier="A3")
smelt("roasted_malt", "malt", "roasted_malt")

# ================================================================ workstations
TOOLS_MOLD = [i("cigar_mold")]
station("rolled_cigarette_from_leaf", "rolling_table", [i("dried_tobacco_leaf"), i("rolling_paper")], res("rolled_cigarette", 2), filter_ok=True)
station("rolled_cigarette", "rolling_table", [i("chopped_tobacco"), i("rolling_paper")], res("rolled_cigarette", 3), filter_ok=True)
station("bidi", "rolling_table", [i("dried_tobacco_leaf"), i("minecraft:jungle_leaves"), i("minecraft:string")], res("bidi", 3))
station("unfiltered_cigarette", "rolling_table", [variety("chopped_tobacco", "burley"), i("rolling_paper")], res("unfiltered_cigarette", 3))
station("crimson_cigarette", "rolling_table", [variety("chopped_tobacco", "crimson"), i("rolling_paper")], res("crimson_cigarette", 2), filter_ok=True)
station("chewing_tobacco", "rolling_table", [i("dried_tobacco_leaf", 2), i("minecraft:sugar")], res("chewing_tobacco", 3))
station("cigarillo", "cigar_table", [i("fermented_tobacco_leaf", 2), i("dried_tobacco_leaf")], res("cigarillo", 2), TOOLS_MOLD)
station("classic_cigar", "cigar_table", [variety("fermented_tobacco_leaf", "criollo", 3), i("dried_tobacco_leaf")], res("classic_cigar"), TOOLS_MOLD)
for q in ("a", "s"):
    station(f"unaged_cigar_{q}", "cigar_table", [comp("fermented_tobacco_leaf", {f"{NS}:variety": "criollo", f"{NS}:quality": q}, 3),
                                                 variety("fermented_tobacco_leaf", "criollo"), i("minecraft:gold_nugget")], res("unaged_cigar"), TOOLS_MOLD)
station("chorus_cigar", "cigar_table", [variety("fermented_tobacco_leaf", "chorus", 3), i("dried_tobacco_leaf")], res("chorus_cigar"), TOOLS_MOLD)
station("gold_banded_cigar", "cigar_table", [i("classic_cigar"), i("minecraft:gold_ingot")], res("gold_banded_cigar"))
station("bamboo_pipe", "pipe_workshop", [i("minecraft:bamboo", 3), i("minecraft:stick")], res("bamboo_pipe"))
station("wooden_pipe", "pipe_workshop", [tg("minecraft:logs"), i("minecraft:stick", 2)], res("wooden_pipe"))
station("meerschaum_pipe", "pipe_workshop", [i("minecraft:quartz", 3), i("minecraft:bone"), i("minecraft:stick")], res("meerschaum_pipe"))
station("cork", "pipe_workshop", [tg("minecraft:planks")], res("cork", 4), [i("minecraft:shears")])
station("e_cigarette", "electronics_bench", [i("minecraft:copper_ingot", 2), i("minecraft:redstone"), i("minecraft:iron_ingot"), i("minecraft:glass_pane")],
        res("e_cigarette"), copy=False)
station("vape_charger", "electronics_bench", [i("minecraft:iron_ingot", 2), i("minecraft:redstone", 2), i("minecraft:copper_ingot")], res("vape_charger"), copy=False)
SHAKER = [i("shaker")]
BAR = {
    "pastis": [i("vodka"), i("anise"), i("minecraft:sugar")],
    "chorus_liqueur": [i("vodka"), i("minecraft:chorus_fruit"), i("minecraft:sugar")],
    "mint_liqueur": [i("vodka"), i("mint"), i("minecraft:sugar")],
    "cocoa_cream": [i("vodka"), i("minecraft:cocoa_beans"), i("minecraft:sugar"), i("minecraft:milk_bucket")],
    "glow_berry_liqueur": [i("vodka"), i("minecraft:glow_berries"), i("minecraft:sugar")],
    "mojito": [i("white_rum"), i("mint"), i("minecraft:sugar"), i("sparkling_water")],
    "gin_tonic": [i("gin"), i("sparkling_water")],
    "grog": [i("aged_rum"), i("minecraft:honey_bottle"), WATER_BOTTLE],
    "sailors_coffee": [i("apple_brandy"), i("minecraft:cocoa_beans"), i("minecraft:sugar")],
}
for drink, inputs in BAR.items():
    station(drink, "bar_counter", inputs, res(drink), SHAKER)
station("grog_white_rum", "bar_counter", [i("white_rum"), i("minecraft:honey_bottle"), WATER_BOTTLE], res("grog"), SHAKER)

# ================================================================ machines: tobacco
process("dried_leaves", "drying_shed", [i("green_tobacco_leaf", 8)], [res("dried_tobacco_leaf", 8)], 3000, copy=True)
process("malt", "drying_shed", [i("sprouted_barley", 8)], [res("malt", 8)], 3000)
process("snuff", "mortar", [i("dried_tobacco_leaf")], [res("snuff", 2)], 100, copy=True)
process("tobacco_powder", "mortar", [i("fermented_tobacco_leaf")], [res("tobacco_powder", 2)], 100, copy=True)
process("fermented_leaves", "fermentation_barrel", [i("dried_tobacco_leaf", 16)], [res("fermented_tobacco_leaf", 16)], 3 * DAY, copy=True)
process("chopped_tobacco", "chopper", [i("fermented_tobacco_leaf")], [res("chopped_tobacco", 2)], 100, copy=True)
process("loose_snus", "snus_press", [i("tobacco_powder", 2), i("salt")], [res("loose_snus", 4)], 200, water=250, copy=True)
process("portion_snus", "snus_press", [i("tobacco_powder", 2), i("salt"), i("cellulose")], [res("portion_snus", 4)], 240, water=250, copy=True)
for flav, ing in (("honey", "minecraft:honey_bottle"), ("berry", "minecraft:sweet_berries"), ("cocoa", "minecraft:cocoa_beans"), ("apple", "minecraft:apple")):
    process(f"{flav}_pipe_tobacco", "flavor_infuser", [i("chopped_tobacco", 2), i(ing)], [res(f"{flav}_pipe_tobacco", 2)], 200, copy=True)
process("molasses", "flavor_infuser", [i("minecraft:sugar_cane", 2), i("minecraft:honey_bottle")], [res("molasses", 2)], 200)
for flav, ing in (("apple", "minecraft:apple"), ("mint", f"{NS}:mint"), ("watermelon", "minecraft:melon_slice"),
                  ("glow_berry", "minecraft:glow_berries"), ("chorus", "minecraft:chorus_fruit")):
    process(f"{flav}_molasses", "flavor_infuser", [i("molasses"), i("chopped_tobacco"), i(ing)], [res(f"{flav}_molasses", 2)], 200)
process("e_liquid", "flavor_infuser", [i("nicotine_vial"), i("glycerin"), i("minecraft:sugar")], [res("e_liquid", 2)], 200)
process("factory_cigarettes", "cigarette_machine", [i("chopped_tobacco", 4), i("rolling_paper", 4), i("filter", 4)], [res("factory_cigarette", 20)], 200, copy=True)
process("menthol_cigarettes", "cigarette_machine", [i("chopped_tobacco", 4), i("rolling_paper", 4), i("filter", 4), i("mint")], [res("menthol_cigarette", 20)], 220, copy=True)
process("slim_cigarettes", "cigarette_machine", [i("chopped_tobacco", 2), i("rolling_paper", 4), i("filter", 4), i("minecraft:paper")], [res("slim_cigarette", 20)], 220, copy=True)
for cig, pack in (("factory_cigarette", "cigarette_pack"), ("menthol_cigarette", "menthol_cigarette_pack"), ("slim_cigarette", "slim_cigarette_pack")):
    process(pack, "packager", [i(cig, 20), i("minecraft:paper")], [res(pack)], 100, copy=True)
process("nicotine_vial", "extraction_still", [i("chopped_tobacco", 4), i("minecraft:glass_bottle")], [res("nicotine_vial")], 400, water=1000)
process("nicopod_4mg", "filler", [i("nicotine_vial"), i("cellulose", 2)], [res("nicopod_4mg", 8)], 200)
process("nicopod_8mg", "filler", [i("nicotine_vial", 2), i("cellulose", 2)], [res("nicopod_8mg", 8)], 200)
process("nicopod_16mg", "filler", [i("nicotine_vial", 4), i("cellulose", 2)], [res("nicopod_16mg", 8)], 200)
process("disposable_puff", "filler", [i("nicotine_vial"), i("glycerin"), i("minecraft:copper_ingot"), i("minecraft:redstone")], [res("disposable_puff")], 200)
process("nicotine_patch", "filler", [i("nicotine_vial"), i("cellulose"), i("minecraft:slime_ball")], [res("nicotine_patch", 4)], 200)
process("nicotine_gum", "filler", [i("nicotine_vial"), i("minecraft:sugar"), i("minecraft:slime_ball")], [res("nicotine_gum", 8)], 200)
process("salt", "salt_pan", [], [res("salt", 2)], 2400, water=1000)

# ================================================================ machines: alcohol
PRESSES = ["screw_press", "hydraulic_press"]
for fruit, juice, n, marc in (("red_grapes", "red_grape_juice", 4, True), ("white_grapes", "white_grape_juice", 4, True),
                              ("minecraft:apple", "apple_juice", 4, False), ("cherries", "cherry_juice", 6, False)):
    outs = [res(juice)] + ([res("marc")] if marc else [])
    process(juice, PRESSES, [i(fruit, n), i("minecraft:glass_bottle")], outs, 160)
process("sprouted_barley", "germinator", [i("barley", 4)], [res("sprouted_barley", 4)], DAY, water=500)
process("yeast", "germinator", [i("minecraft:brown_mushroom"), i("minecraft:sugar")], [res("yeast")], DAY, water=250)
process("yeast_multiply", "germinator", [i("yeast"), i("minecraft:sugar")], [res("yeast", 3)], DAY, water=250)

KETTLE = "brew_kettle"
BOTTLE = i("minecraft:glass_bottle")
WORTS = {
    "blonde_beer": [i("malt", 3), i("hops"), BOTTLE],
    "wheat_beer": [i("malt", 2), i("minecraft:wheat", 2), i("hops"), BOTTLE],
    "amber_beer": [i("malt", 2), i("roasted_malt"), i("hops"), BOTTLE],
    "stout": [i("roasted_malt", 2), i("minecraft:cocoa_beans"), i("hops"), BOTTLE],
    "ipa": [i("malt", 3), i("hops", 2), BOTTLE],
    "nether_beer": [i("malt", 2), i("minecraft:crimson_fungus"), i("hops"), BOTTLE],
    "sake": [i("rice", 4), BOTTLE],
}
for drink, inputs in WORTS.items():
    process(f"wort_{drink}", KETTLE, inputs, [with_target("wort", drink), chance(res("spent_grain"), 0.5)], 600, water=1000)
MASHES = {"whisky": [i("malt", 4), BOTTLE], "vodka": [i("minecraft:potato", 6), BOTTLE], "white_rum": [i("minecraft:sugar_cane", 6), BOTTLE],
          "tequila": [i("agave_heart", 2), BOTTLE], "kirsch": [i("cherries", 6), BOTTLE]}
for drink, inputs in MASHES.items():
    process(f"mash_{drink}", KETTLE, inputs, [with_target("mash", drink)], 600, water=1000)
process("mulled_wine", KETTLE, [i("red_wine"), i("minecraft:honey_bottle"), i("minecraft:sweet_berries")], [res("mulled_wine")], 400, copy=True)
process("alcohol_free_beer", KETTLE, [i("blonde_beer")], [res("alcohol_free_beer")], 600, copy=True)
process("mint_tea", KETTLE, [i("mint"), BOTTLE], [res("mint_tea")], 200, water=250)

VATS = ["wooden_vat", "steel_vat"]
F = 2 * DAY
process("beer_from_wort", VATS, [i("wort"), i("yeast")], [res("blonde_beer")], F, from_target=True)
process("wash_from_mash", VATS, [i("mash"), i("yeast")], [res("wash")], F, copy=True)
process("red_wine", VATS, [i("red_grape_juice"), i("yeast")], [res("red_wine")], F, copy=True)
process("white_wine", VATS, [i("white_grape_juice"), i("yeast")], [res("white_wine")], F, copy=True)
process("rose_wine", VATS, [i("red_grape_juice"), i("white_grape_juice"), i("yeast")], [res("rose_wine", 2)], F, copy=True)
process("cider", VATS, [i("apple_juice"), i("yeast")], [res("cider")], F, copy=True)
process("mead", VATS, [i("minecraft:honey_bottle", 2), i("yeast"), BOTTLE], [res("mead")], F)
process("berry_wine", VATS, [i("minecraft:sweet_berries", 6), i("yeast"), BOTTLE], [res("berry_wine")], F)

STILLS = ["pot_still", "distillation_column"]
D2 = 1200
process("gin", STILLS, [target("wash", "vodka"), i("juniper_berries", 4)], [res("gin")], D2, copy=True)
process("fire_water", STILLS, [target("wash", "vodka"), i("minecraft:blaze_powder")], [res("fire_water")], D2, copy=True)
process("absinthe", STILLS, [target("wash", "vodka"), i("wormwood", 2)], [res("absinthe")], D2, copy=True)
process("spirit_from_wash", STILLS, [i("wash")], [res("vodka")], D2, from_target=True)
process("apple_brandy", STILLS, [i("cider")], [res("apple_brandy")], D2, copy=True)
process("marc_brandy", STILLS, [i("marc", 4), BOTTLE], [res("marc_brandy")], D2)

process("sparkling_water", "bottler", [BOTTLE, i("minecraft:bone_meal")], [res("sparkling_water")], 100, water=250)
process("sparkling_wine", "bottler", [i("white_wine"), i("minecraft:sugar"), i("yeast"), i("cork")], [res("sparkling_wine")], 2400, copy=True)


def build():
    return RECIPES


if __name__ == "__main__":
    out = Path(sys.argv[1]) / "data" / NS / "recipe"
    ids = set()
    for rid, obj, tier in RECIPES:
        assert rid not in ids, rid
        ids.add(rid)
        p = out / f"{rid}.json"
        p.parent.mkdir(parents=True, exist_ok=True)
        p.write_text(json.dumps(obj, indent=2) + "\n", encoding="utf-8")
    print(len(RECIPES), "recipes written")
