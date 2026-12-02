"""Models, blockstates, loot tables, tags, data maps, sounds and lang files.

Usage: python tools/gen_data.py <resources dir>
Recipes: gen_recipes.py. Product balance: gen_balance.py. Advancements: gen_progression.py. World: gen_world.py.
"""
import json
import sys
from pathlib import Path

sys.path.insert(0, str(Path(__file__).parent))
import content as C  # noqa: E402
from lang import LANG  # noqa: E402

RES = Path(sys.argv[1])
NS = "tobacco"
A = RES / "assets" / NS
D = RES / "data" / NS


def write(path, obj):
    path.parent.mkdir(parents=True, exist_ok=True)
    path.write_text(json.dumps(obj, indent=2, ensure_ascii=False) + "\n", encoding="utf-8")


def ns(x):
    return f"{NS}:{x}"


def model(name, obj):
    write(A / f"models/block/{name}.json", obj)


def item_model(name, obj):
    write(A / f"models/item/{name}.json", obj)


def blockstate(name, obj):
    write(A / f"blockstates/{name}.json", obj)


def generated(name, layers=None):
    layers = layers or [name]
    item_model(name, {"parent": "minecraft:item/generated", "textures": {f"layer{i}": ns(f"item/{t}") for i, t in enumerate(layers)}})


def cross(name):
    model(name, {"parent": "minecraft:block/cross", "render_type": "minecraft:cutout", "textures": {"cross": ns(f"block/{name}")}})


FACING_Y = {"north": 0, "east": 90, "south": 180, "west": 270}
ALL_FACES = ("north", "south", "east", "west", "up", "down")


def box(f, t, tex, faces=ALL_FACES):
    return {"from": f, "to": t, "faces": {face: {"texture": tex} for face in faces}}


def plane(z, tex):
    return {"from": [0, 0, z], "to": [16, 16, z], "faces": {"north": {"texture": tex, "uv": [0, 0, 16, 16]},
                                                            "south": {"texture": tex, "uv": [0, 0, 16, 16]}}}


# ================================================================ crops & plants
for v in C.VARIETIES:
    variants = {}
    for age in range(8):
        cross(f"{v}_tobacco_stage{age}")
        if age >= 5:
            cross(f"{v}_tobacco_stage{age}_topped")
        for topped in (False, True):
            name = f"{v}_tobacco_stage{age}" + ("_topped" if topped and age >= 5 else "")
            variants[f"age={age},topped={str(topped).lower()}"] = {"model": ns(f"block/{name}")}
    blockstate(f"{v}_tobacco", {"variants": variants})

for crop, (_, _, _, stages) in C.CROPS.items():
    for a in range(stages):
        cross(f"{crop}_stage{a}")
    blockstate(crop, {"variants": {f"age={a}": {"model": ns(f"block/{crop}_stage{a}")} for a in range(stages)}})
for b in C.BUSHES:
    for a in range(4):
        cross(f"{b}_stage{a}")
    blockstate(b, {"variants": {f"age={a}": {"model": ns(f"block/{b}_stage{a}")} for a in range(4)}})
for w in C.WILD:
    cross(w)
    blockstate(w, {"variants": {"": {"model": ns(f"block/{w}")}}})

# trellis: frame + plant overlay (multipart)
model("trellis", {"parent": "minecraft:block/block", "render_type": "minecraft:cutout",
                  "textures": {"particle": ns("block/trellis"), "t": ns("block/trellis")}, "elements": [plane(8, "#t")]})
parts = [{"apply": {"model": ns("block/trellis")}}]
for plant in ("hops", "red_grape", "white_grape"):
    for a in range(4):
        name = f"trellis_{plant}_{a}"
        model(name, {"parent": "minecraft:block/block", "render_type": "minecraft:cutout",
                     "textures": {"particle": ns(f"block/{name}"), "t": ns(f"block/{name}")}, "elements": [plane(7.5, "#t"), plane(8.5, "#t")]})
        parts.append({"when": {"plant": plant, "age": str(a)}, "apply": {"model": ns(f"block/{name}")}})
