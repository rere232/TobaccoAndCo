"""Structure templates (NBT) for sections 8 and 17, plus the empty GameTest template.

Usage: python tools/gen_structures.py <resources dir>
Village pieces carry a jigsaw "minecraft:building_entrance" on their front (north) edge so they plug into village streets.
"""
import gzip
import random
import struct
import sys
from pathlib import Path

DATA_VERSION = 3955  # 1.21.1
OUT = Path(sys.argv[1]) / "data" / "tobacco" / "structure"


# ---------------------------------------------------------------- minimal NBT writer
class L(int):  # long
    pass


class B(int):  # byte
    pass


def _name(s):
    b = s.encode("utf-8")
    return struct.pack(">H", len(b)) + b


def _tag_type(v):
    if isinstance(v, B):
        return 1
    if isinstance(v, L):
        return 4
    if isinstance(v, bool):
        return 1
    if isinstance(v, int):
        return 3
    if isinstance(v, float):
        return 6
    if isinstance(v, str):
        return 8
    if isinstance(v, list):
        return 9
    if isinstance(v, dict):
        return 10
    raise TypeError(type(v))


def _payload(v):
    t = _tag_type(v)
    if t == 1:
        return struct.pack(">b", int(v))
    if t == 3:
        return struct.pack(">i", v)
    if t == 4:
        return struct.pack(">q", v)
    if t == 6:
        return struct.pack(">d", v)
    if t == 8:
        return _name(v)
    if t == 9:
        et = _tag_type(v[0]) if v else 0
        return struct.pack(">bi", et, len(v)) + b"".join(_payload(x) for x in v)
    if t == 10:
        return b"".join(bytes([_tag_type(val)]) + _name(k) + _payload(val) for k, val in v.items()) + b"\x00"


def nbt_bytes(root):
    return gzip.compress(b"\x0a" + _name("") + _payload(root))


# ---------------------------------------------------------------- builder
class Build:
    def __init__(self, w, h, d, seed=1):
        self.size = (w, h, d)
        self.blocks = {}
        self.rnd = random.Random(seed)

    def set(self, x, y, z, name, props=None, nbt=None):
        if not name.startswith("minecraft:") and ":" not in name:
            name = "minecraft:" + name
        self.blocks[(x, y, z)] = (name, props or {}, nbt)

    def fill(self, x0, y0, z0, x1, y1, z1, name, props=None, hollow=False):
        for x in range(x0, x1 + 1):
            for y in range(y0, y1 + 1):
                for z in range(z0, z1 + 1):
                    edge = x in (x0, x1) or y in (y0, y1) or z in (z0, z1)
                    if hollow and not edge:
                        self.set(x, y, z, "air")
                    else:
                        self.set(x, y, z, name, props)

    def walls(self, x0, y0, z0, x1, y1, z1, name, props=None):
        for x in range(x0, x1 + 1):
            for y in range(y0, y1 + 1):
                for z in range(z0, z1 + 1):
                    if x in (x0, x1) or z in (z0, z1):
                        self.set(x, y, z, name, props)
                    else:
                        self.set(x, y, z, "air")

    def chest(self, x, y, z, table, facing="south"):
        self.set(x, y, z, "chest", {"facing": facing, "type": "single", "waterlogged": "false"},
                 {"id": "minecraft:chest", "LootTable": f"tobacco:chests/{table}"})

    def entrance(self, x, z=0):
        self.set(x, 0, z, "jigsaw", {"orientation": "north_up"},
                 {"id": "minecraft:jigsaw", "name": "minecraft:building_entrance", "target": "minecraft:building_entrance",
                  "pool": "minecraft:empty", "final_state": "minecraft:dirt_path", "joint": "rigid",
                  "placement_priority": 0, "selection_priority": 0})

    def save(self, name):
        palette, index = [], {}
        blocks = []
        for (x, y, z), (bname, props, nbt) in sorted(self.blocks.items()):
            key = (bname, tuple(sorted(props.items())))
            if key not in index:
                index[key] = len(palette)
                entry = {"Name": bname}
                if props:
                    entry["Properties"] = {k: str(v) for k, v in props.items()}
                palette.append(entry)
            b = {"state": index[key], "pos": [x, y, z]}
            if nbt:
                b["nbt"] = nbt
            blocks.append(b)
        root = {"DataVersion": DATA_VERSION, "size": list(self.size), "palette": palette or [{"Name": "minecraft:air"}],
                "blocks": blocks, "entities": []}
        p = OUT / f"{name}.nbt"
        p.parent.mkdir(parents=True, exist_ok=True)
        p.write_bytes(nbt_bytes(root))


