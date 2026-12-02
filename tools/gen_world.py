"""World data (sections 3, 8, 13, 17): loot modifiers, chest loot, barter table, wild plant worldgen, structures.

Usage: python tools/gen_world.py <resources dir>   (structure NBT files: gen_structures.py)
"""
import json
import sys
from pathlib import Path

RES = Path(sys.argv[1])
NS = "tobacco"
D = RES / "data" / NS


def write(path, obj):
    path.parent.mkdir(parents=True, exist_ok=True)
    path.write_text(json.dumps(obj, indent=2, ensure_ascii=False) + "\n", encoding="utf-8")


def ns(x):
    return x if ":" in x else f"{NS}:{x}"


# ================================================================ global loot modifiers
GLM = D / "loot_modifiers"
entries = []


def modifier(name, conditions, item, lo=1, hi=1, biomes=None):
    obj = {"type": ns("add_item"), "conditions": conditions, "item": ns(item), "min": lo, "max": hi}
    if biomes:
        obj["biomes"] = biomes
    write(GLM / f"{name}.json", obj)
    entries.append(ns(name))


def blocks(*ids):
    return {"condition": "minecraft:any_of", "terms": [{"condition": "minecraft:block_state_property", "block": b} for b in ids]}


def chance(c):
    return {"condition": "minecraft:random_chance", "chance": c}


NO_SHEARS = {"condition": "minecraft:inverted", "term": {"condition": "minecraft:match_tool", "predicate": {"items": "minecraft:shears"}}}
GRASS = blocks("minecraft:short_grass", "minecraft:tall_grass")


def tables(*ids):
    return {"condition": "minecraft:any_of", "terms": [{"condition": "neoforge:loot_table_id", "loot_table_id": i} for i in ids]}


# seeds from grass, by biome (section 3)
modifier("seeds_virginia", [GRASS, NO_SHEARS, chance(0.02)], "virginia_seeds", biomes=ns("tobacco_seed_biomes"))
modifier("seeds_burley", [GRASS, NO_SHEARS, chance(0.01)], "burley_seeds", biomes="minecraft:is_forest")
modifier("seeds_criollo", [GRASS, NO_SHEARS, chance(0.01)], "criollo_seeds", biomes="minecraft:is_jungle")
modifier("seeds_rustica", [GRASS, NO_SHEARS, chance(0.01)], "rustica_seeds", biomes="minecraft:is_taiga")
modifier("seeds_oriental", [blocks("minecraft:dead_bush"), chance(0.05)], "oriental_seeds")
modifier("seeds_chorus", [blocks("minecraft:chorus_flower"), chance(0.08)], "chorus_seeds")
modifier("seeds_crimson", [blocks("minecraft:crimson_roots"), chance(0.03)], "crimson_seeds")
modifier("seeds_barley", [GRASS, NO_SHEARS, chance(0.01)], "barley_seeds", biomes="minecraft:is_overworld")
modifier("rice_from_swamp_grass", [GRASS, NO_SHEARS, chance(0.02)], "rice", biomes=ns("rice_biomes"))
modifier("cherries", [blocks("minecraft:cherry_leaves"), NO_SHEARS, chance(0.02)], "cherries")
modifier("grapes_from_oak_leaves", [blocks("minecraft:oak_leaves"), NO_SHEARS, chance(0.005)], "red_grapes", biomes="minecraft:is_forest")
# chests (section 8 "Butin ajouté")
VILLAGE = [f"minecraft:chests/village/village_{b}_house" for b in ("plains", "savanna", "desert", "taiga", "snowy")]
modifier("village_dried_leaves", [tables(*VILLAGE), chance(0.3)], "dried_tobacco_leaf", 1, 3)
modifier("village_seeds", [tables(VILLAGE[0], VILLAGE[1]), chance(0.4)], "virginia_seeds", 1, 4)
modifier("village_bottles", [tables(*VILLAGE), chance(0.2)], "cider", 1, 1)
modifier("mineshaft_matches", [tables("minecraft:chests/abandoned_mineshaft"), chance(0.5)], "matches", 2, 6)
modifier("mineshaft_chew", [tables("minecraft:chests/abandoned_mineshaft"), chance(0.3)], "chewing_tobacco", 1, 3)
modifier("shipwreck_cigar_case", [tables("minecraft:chests/shipwreck_supply", "minecraft:chests/shipwreck_treasure"), chance(0.25)], "cigar_case")
modifier("bastion_crimson_seeds", [tables("minecraft:chests/bastion_other", "minecraft:chests/bastion_bridge"), chance(0.5)], "crimson_seeds", 1, 3)
modifier("bastion_fire_water", [tables("minecraft:chests/bastion_treasure"), chance(0.3)], "fire_water")
modifier("pillager_outpost_keg", [tables("minecraft:chests/pillager_outpost"), chance(0.4)], "keg")
modifier("pillager_captain_cigar", [{"condition": "minecraft:killed_by_player"}, chance(0.05),
                                    {"condition": "minecraft:entity_properties", "entity": "this",
                                     "predicate": {"equipment": {"head": {"items": "minecraft:white_banner"}}}},
                                    tables("minecraft:entities/pillager")], "classic_cigar")
