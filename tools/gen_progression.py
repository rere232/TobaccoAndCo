"""Advancements (sections 7 and 16), their reward loot tables, and the quest book quests.

Usage: python tools/gen_progression.py <resources dir>
"""
import json
import sys
from pathlib import Path

sys.path.insert(0, str(Path(__file__).parent))
from advancements_def import A  # noqa: E402
from quests_def import CHAPTERS, Q  # noqa: E402
from gen_recipes import build  # noqa: E402

RES = Path(sys.argv[1])
NS = "tobacco"
D = RES / "data" / NS


def write(path, obj):
    path.parent.mkdir(parents=True, exist_ok=True)
    path.write_text(json.dumps(obj, indent=2, ensure_ascii=False) + "\n", encoding="utf-8")


TIER_RECIPES = {}
for rid, obj, tier in build():
    if tier:
        TIER_RECIPES.setdefault(tier, []).append(f"{NS}:{rid}")
# tiers without a dedicated advancement are given by the previous one
MERGE = {"T1": ["T1"], "T2": ["T2"], "T3": ["T3"], "T4": ["T4"], "A1": ["A1"], "A2": ["A2"], "A3": ["A3", "A4", "A5"]}


def criteria(kind, arg):
    """-> (criteria dict, requirements)."""
    if kind == "has_all":
        crit = {i.split(":")[1]: criterion("has", [i]) for i in arg}
        return crit, [[k] for k in crit]
    return {"done": criterion(kind, arg)}, [["done"]]


def criterion(kind, arg):
    if kind == "consume":
        return {"trigger": "minecraft:consume_item", "conditions": {"item": {"items": arg}}}
    if kind == "placed":
        return {"trigger": "minecraft:placed_block", "conditions": {"location": [
            {"condition": "minecraft:location_check", "predicate": {"block": {"blocks": arg}}}]}}
    if kind == "event":
        return {"trigger": f"{NS}:event", "conditions": {"event": arg}}
    if kind == "has":
        return {"trigger": "minecraft:inventory_changed", "conditions": {"items": [{"items": arg}]}}
    if kind == "consume_tag":
        return {"trigger": "minecraft:consume_item", "conditions": {"item": {"items": "#" + arg}}}
    if kind == "quality_s":
        return {"trigger": "minecraft:inventory_changed", "conditions": {"items": [{
            "items": [f"{NS}:green_tobacco_leaf", f"{NS}:dried_tobacco_leaf", f"{NS}:fermented_tobacco_leaf", f"{NS}:chopped_tobacco"],
            "components": {f"{NS}:quality": "s"}}]}}
    raise ValueError(kind)


for aid, a in A.items():
    kind, arg = a["criterion"]
    display = {"icon": {"id": a["icon"]}, "title": {"translate": f"advancements.{NS}.{aid}.title"},
               "description": {"translate": f"advancements.{NS}.{aid}.description"}, "frame": a["frame"],
               "show_toast": True, "announce_to_chat": True, "hidden": a["hidden"]}
    if a["parent"] is None:
        display["background"] = "minecraft:textures/block/farmland_moist.png"
    crit, req = criteria(kind, arg)
    obj = {"display": display, "criteria": crit, "requirements": req}
    if a["parent"]:
        obj["parent"] = f"{NS}:{a['parent']}"
    reward = a["reward"]
    if reward:
        r, value = reward
        if r == "xp":
            obj["rewards"] = {"experience": value}
        elif r == "tier":
            obj["rewards"] = {"recipes": sorted(x for t in MERGE[value] for x in TIER_RECIPES.get(t, []))}
        elif r == "loot":
            obj["rewards"] = {"loot": [value]}
    write(D / "advancement" / f"{aid}.json", obj)

# reward tables
for name, item in (("collector", "golden_cigarette_holder"), ("connoisseur", "golden_mug")):
    write(D / "loot_table" / "rewards" / f"{name}.json",
          {"type": "minecraft:advancement_reward", "pools": [{"rolls": 1, "entries": [{"type": "minecraft:item", "name": f"{NS}:{item}"}]}]})

print(len(A), "advancements written")

# quest book (tools/quests_def.py)
QDIR = D / "quests"
for old in QDIR.glob("*.json") if QDIR.exists() else []:
    old.unlink()
order = {c: 0 for c in CHAPTERS}
for qid, q in Q.items():
    tasks = []
    for kind, target, *rest in q["tasks"]:
        if kind == "adv":
            tasks.append({"advancement": target})
        else:
            tasks.append({"item": target, "count": rest[0], "consume": kind == "deliver"})
    obj = {"chapter": q["chapter"], "order": order[q["chapter"]], "icon": q["icon"], "tasks": tasks}
    if q["requires"]:
        obj["requires"] = q["requires"]
    obj["rewards"] = {"items": [{"id": i, "count": c} for i, c in q["rewards"]], "xp": q["xp"]}
    order[q["chapter"]] += 1
    write(QDIR / f"{qid}.json", obj)
print(len(Q), "quests written")