def tobacco(age=7):
    return "tobacco:virginia_tobacco", {"age": age, "topped": "false"}


def machine(facing="south", active="false"):
    return {"facing": facing, "active": active}


def drink_item(drink, days=0, quality=None):
    comps = {"tobacco:vessel": "bottle", "tobacco:uses": 4}
    if days:
        comps["tobacco:aging"] = L(days * 24000)
        comps["tobacco:barrel_wood"] = "oak"
    if quality:
        comps["tobacco:quality"] = quality
    return {"id": f"tobacco:{drink}", "count": 1, "components": comps}


def barrel_items(drinks):
    return {"id": "tobacco:storage", "Items": {"Size": 9, "Items": [dict(Slot=i, **d) for i, d in enumerate(drinks)]}}


def keg_nbt(drink):
    return {"id": "tobacco:keg", "Drink": f"tobacco:{drink}", "Servings": 8, "Quality": "c"}


# ================================================================ village pieces
# tobacco farm: field of mature Virginia with a water channel, drying racks and a chest
b = Build(9, 5, 10, 1)
b.fill(0, 0, 0, 8, 0, 9, "grass_block", {"snowy": "false"})
b.fill(1, 0, 2, 7, 0, 8, "farmland", {"moisture": 7})
b.fill(4, 0, 2, 4, 0, 8, "water", {"level": 0})
for x in (1, 2, 3, 5, 6, 7):
    for z in range(2, 9):
        name, props = tobacco(5 + b.rnd.randint(0, 2))
        b.set(x, 1, z, name, props)
b.fill(0, 1, 9, 8, 1, 9, "oak_fence", {"east": "true", "west": "true", "north": "false", "south": "false", "waterlogged": "false"})
b.set(0, 1, 1, "tobacco:drying_rack")
b.set(8, 1, 1, "tobacco:drying_rack")
b.chest(1, 1, 1, "tobacco_farm")
b.set(7, 1, 1, "composter", {"level": 0})
b.entrance(4)
b.save("village/tobacco_farm")

# hookah lounge (desert)
b = Build(7, 5, 8, 2)
b.fill(0, 0, 0, 6, 0, 7, "sandstone")
b.walls(0, 1, 1, 6, 3, 7, "cut_sandstone")
b.fill(0, 4, 1, 6, 4, 7, "smooth_sandstone_slab", {"type": "bottom", "waterlogged": "false"})
b.set(3, 1, 1, "air")
b.set(3, 2, 1, "air")
b.set(3, 4, 4, "glowstone")
b.set(3, 1, 4, "tobacco:hookah")
for (x, z, c) in ((2, 3, "red"), (4, 3, "orange"), (2, 5, "magenta"), (4, 5, "red"), (3, 6, "orange")):
    b.set(x, 1, z, f"{c}_carpet")
b.chest(5, 1, 6, "hookah_lounge", "west")
b.set(1, 1, 6, "tobacco:tobacconist_counter", {"facing": "east"})
b.entrance(3)
b.save("village/hookah_lounge")

# tavern (all villages): bar counter (tavern keeper's workstation), kegs, tables
b = Build(9, 6, 10, 3)
b.fill(0, 0, 0, 8, 0, 9, "cobblestone")
b.fill(0, 1, 1, 8, 1, 9, "spruce_planks")
b.walls(0, 2, 1, 8, 4, 9, "oak_planks")
for (x, z) in ((0, 1), (8, 1), (0, 9), (8, 9)):
    b.fill(x, 1, z, x, 4, z, "oak_log", {"axis": "y"})
b.fill(0, 5, 1, 8, 5, 9, "spruce_slab", {"type": "bottom", "waterlogged": "false"})
b.set(4, 2, 1, "air")
b.set(4, 3, 1, "air")
b.set(2, 3, 1, "glass_pane", {"east": "true", "west": "true", "north": "false", "south": "false", "waterlogged": "false"})
b.set(6, 3, 1, "glass_pane", {"east": "true", "west": "true", "north": "false", "south": "false", "waterlogged": "false"})
for x in range(2, 7):
    b.set(x, 2, 7, "tobacco:bar_counter", {"facing": "north"})