write(GLM / "piglin_cigar.json", {"type": ns("piglin_cigar"), "conditions": [tables("minecraft:gameplay/piglin_bartering")]})
entries.append(ns("piglin_cigar"))
write(RES / "data/neoforge/loot_modifiers/global_loot_modifiers.json", {"replace": False, "entries": entries})
write(D / "tags/worldgen/biome/rice_biomes.json", {"replace": False, "values": ["minecraft:swamp", "minecraft:mangrove_swamp", "#minecraft:is_jungle"]})

# ================================================================ loot tables
def entry(item, weight=1, lo=1, hi=1):
    e = {"type": "minecraft:item", "name": ns(item), "weight": weight}
    if hi > 1:
        e["functions"] = [{"function": "minecraft:set_count", "count": {"type": "minecraft:uniform", "min": lo, "max": hi}}]
    return e


def chest(name, rolls, items):
    write(D / "loot_table" / "chests" / f"{name}.json",
          {"type": "minecraft:chest", "pools": [{"rolls": {"type": "minecraft:uniform", "min": rolls[0], "max": rolls[1]},
                                                 "entries": [entry(*x) for x in items]}]})


write(D / "loot_table/gameplay/piglin_cigar_bartering.json", {"type": "minecraft:barter", "pools": [{"rolls": 1, "entries": [
    entry("minecraft:quartz", 20, 4, 12), entry("crimson_seeds", 10, 1, 3), entry("minecraft:crimson_nylium", 10, 2, 6),
    entry("minecraft:gold_nugget", 10, 6, 18), entry("fire_water", 2)]}]})
chest("tobacco_farm", (3, 6), [("virginia_seeds", 10, 2, 6), ("burley_seeds", 6, 1, 4), ("green_tobacco_leaf", 8, 2, 8), ("dried_tobacco_leaf", 6, 2, 6),
                                ("rolling_paper", 4, 4, 12), ("matches", 4, 4, 8)])
chest("smokehouse", (4, 8), [("burley_seeds", 10, 2, 6), ("dried_tobacco_leaf", 10, 4, 12), ("fermented_tobacco_leaf", 6, 2, 6),
                              ("cigar_mold", 2), ("manufacturing_plans", 1), ("cigarillo", 4, 1, 3), ("minecraft:paper", 6, 2, 6)])
chest("hookah_lounge", (3, 6), [("apple_molasses", 6, 1, 3), ("mint_molasses", 6, 1, 3), ("watermelon_molasses", 4, 1, 2), ("hookah_charcoal", 8, 2, 6),
                                 ("oriental_seeds", 6, 2, 4), ("molasses", 4, 1, 2)])