blockstate("trellis", {"multipart": parts})
item_model("trellis", {"parent": "minecraft:item/generated", "textures": {"layer0": ns("block/trellis")}})

# ================================================================ blocks
MODELS = Path(__file__).parent / "models"
TEXTURES = A / "textures"


def tex_ref(name):
    name = name.split("/")[-1]
    folder = "block" if (TEXTURES / "block" / f"{name}.png").exists() else "item"
    return ns(f"{folder}/{name}")


def bb_model(name, render_type, particle):
    """Block model made in Blockbench (tools/models/<name>.json)."""
    bb = json.loads((MODELS / f"{name}.json").read_text(encoding="utf-8"))
    textures = {k: tex_ref(v) for k, v in bb["textures"].items() if k != "particle"}
    textures["particle"] = tex_ref(particle)
    model(name, {"parent": "minecraft:block/block", "render_type": render_type, "textures": textures, "elements": bb["elements"]})


def facing_states(name, off, on=None):
    variants = {}
    for f, y in FACING_Y.items():
        rot = {"y": y} if y else {}
        if on is None:
            variants[f"facing={f}"] = {"model": off, **rot}
        else:
            variants[f"active=false,facing={f}"] = {"model": off, **rot}
            variants[f"active=true,facing={f}"] = {"model": on, **rot}
    blockstate(name, {"variants": variants})


def simple_block(name, obj, states="single"):
    model(name, obj)
    if states == "single":
        blockstate(name, {"variants": {"": {"model": ns(f"block/{name}")}}})
    elif states == "machine":
        model(f"{name}_on", {"parent": ns(f"block/{name}")})
        facing_states(name, ns(f"block/{name}"), ns(f"block/{name}_on"))
    elif states == "facing":
        facing_states(name, ns(f"block/{name}"))


bb_model("drying_rack", "minecraft:cutout", "drying_rack_frame")
blockstate("drying_rack", {"variants": {"": {"model": ns("block/drying_rack")}}})
bb_model("rolling_table", "minecraft:cutout", "rolling_table_bottom")
facing_states("rolling_table", ns("block/rolling_table"))
model("cigar_table", {"parent": ns("block/rolling_table"),
                      "textures": {"0": ns("block/cigar_table_top"), "1": ns("block/cigar_table_side"), "2": ns("block/cigar_table_side"),
                                   "3": ns("item/fermented_tobacco_leaf"), "4": ns("item/rolling_paper"), "particle": ns("block/cigar_table_side")}})
facing_states("cigar_table", ns("block/cigar_table"))

for bid, (en, fr, de, kind, mat) in C.BLOCKS.items():
    if kind == "machine":
        tex = lambda f: {"front": ns(f"block/{bid}_{f}"), "side": ns(f"block/{bid}_side"), "top": ns(f"block/{bid}_top")}
        model(bid, {"parent": "minecraft:block/orientable", "textures": tex("front")})
        model(f"{bid}_on", {"parent": "minecraft:block/orientable", "textures": tex("front_on")})
        facing_states(bid, ns(f"block/{bid}"), None if bid == "broken_cigarette_machine" else ns(f"block/{bid}_on"))
    elif kind in ("barrel", "aging_barrel"):
        model(bid, {"parent": "minecraft:block/cube_column", "textures": {"side": ns(f"block/{bid}_side"), "end": ns(f"block/{bid}_top")}})
        model(f"{bid}_on", {"parent": ns(f"block/{bid}")})
        facing_states(bid, ns(f"block/{bid}"), ns(f"block/{bid}_on"))
    elif kind == "station":
        model(bid, {"parent": "minecraft:block/orientable", "textures": {"front": ns(f"block/{bid}_front"), "side": ns(f"block/{bid}_side"), "top": ns(f"block/{bid}_top")}})
        facing_states(bid, ns(f"block/{bid}"))
    if kind != "trellis":
        item_model(bid, {"parent": ns(f"block/{bid}")})