for x, d in ((2, "blonde_beer"), (4, "amber_beer"), (6, "red_wine")):
    b.set(x, 2, 8, "tobacco:keg", nbt=keg_nbt(d))
b.set(2, 2, 4, "oak_fence", {"east": "false", "west": "false", "north": "false", "south": "false", "waterlogged": "false"})
b.set(2, 3, 4, "oak_pressure_plate", {"powered": "false"})
b.set(6, 2, 4, "oak_fence", {"east": "false", "west": "false", "north": "false", "south": "false", "waterlogged": "false"})
b.set(6, 3, 4, "oak_pressure_plate", {"powered": "false"})
b.set(4, 4, 5, "lantern", {"hanging": "true", "waterlogged": "false"})
b.chest(7, 2, 8, "tavern", "west")
b.set(1, 2, 8, "tobacco:oak_aging_barrel", machine("east"), barrel_items([drink_item("whisky", 6)]))
b.entrance(4)
b.save("village/tavern")

# vineyard (plains)
b = Build(9, 4, 10, 4)
b.fill(0, 0, 0, 8, 0, 9, "grass_block", {"snowy": "false"})
for x in (1, 3, 5, 7):
    for z in range(2, 9):
        b.set(x, 0, z, "coarse_dirt")
        plant = "red_grape" if x < 4 else "white_grape"
        b.set(x, 1, z, "tobacco:trellis", {"plant": plant, "age": 3})
        b.set(x, 2, z, "tobacco:trellis", {"plant": plant, "age": 2})
b.set(0, 1, 1, "tobacco:screw_press", machine("south"))
b.chest(8, 1, 1, "vineyard")
b.entrance(4)
b.save("village/vineyard")

# ================================================================ standalone structures
# abandoned smokehouse (dark forest)
b = Build(9, 7, 7, 5)
b.fill(0, 0, 0, 8, 0, 6, "dark_oak_planks")
b.walls(0, 1, 0, 8, 4, 6, "dark_oak_planks")
b.fill(0, 5, 0, 8, 5, 6, "dark_oak_slab", {"type": "bottom", "waterlogged": "false"})
b.set(4, 1, 0, "air")
b.set(4, 2, 0, "air")
for x in (1, 3, 5, 7):
    b.set(x, 1, 5, "tobacco:drying_rack")
b.set(1, 1, 1, "tobacco:fermentation_barrel", machine("east"))
b.set(1, 1, 2, "tobacco:fermentation_barrel", machine("east"))
for (x, y, z) in ((2, 4, 2), (6, 4, 4), (7, 3, 1)):
    b.set(x, y, z, "cobweb")
b.chest(7, 1, 2, "smokehouse", "west")
b.save("abandoned_smokehouse")

# ruined factory (plains, badlands): broken machines to repair
b = Build(11, 6, 9, 6)
b.fill(0, 0, 0, 10, 0, 8, "stone_bricks")
b.walls(0, 1, 0, 10, 4, 8, "stone_bricks")
for _ in range(30):
    x, y, z = b.rnd.randint(0, 10), b.rnd.randint(2, 4), b.rnd.choice([0, 8])
    b.set(x, y, z, b.rnd.choice(["air", "cracked_stone_bricks", "mossy_stone_bricks"]))
b.set(5, 1, 0, "air")
b.set(5, 2, 0, "air")
for x in (2, 5, 8):
    b.set(x, 1, 6, "tobacco:broken_cigarette_machine", {"facing": "north", "repair": 0})
b.set(2, 1, 2, "tobacco:copper_cable", {d: "false" for d in ("north", "south", "east", "west", "up", "down")})
b.chest(9, 1, 2, "ruined_factory", "west")
b.save("ruined_factory")

# smugglers' boat (ocean surface)
b = Build(11, 5, 5, 7)
b.fill(1, 0, 1, 9, 0, 3, "spruce_planks")
b.walls(0, 1, 0, 10, 1, 4, "spruce_planks")
b.fill(1, 1, 1, 9, 1, 3, "air")
b.set(5, 1, 2, "spruce_fence", {"east": "false", "west": "false", "north": "false", "south": "false", "waterlogged": "false"})
b.fill(5, 2, 2, 5, 4, 2, "spruce_fence", {"east": "false", "west": "false", "north": "false", "south": "false", "waterlogged": "false"})
b.fill(4, 3, 2, 6, 4, 2, "white_wool")
b.chest(2, 1, 2, "smugglers_boat", "east")
b.set(8, 1, 2, "tobacco:keg", nbt=keg_nbt("aged_rum"))
b.save("smugglers_boat")