chest("ruined_factory", (4, 8), [("manufacturing_plans", 6), ("speed_module", 2), ("efficiency_module", 2), ("chopped_tobacco", 8, 4, 16),
                                  ("factory_cigarette", 6, 2, 10), ("filter", 8, 4, 16), ("minecraft:redstone", 8, 2, 8), ("minecraft:iron_ingot", 6, 1, 4)])
chest("smugglers_boat", (4, 8), [("luxury_cigar", 4, 1, 2), ("cigarette_pack", 8, 1, 3), ("minecraft:emerald", 10, 2, 8), ("aged_rum", 4), ("cigar_case", 2)])
chest("tavern", (3, 7), [("blonde_beer", 10), ("amber_beer", 6), ("stout", 4), ("red_wine", 6), ("mug", 8, 1, 3), ("hops", 6, 2, 6), ("barley_seeds", 6, 2, 6),
                          ("yeast", 6, 1, 3), ("whisky", 2)])
chest("vineyard", (3, 6), [("red_grapes", 10, 2, 8), ("white_grapes", 10, 2, 8), ("red_grape_juice", 4), ("yeast", 6, 1, 3), ("cork", 6, 2, 6), ("red_wine", 4)])
chest("distillery", (3, 7), [("rotgut", 10, 1, 2), ("vodka", 4), ("juniper_berries", 6, 2, 6), ("wormwood_seeds", 4, 1, 3), ("anise_seeds", 4, 1, 3),
                              ("minecraft:copper_ingot", 6, 2, 6), ("manufacturing_plans", 1)])
chest("vaulted_cellar", (4, 8), [("red_wine", 8), ("white_wine", 6), ("whisky", 6), ("white_rum", 4), ("cork", 6, 2, 6), ("grand_cru", 1), ("single_malt", 1)])
chest("pirate_wreck", (4, 8), [("aged_rum", 8), ("grog", 6), ("white_rum", 6), ("keg", 3), ("minecraft:gold_ingot", 6, 1, 4), ("minecraft:emerald", 6, 2, 6)])

# ================================================================ wild plants worldgen
def patch(name, block_state, tries, xz, place_on, biomes, rarity):
    write(D / "worldgen/configured_feature" / f"{name}.json", {"type": "minecraft:random_patch", "config": {
        "tries": tries, "xz_spread": xz, "y_spread": 2,
        "feature": {"feature": {"type": "minecraft:simple_block", "config": {"to_place": {"type": "minecraft:simple_state_provider", "state": block_state}}},
                    "placement": [{"type": "minecraft:block_predicate_filter", "predicate": {"type": "minecraft:all_of", "predicates": [
                        {"type": "minecraft:matching_blocks", "blocks": "minecraft:air"},
                        {"type": "minecraft:matching_blocks", "offset": [0, -1, 0], "blocks": place_on}]}}]}}})
    write(D / "worldgen/placed_feature" / f"{name}.json", {"feature": ns(name), "placement": [
        {"type": "minecraft:rarity_filter", "chance": rarity}, {"type": "minecraft:in_square"},
        {"type": "minecraft:heightmap", "heightmap": "WORLD_SURFACE_WG"}, {"type": "minecraft:biome"}]})
    write(D / "neoforge/biome_modifier" / f"{name}.json", {"type": "neoforge:add_features", "biomes": biomes,
                                                           "features": ns(name), "step": "vegetal_decoration"})