simple_block("mortar", {"parent": "minecraft:block/block", "textures": {"particle": ns("block/mortar"), "s": ns("block/mortar"), "w": ns("block/rolling_table_bottom")},
                        "elements": [box([4, 0, 4], [12, 5, 12], "#s"), box([5, 5, 5], [11, 6, 11], "#s", ("north", "south", "east", "west")),
                                     {"from": [8, 3, 7], "to": [10, 11, 9], "rotation": {"angle": 22.5, "axis": "z", "origin": [9, 3, 8]},
                                      "faces": {f: {"texture": "#w"} for f in ("north", "south", "east", "west", "up")}}]}, "machine")
simple_block("salt_pan", {"parent": "minecraft:block/block", "textures": {"particle": ns("block/salt_pan"), "s": ns("block/salt_pan"), "t": ns("block/salt_pan_top")},
                          "elements": [box([0, 0, 0], [16, 4, 16], "#s", ("north", "south", "east", "west", "down")), box([0, 0, 0], [16, 3.5, 16], "#t", ("up",))]}, "machine")
simple_block("vape_charger", {"parent": "minecraft:block/block", "textures": {"particle": ns("block/vape_charger"), "s": ns("block/vape_charger")},
                              "elements": [box([3, 0, 3], [13, 4, 13], "#s"), box([6, 4, 6], [10, 6, 10], "#s")]}, "machine")
simple_block("ashtray", {"parent": "minecraft:block/block", "textures": {"particle": ns("block/ashtray"), "s": ns("block/ashtray"), "a": ns("block/ashtray_inside")},
                         "elements": [box([4, 0, 4], [12, 1, 12], "#s"), box([4, 1, 4], [12, 3, 5], "#s"), box([4, 1, 11], [12, 3, 12], "#s"),
                                      box([4, 1, 5], [5, 3, 11], "#s"), box([11, 1, 5], [12, 3, 11], "#s"), box([5, 1, 5], [11, 1.5, 11], "#a", ("up",))]})
simple_block("hookah", {"parent": "minecraft:block/block", "render_type": "minecraft:translucent",
                        "textures": {"particle": ns("block/hookah_metal"), "g": ns("block/hookah_glass"), "m": ns("block/hookah_metal")},
                        "elements": [box([4, 0, 4], [12, 6, 12], "#g"), box([7, 6, 7], [9, 14, 9], "#m"), box([5, 14, 5], [11, 16, 11], "#m"),
                                     box([6, 9, 6], [10, 10, 10], "#m")]})
keg_faces = {"north": {"texture": "#s"}, "south": {"texture": "#s"}, "east": {"texture": "#s"}, "west": {"texture": "#s"}, "up": {"texture": "#t"}, "down": {"texture": "#t"}}
simple_block("keg", {"parent": "minecraft:block/block", "textures": {"particle": ns("block/keg_side"), "s": ns("block/keg_side"), "t": ns("block/keg_top")},
                     "elements": [{"from": [2, 0, 2], "to": [14, 14, 14], "faces": keg_faces}, box([7, 4, 0.5], [9, 6, 2], "#s")]})
item_model("keg", {"parent": ns("block/keg")})
simple_block("liquid_tank", {"parent": "minecraft:block/block", "render_type": "minecraft:translucent",
                             "textures": {"particle": ns("block/liquid_tank_top"), "s": ns("block/liquid_tank_side"), "t": ns("block/liquid_tank_top")},
                             "elements": [{"from": [1, 0, 1], "to": [15, 16, 15], "faces": keg_faces}]})
simple_block("no_smoking_sign", {"parent": "minecraft:block/block", "textures": {"particle": ns("block/no_smoking_sign"), "s": ns("block/no_smoking_sign"),
                                                                                 "p": ns("block/rolling_table_bottom")},
                                 "elements": [box([7.5, 0, 7.5], [8.5, 8, 8.5], "#p"),
                                              {"from": [2, 6, 7], "to": [14, 16, 8], "faces": {"north": {"texture": "#s"}, "south": {"texture": "#s"}}}]}, "facing")
