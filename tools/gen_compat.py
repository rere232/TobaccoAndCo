"""Optional integrations that only need data (section 10): Curios, Farmer's Delight, Serene Seasons, Patchouli.

Every file is ignored (or conditioned on the mod being loaded) when the other mod is absent.
Usage: python tools/gen_compat.py <resources dir>
"""
import json
import sys
from pathlib import Path

RES = Path(sys.argv[1])
NS = "tobacco"


def write(path, obj):
    path.parent.mkdir(parents=True, exist_ok=True)
    path.write_text(json.dumps(obj, indent=2, ensure_ascii=False) + "\n", encoding="utf-8")


def loaded(mod):
    return [{"type": "neoforge:mod_loaded", "modid": mod}]


# ---------------------------------------------------------------- Curios: "mouth" and "case" slots
write(RES / f"data/{NS}/curios/slots/mouth.json", {"size": 1, "icon": "curios:slot/empty_head_slot"})
write(RES / f"data/{NS}/curios/slots/case.json", {"size": 1, "icon": "curios:slot/empty_belt_slot"})
write(RES / f"data/{NS}/curios/entities/player.json", {"entities": ["minecraft:player"], "slots": ["mouth", "case"]})
write(RES / "data/curios/tags/item/mouth.json", {"replace": False, "values": [f"{NS}:cigarette_holder", f"{NS}:golden_cigarette_holder"]})
write(RES / "data/curios/tags/item/case.json", {"replace": False, "values": [f"{NS}:{c}" for c in ("cigarette_case", "cigar_case", "snuff_box", "snus_box", "canteen")]})

# ---------------------------------------------------------------- Farmer's Delight: leaves on the cutting board
write(RES / f"data/{NS}/recipe/compat/farmersdelight/chopped_tobacco.json", {
    "neoforge:conditions": loaded("farmersdelight"),
    "type": "farmersdelight:cutting", "ingredients": [{"item": f"{NS}:fermented_tobacco_leaf"}],
    "tool": {"tag": "c:tools/knife"}, "result": [{"item": {"id": f"{NS}:chopped_tobacco", "count": 2}}]})

# ---------------------------------------------------------------- Serene Seasons: growth by season
tobacco = [f"{NS}:{v}_tobacco" for v in ("virginia", "burley", "oriental", "criollo", "rustica")]
SEASONS = {
    "spring_crops": tobacco + [f"{NS}:barley", f"{NS}:anise", f"{NS}:mint"],
    "summer_crops": tobacco + [f"{NS}:rice", f"{NS}:agave", f"{NS}:trellis", f"{NS}:wormwood", f"{NS}:mint"],
    "autumn_crops": [f"{NS}:barley", f"{NS}:trellis", f"{NS}:juniper_bush", f"{NS}:{'rustica'}_tobacco"],
    "winter_crops": [f"{NS}:barley", f"{NS}:juniper_bush", f"{NS}:rustica_tobacco"],
}
for tag, values in SEASONS.items():
    write(RES / f"data/sereneseasons/tags/block/{tag}.json", {"replace": False, "values": [{"id": v, "required": False} for v in values]})

# ---------------------------------------------------------------- Patchouli: "Almanach du planteur"
BOOK = RES / f"data/{NS}/patchouli_books/almanac/book.json"
write(BOOK, {"name": "book.tobacco.almanac.name", "landing_text": "book.tobacco.almanac.landing", "i18n": True, "use_resource_pack": True,
             "model": "patchouli:book_brown", "show_progress": True, "creative_tab": f"{NS}:main", "version": 1})
CHAPTERS = [
    # id, icon, unlocking advancement, sort
    ("t0", f"{NS}:virginia_seeds", None),
    ("t1", f"{NS}:rolled_cigarette", "green_thumb"),
    ("t2", f"{NS}:classic_cigar", "fermented_patience"),
    ("t3", f"{NS}:cigarette_machine", "secret_plans"),
    ("t4", f"{NS}:e_cigarette", "chemist"),
    ("t5", f"{NS}:vintage_cigar", "vintage"),
    ("health", f"{NS}:withdrawal_notebook", None),
    ("a0", f"{NS}:barley_seeds", "cheers"),
    ("a1", f"{NS}:wooden_vat", "yeast_mother"),
    ("a2", f"{NS}:brew_kettle", "winemaker"),
    ("a3", f"{NS}:pot_still", "heart_of_run"),
    ("a4", f"{NS}:distillation_column", "heart_of_run"),
    ("a5", f"{NS}:grand_cru", "grand_cru"),
]
base = RES / f"assets/{NS}/patchouli_books/almanac/en_us"
write(base / "categories/tobacco.json", {"name": "book.tobacco.almanac.cat.tobacco", "description": "book.tobacco.almanac.cat.tobacco.desc",
                                         "icon": f"{NS}:rolled_cigarette", "sortnum": 0})
write(base / "categories/alcohol.json", {"name": "book.tobacco.almanac.cat.alcohol", "description": "book.tobacco.almanac.cat.alcohol.desc",
                                         "icon": f"{NS}:red_wine", "sortnum": 1})
for i, (cid, icon, adv) in enumerate(CHAPTERS):
    entry = {"name": f"book.tobacco.almanac.{cid}", "icon": icon, "category": f"{NS}:{'alcohol' if cid.startswith('a') else 'tobacco'}",
             "sortnum": i, "pages": [{"type": "patchouli:text", "text": f"book.tobacco.almanac.{cid}.p1"},
                                     {"type": "patchouli:text", "text": f"book.tobacco.almanac.{cid}.p2"}]}
    if adv:
        entry["advancement"] = f"{NS}:{adv}"
    write(base / f"entries/{cid}.json", entry)
write(RES / f"data/{NS}/recipe/compat/patchouli/almanac.json", {
    "neoforge:conditions": loaded("patchouli"), "type": "minecraft:crafting_shapeless", "category": "misc",
    "ingredients": [{"item": "minecraft:book"}, {"item": f"{NS}:green_tobacco_leaf"}],
    "result": {"id": "patchouli:guide_book", "count": 1, "components": {"patchouli:book": f"{NS}:almanac"}}})
print("compat data written")