GRASSY = ["minecraft:grass_block", "minecraft:dirt", "minecraft:podzol", "minecraft:coarse_dirt"]
patch("wild_barley", {"Name": ns("wild_barley")}, 24, 5, GRASSY, "#minecraft:is_overworld", 48)
patch("wild_hops", {"Name": ns("wild_hops")}, 16, 4, GRASSY, "#minecraft:is_forest", 24)
patch("wild_grapevine", {"Name": ns("wild_grapevine")}, 16, 4, GRASSY, "#minecraft:is_forest", 24)
patch("wild_wormwood", {"Name": ns("wild_wormwood")}, 16, 4, GRASSY, "minecraft:flower_forest", 6)
patch("wild_anise", {"Name": ns("wild_anise")}, 16, 4, GRASSY, "minecraft:meadow", 6)
patch("wild_tobacco", {"Name": ns("wild_tobacco")}, 12, 4, GRASSY, "#minecraft:is_savanna", 20)
patch("wild_mint", {"Name": ns("mint"), "Properties": {"age": "3"}}, 20, 4, GRASSY, "#" + ns("mint_biomes"), 12)
patch("wild_juniper", {"Name": ns("juniper_bush"), "Properties": {"age": "3"}}, 12, 4, GRASSY, "#minecraft:is_taiga", 16)
patch("wild_agave", {"Name": ns("agave"), "Properties": {"age": "3"}}, 10, 5, ["minecraft:sand", "minecraft:red_sand"], "#" + ns("agave_biomes"), 16)
write(D / "tags/worldgen/biome/mint_biomes.json", {"replace": False, "values": ["minecraft:swamp", "minecraft:mangrove_swamp", "#minecraft:is_jungle", "minecraft:river"]})
write(D / "tags/worldgen/biome/agave_biomes.json", {"replace": False, "values": ["minecraft:desert", "#minecraft:is_badlands"]})

# ================================================================ standalone structures (single-piece jigsaw)
STRUCTURES = {
    # name: (biome tag values, heightmap, start y offset, spacing, separation, salt, terrain adaptation)
    "abandoned_smokehouse": (["minecraft:dark_forest"], "WORLD_SURFACE_WG", 0, 34, 12, 762101, "beard_thin"),
    "ruined_factory": (["minecraft:plains", "#minecraft:is_badlands"], "WORLD_SURFACE_WG", 0, 64, 24, 762102, "beard_thin"),
    "smugglers_boat": (["#minecraft:is_ocean"], "WORLD_SURFACE_WG", -1, 40, 14, 762103, "none"),
    "crimson_plantation": (["minecraft:crimson_forest"], None, 40, 36, 12, 762104, "beard_box"),
    "distillery": (["minecraft:swamp", "minecraft:dark_forest"], "WORLD_SURFACE_WG", 0, 40, 14, 762105, "beard_thin"),
    "vaulted_cellar": (["minecraft:plains", "minecraft:meadow"], "WORLD_SURFACE_WG", -7, 40, 14, 762106, "none"),
    "pirate_wreck": (["#minecraft:is_ocean"], "OCEAN_FLOOR_WG", 0, 36, 12, 762107, "none"),
}
for name, (biomes, heightmap, y, spacing, separation, salt, adapt) in STRUCTURES.items():
    write(D / "tags/worldgen/biome/has_structure" / f"{name}.json", {"replace": False, "values": biomes})
    s = {"type": "minecraft:jigsaw", "biomes": f"#{NS}:has_structure/{name}", "step": "surface_structures",
         "spawn_overrides": {}, "terrain_adaptation": adapt, "start_pool": ns(name), "size": 1,
         "start_height": {"absolute": y}, "max_distance_from_center": 80, "use_expansion_hack": False}
    if heightmap:
        s["project_start_to_heightmap"] = heightmap
    write(D / "worldgen/structure" / f"{name}.json", s)
    write(D / "worldgen/template_pool" / f"{name}.json", {"fallback": "minecraft:empty", "elements": [
        {"weight": 1, "element": {"element_type": "minecraft:single_pool_element", "location": ns(name), "projection": "rigid", "processors": "minecraft:empty"}}]})
    write(D / "worldgen/structure_set" / f"{name}.json", {"structures": [{"structure": ns(name), "weight": 1}],
                                                          "placement": {"type": "minecraft:random_spread", "spacing": spacing, "separation": separation, "salt": salt}})

print(len(entries), "loot modifiers; world data written")