model("copper_cable_core", {"parent": "minecraft:block/block", "textures": {"particle": ns("block/copper_cable"), "c": ns("block/copper_cable")},
                            "elements": [box([6, 6, 6], [10, 10, 10], "#c")]})
model("copper_cable_arm", {"parent": "minecraft:block/block", "textures": {"particle": ns("block/copper_cable"), "c": ns("block/copper_cable")},
                           "elements": [box([6.5, 6.5, 0], [9.5, 9.5, 6], "#c")]})
ARM_ROT = {"north": {}, "east": {"y": 90}, "south": {"y": 180}, "west": {"y": 270}, "up": {"x": 270}, "down": {"x": 90}}
blockstate("copper_cable", {"multipart": [{"apply": {"model": ns("block/copper_cable_core")}}]
                            + [{"when": {d: "true"}, "apply": {"model": ns("block/copper_cable_arm"), **rot}} for d, rot in ARM_ROT.items()]})
item_model("copper_cable", {"parent": ns("block/copper_cable_core")})

# ================================================================ items
for i in C.all_items():
    if i in C.BLOCKS or i in C.DRINKS or i in ("wort", "mash", "wash", "keg"):
        continue
    generated(i)
for liquid in ("wort", "mash", "wash"):
    generated(liquid, [liquid, f"{liquid}_liquid"])
for shape in ("mug", "wine_glass", "shot_glass"):
    generated(f"drink_{shape}", [f"drink_{shape}", f"drink_{shape}_liquid"])
for d in C.DRINKS:
    item_model(d, {"parent": "minecraft:item/generated",
                   "textures": {"layer0": ns("item/drink_bottle"), "layer1": ns("item/drink_bottle_liquid")},
                   "overrides": [{"predicate": {ns("vessel"): 0.25}, "model": ns("item/drink_mug")},
                                 {"predicate": {ns("vessel"): 0.5}, "model": ns("item/drink_wine_glass")},
                                 {"predicate": {ns("vessel"): 0.75}, "model": ns("item/drink_shot_glass")}]})
for i in ("e_cigarette", "cigarette_holder", "golden_cigarette_holder", "shaker"):
    item_model(i, {"parent": "minecraft:item/handheld", "textures": {"layer0": ns(f"item/{i}")}})

# ================================================================ Blockbench models (tools/models/*.json)
BB_MACHINES = ["pot_still", "distillation_column", "brew_kettle", "combustion_generator", "cigarette_machine", "screw_press", "chopper",
               "fermentation_barrel", "wooden_vat", "humidor", "beer_tap", "drying_shed", "steel_vat", "extraction_still", "hydraulic_press"]


def bb_raw(name):
    return json.loads((MODELS / f"{name}.json").read_text(encoding="utf-8"))


def bb_machine(name, geometry=None, overrides=None):
    """Machine with facing + active: the _on variant swaps every *_front texture for *_front_on."""
    bb = bb_raw(geometry or name)
    textures = {k: tex_ref(v) for k, v in bb["textures"].items() if k != "particle"}
    if overrides:
        textures.update(overrides)
    side = next((v for v in textures.values() if v.endswith("_side")), next(iter(textures.values())))
    textures["particle"] = side
    model(name, {"parent": "minecraft:block/block", "render_type": "minecraft:cutout", "textures": textures, "elements": bb["elements"]})
    on = {k: v + "_on" for k, v in textures.items() if v.endswith("_front")}
    model(f"{name}_on", {"parent": ns(f"block/{name}"), "textures": on} if on else {"parent": ns(f"block/{name}")})
    facing_states(name, ns(f"block/{name}"), ns(f"block/{name}_on"))


for name in BB_MACHINES:
    bb_machine(name)