# crimson plantation (Nether)
b = Build(7, 4, 7, 8)
b.fill(0, 0, 0, 6, 0, 6, "nether_bricks")
b.fill(1, 0, 1, 5, 0, 5, "crimson_nylium")
b.set(3, 0, 3, "shroomlight")
b.walls(0, 1, 0, 6, 1, 6, "nether_brick_fence", {"east": "false", "west": "false", "north": "false", "south": "false", "waterlogged": "false"})
for x in range(1, 6):
    for z in range(1, 6):
        if (x, z) != (3, 3):
            b.set(x, 1, z, "tobacco:crimson_tobacco", {"age": b.rnd.randint(3, 7), "topped": "false"})
b.chest(3, 1, 3, "smokehouse")
b.save("crimson_plantation")

# clandestine distillery (swamp, dark forest)
b = Build(7, 6, 7, 9)
b.fill(0, 0, 0, 6, 0, 6, "mossy_cobblestone")
b.walls(0, 1, 0, 6, 3, 6, "spruce_planks")
b.fill(0, 4, 0, 6, 4, 6, "spruce_slab", {"type": "bottom", "waterlogged": "false"})
b.set(3, 1, 0, "air")
b.set(3, 2, 0, "air")
b.set(3, 1, 4, "campfire", {"facing": "south", "lit": "true", "signal_fire": "false", "waterlogged": "false"})
b.set(3, 2, 4, "tobacco:pot_still", machine("south"))
b.set(1, 1, 5, "tobacco:wooden_vat", machine("east"))
b.chest(5, 1, 5, "distillery", "west")
b.save("distillery")

# vaulted cellar under the plains: aged barrels; a ladder shaft leads up to the surface (origin is 7 blocks underground)
b = Build(7, 9, 11, 10)
b.fill(0, 0, 2, 6, 5, 10, "bricks", hollow=True)
for x in (1, 5):
    for z in range(4, 10, 2):
        b.set(x, 1, z, "tobacco:oak_aging_barrel", machine("east" if x == 1 else "west"),
              barrel_items([drink_item(b.rnd.choice(["red_wine", "white_wine", "whisky", "white_rum"]), b.rnd.randint(10, 40))
                            for _ in range(b.rnd.randint(2, 6))]))
b.set(3, 4, 6, "lantern", {"hanging": "true", "waterlogged": "false"})
b.chest(3, 1, 9, "vaulted_cellar", "north")
b.fill(2, 1, 0, 4, 8, 2, "bricks")
for y in range(1, 8):
    b.set(3, y, 1, "ladder", {"facing": "south", "waterlogged": "false"})
b.set(3, 1, 2, "air")
b.set(3, 2, 2, "air")
b.set(3, 8, 1, "spruce_trapdoor", {"facing": "south", "half": "top", "open": "false", "powered": "false", "waterlogged": "false"})
b.save("vaulted_cellar")

# pirate wreck (ocean floor)
b = Build(9, 5, 5, 11)
b.fill(1, 0, 1, 7, 0, 3, "dark_oak_planks")
b.walls(0, 1, 0, 8, 2, 4, "dark_oak_planks")
for _ in range(14):
    x, y, z = b.rnd.randint(0, 8), b.rnd.randint(1, 2), b.rnd.choice([0, 4])
    b.set(x, y, z, "water", {"level": 0})
b.fill(1, 1, 1, 7, 2, 3, "water", {"level": 0})
b.set(2, 1, 2, "tobacco:keg", nbt=keg_nbt("grog"))
b.set(6, 1, 2, "tobacco:keg", nbt=keg_nbt("aged_rum"))
b.set(4, 1, 2, "chest", {"facing": "south", "type": "single", "waterlogged": "true"}, {"id": "minecraft:chest", "LootTable": "tobacco:chests/pirate_wreck"})
b.save("pirate_wreck")

# GameTest template
Build(3, 3, 3).save("empty")
print("structures written to", OUT)