for wood in ("oak", "dark_oak", "cherry", "birch", "nether"):
    bb_machine(f"{wood}_aging_barrel", "aging_barrel", {"0": ns(f"block/{wood}_aging_barrel_side"), "1": ns(f"block/{wood}_aging_barrel_top")})
bb_model("hookah", "minecraft:translucent", "hookah_metal")
blockstate("hookah", {"variants": {"": {"model": ns("block/hookah")}}})
bb_model("keg", "minecraft:cutout", "keg_side")
blockstate("keg", {"variants": {"": {"model": ns("block/keg")}}})

# Animated consumables (GeckoLib, Blockbench models in tools/models/geo/): GeckoLib in hand, flat sprite elsewhere
STICK = {"thirdperson_righthand": {"rotation": [0, 90, 0], "translation": [0, 2, 1], "scale": [0.55, 0.55, 0.55]},
         "thirdperson_lefthand": {"rotation": [0, -90, 0], "translation": [0, 2, 1], "scale": [0.55, 0.55, 0.55]},
         "firstperson_righthand": {"rotation": [0, 100, 10], "translation": [1, 3, -1], "scale": [0.5, 0.5, 0.5]},
         "firstperson_lefthand": {"rotation": [0, -80, -10], "translation": [1, 3, -1], "scale": [0.5, 0.5, 0.5]},
         "head": {"rotation": [0, 90, 0], "translation": [0, -6, -7], "scale": [0.5, 0.5, 0.5]}}
UPRIGHT = {"thirdperson_righthand": {"rotation": [0, 0, 0], "translation": [0, 1.5, 1], "scale": [0.45, 0.45, 0.45]},
           "thirdperson_lefthand": {"rotation": [0, 0, 0], "translation": [0, 1.5, 1], "scale": [0.45, 0.45, 0.45]},
           "firstperson_righthand": {"rotation": [0, -20, 0], "translation": [1, 2, 0], "scale": [0.45, 0.45, 0.45]},
           "firstperson_lefthand": {"rotation": [0, 20, 0], "translation": [1, 2, 0], "scale": [0.45, 0.45, 0.45]},
           "head": {"rotation": [0, 0, 0], "translation": [0, 10, 0], "scale": [0.6, 0.6, 0.6]}}
STICK_FAMILIES = {"cigarette", "cigar", "pipe", "vape"}
FAMILY = {}
for i in ("rolled_cigarette", "bidi", "unfiltered_cigarette", "factory_cigarette", "menthol_cigarette", "slim_cigarette", "crimson_cigarette"):
    FAMILY[i] = "cigarette"
for i in ("cigarillo", "classic_cigar", "luxury_cigar", "vintage_cigar", "chorus_cigar"):
    FAMILY[i] = "cigar"
for i in ("bamboo_pipe", "wooden_pipe", "meerschaum_pipe"):
    FAMILY[i] = "pipe"
for i in ("loose_snus", "nicopod_4mg", "nicopod_8mg", "nicopod_16mg"):
    FAMILY[i] = "tin"
FAMILY.update({"portion_snus": "snus_pouch", "snuff": "snuff_box", "menthol_snuff": "snuff_box", "chewing_tobacco": "chew",
               "e_cigarette": "vape", "disposable_puff": "puff", "nicotine_patch": "patch", "nicotine_gum": "gum"})


def animated(name, flat_layers, display, overrides=None):
    flat = {"parent": "minecraft:item/generated", "textures": {f"layer{k}": ns(f"item/{t}") for k, t in enumerate(flat_layers)}}
    obj = {"loader": "neoforge:separate_transforms", "base": {"parent": "builtin/entity", "display": display},
           "perspectives": {"gui": flat, "fixed": flat, "ground": flat}}
    if overrides:
        obj["overrides"] = overrides
    item_model(name, obj)


for item, fam in FAMILY.items():
    animated(item, [item], STICK if fam in STICK_FAMILIES else UPRIGHT)
VESSELS = [("mug", 0.25), ("wine_glass", 0.5), ("shot_glass", 0.75)]
for v, _ in VESSELS:
    animated(f"drink_vessel_{v}", [f"drink_{v}", f"drink_{v}_liquid"], UPRIGHT)
for d in C.DRINKS:
    animated(d, ["drink_bottle", "drink_bottle_liquid"], UPRIGHT,
             [{"predicate": {ns("vessel"): t}, "model": ns(f"item/drink_vessel_{v}")} for v, t in VESSELS])

# drinks share one animation file with the four vessel animations
merged = {"format_version": "1.8.0", "animations": {}}
for v in ("bottle", "mug", "wine_glass", "shot_glass"):
    data = json.loads((A / f"animations/item/{v}.animation.json").read_text(encoding="utf-8"))
    merged["animations"].update(data["animations"])
write(A / "animations/item/drink.animation.json", merged)

# ================================================================ loot tables
LT = D / "loot_table" / "blocks"


def self_drop(b, copy=None):
    entry = {"type": "minecraft:item", "name": ns(b)}
    if copy:
        entry["functions"] = [{"function": "minecraft:copy_components", "source": "block_entity", "include": copy}]
    return {"type": "minecraft:block", "random_sequence": ns(f"blocks/{b}"),
            "pools": [{"rolls": 1, "bonus_rolls": 0, "entries": [entry], "conditions": [{"condition": "minecraft:survives_explosion"}]}]}


def age_is(block, value):
    return {"condition": "minecraft:block_state_property", "block": ns(block), "properties": {"age": str(value)}}


def count(lo, hi):
    return {"function": "minecraft:set_count", "count": {"type": "minecraft:uniform", "min": lo, "max": hi}}


def pool(entries, conditions=None):
    p = {"rolls": 1, "bonus_rolls": 0, "entries": entries}
    if conditions:
        p["conditions"] = conditions
    return p


def it(name, *functions):
    e = {"type": "minecraft:item", "name": name if ":" in name else ns(name)}
    if functions:
        e["functions"] = list(functions)
    return e


for b in C.BLOCKS:
    write(LT / f"{b}.json", self_drop(b))
write(LT / "keg.json", self_drop("keg", [ns("stored_drink"), ns("uses"), ns("quality")]))

for v in C.VARIETIES:
    crop = f"{v}_tobacco"
    mature, young = [age_is(crop, 7)], [{"condition": "minecraft:inverted", "term": age_is(crop, 7)}]
    write(LT / f"{crop}.json", {"type": "minecraft:block", "random_sequence": ns(f"blocks/{crop}"), "functions": [{"function": "minecraft:explosion_decay"}],
                                "pools": [pool([it("green_tobacco_leaf", count(1, 3), {"function": ns("tobacco_harvest"), "mode": "leaf"})], mature),
                                          pool([it(f"{v}_seeds", count(0, 2), {"function": ns("tobacco_harvest"), "mode": "seed"})], mature),
                                          pool([it("tobacco_stalk")], mature),
                                          pool([it(f"{v}_seeds", {"function": ns("tobacco_harvest"), "mode": "seed"})], young)]})

CROP_DROPS = {"barley": ("barley", "barley_seeds", 7), "wormwood": ("wormwood", "wormwood_seeds", 7),
              "anise": ("anise", "anise_seeds", 7), "rice": ("rice", "rice", 7), "agave": ("agave_heart", "agave_pup", 3)}
for crop, (produce, seed, mx) in CROP_DROPS.items():
    mature, young = [age_is(crop, mx)], [{"condition": "minecraft:inverted", "term": age_is(crop, mx)}]
    write(LT / f"{crop}.json", {"type": "minecraft:block", "random_sequence": ns(f"blocks/{crop}"), "functions": [{"function": "minecraft:explosion_decay"}],
                                "pools": [pool([it(produce, count(1, 3))], mature), pool([it(seed, count(0, 2))], mature), pool([it(seed)], young)]})
write(LT / "juniper_bush.json", {"type": "minecraft:block", "pools": [pool([it("juniper_berries")])]})
write(LT / "mint.json", {"type": "minecraft:block", "pools": [pool([it("mint", count(1, 2))])]})
WILD_DROPS = {"wild_barley": [it("barley_seeds", count(1, 2))], "wild_hops": [it("hops_rhizome")],
              "wild_grapevine": [it("red_grapes", count(1, 3)), it("white_grapes", count(1, 3))],
              "wild_wormwood": [it("wormwood_seeds", count(1, 2))], "wild_anise": [it("anise_seeds", count(1, 2))],
              "wild_tobacco": [it(f"{v}_seeds") for v in ("virginia", "burley", "oriental", "criollo", "rustica")]}
for w, entries in WILD_DROPS.items():
    write(LT / f"{w}.json", {"type": "minecraft:block", "pools": [pool(entries)]})

# ================================================================ tags
def tag(path, values):
    write(RES / "data" / path, {"replace": False, "values": values})


PRODUCT_IDS = ["rolled_cigarette", "bidi", "unfiltered_cigarette", "factory_cigarette", "menthol_cigarette", "slim_cigarette",
               "cigarillo", "classic_cigar", "luxury_cigar", "vintage_cigar", "chorus_cigar", "crimson_cigarette",
               "loose_snus", "portion_snus", "nicopod_4mg", "nicopod_8mg", "nicopod_16mg", "snuff", "menthol_snuff",
               "chewing_tobacco", "e_cigarette", "disposable_puff", "nicotine_patch", "nicotine_gum",
               "bamboo_pipe", "wooden_pipe", "meerschaum_pipe"]
T = f"{NS}/tags/item"
tag(f"{T}/products.json", [ns(i) for i in PRODUCT_IDS])
tag(f"{T}/cigarettes.json", [ns(i) for i in ("rolled_cigarette", "bidi", "unfiltered_cigarette", "factory_cigarette", "menthol_cigarette", "slim_cigarette", "crimson_cigarette")])
tag(f"{T}/cigars.json", [ns(i) for i in ("cigarillo", "classic_cigar", "unaged_cigar", "luxury_cigar", "vintage_cigar", "chorus_cigar", "gold_banded_cigar")])
tag(f"{T}/snuffs.json", [ns("snuff"), ns("menthol_snuff")])
tag(f"{T}/pouches.json", [ns(i) for i in ("loose_snus", "portion_snus", "nicopod_4mg", "nicopod_8mg", "nicopod_16mg")])
tag(f"{T}/pipe_tobacco.json", [ns(i) for i in ("chopped_tobacco", "honey_pipe_tobacco", "berry_pipe_tobacco", "cocoa_pipe_tobacco", "apple_pipe_tobacco")])
tag(f"{T}/molasses.json", [ns(f"{f}_molasses") for f in ("apple", "mint", "watermelon", "glow_berry", "chorus")])
tag(f"{T}/cigarette_packs.json", [ns(i) for i in ("cigarette_pack", "menthol_cigarette_pack", "slim_cigarette_pack")])
tag(f"{T}/cigarette_holders.json", [ns("cigarette_holder"), ns("golden_cigarette_holder")])
tag(f"{T}/drinks.json", [ns(d) for d in C.DRINKS])
tag(f"{T}/wines.json", [ns(d) for d, v in C.DRINKS.items() if v[5] == "wine"] + [ns("berry_wine")])
tag(f"{T}/cocktails.json", [ns(d) for d, v in C.DRINKS.items() if v[5] == "cocktail"])
tag(f"{T}/ageable_drinks.json", [ns(d) for d, v in C.DRINKS.items() if v[5] in ("wine", "spirit", "brandy")])
tag("c/tags/item/seeds.json", [ns(f"{v}_seeds") for v in C.VARIETIES] + [ns(i) for i in ("barley_seeds", "wormwood_seeds", "anise_seeds")])
tag("c/tags/item/crops.json", [ns(i) for i in ("barley", "hops", "red_grapes", "white_grapes", "rice", "agave_heart", "wormwood", "anise")])
tag("minecraft/tags/item/villager_plantable_seeds.json", [ns("virginia_seeds"), ns("barley_seeds")])
tag("minecraft/tags/item/cow_food.json", [ns("spent_grain")])
tag("minecraft/tags/item/pig_food.json", [ns("spent_grain")])
crops = [ns(f"{v}_tobacco") for v in C.VARIETIES] + [ns(c) for c in ("barley", "wormwood", "anise", "agave")]
tag("minecraft/tags/block/crops.json", crops)
tag("minecraft/tags/block/maintains_farmland.json", crops)
tag("minecraft/tags/block/mineable/axe.json", [ns(b) for b, v in C.BLOCKS.items() if v[4] in ("wood", "oak", "dark_oak", "cherry", "birch", "nether")] + [ns("keg")])
tag("minecraft/tags/block/mineable/pickaxe.json", [ns(b) for b, v in C.BLOCKS.items() if v[4] in ("metal", "copper", "stone", "rusty", "glass")])
tag(f"{NS}/tags/worldgen/biome/tobacco_seed_biomes.json", ["#minecraft:is_savanna", "#minecraft:is_jungle"])

write(RES / "data/neoforge/data_maps/item/furnace_fuels.json", {"values": {ns("tobacco_stalk"): {"burn_time": 100}, ns("hookah_charcoal"): {"burn_time": 1600},
                                                                          ns("spent_grain"): {"burn_time": 50}, ns("marc"): {"burn_time": 50}}})
write(RES / "data/neoforge/data_maps/item/compostables.json", {"values": {ns(i): {"chance": c} for i, c in (
    ("green_tobacco_leaf", 0.3), ("moldy_tobacco_leaf", 0.65), ("tobacco_stalk", 0.3), ("mint", 0.3), ("marc", 0.5), ("spent_grain", 0.5),
    ("hops", 0.3), ("red_grapes", 0.3), ("white_grapes", 0.3), ("barley", 0.65), ("cherries", 0.3), ("juniper_berries", 0.3))}})

# ================================================================ sounds (mapped onto vanilla sound files)
SOUNDS = {
    "match_strike": ["minecraft:fire/ignite"], "lighter_flick": ["minecraft:random/click"], "inhale": ["minecraft:random/breath"],
    "exhale": ["minecraft:random/fizz"], "cough_light": ["minecraft:mob/panda/sneeze1"], "cough_medium": ["minecraft:mob/panda/sneeze2"],
    "cough_heavy": ["minecraft:mob/panda/sneeze3"], "sneeze": ["minecraft:mob/panda/sneeze1", "minecraft:mob/panda/sneeze2"],
    "spit": ["minecraft:mob/llama/spit1", "minecraft:mob/llama/spit2"],
    "hookah_bubble": ["minecraft:block/bubble_column/upwards_ambient1", "minecraft:block/bubble_column/upwards_ambient2"],
    "ember_sizzle": ["minecraft:fire/fire"], "cigarette_machine": ["minecraft:block/grindstone/grindstone1"],
    "fermentation_bubbles": ["minecraft:block/bubble_column/bubble1"], "hiccup": ["minecraft:mob/fox/sniff1"], "cork_pop": ["minecraft:random/pop"],
}
PITCH = {"cough_light": 0.7, "cough_medium": 0.6, "cough_heavy": 0.5, "sneeze": 1.1, "hiccup": 1.4, "inhale": 1.5, "exhale": 1.8}
write(A / "sounds.json", {sid: {"subtitle": f"subtitles.{NS}.{sid}", "sounds": [{"name": f, "pitch": PITCH.get(sid, 1.0)} for f in files]}
                          for sid, files in SOUNDS.items()})

# ================================================================ lang
reference = set(LANG["en_us"])
for code, entries in LANG.items():
    diff = reference ^ set(entries)
    assert not diff, f"{code}: lang key mismatch {sorted(diff)[:10]}"
    write(A / f"lang/{code}.json", dict(sorted(entries.items())))

print("assets and data written to", RES)
