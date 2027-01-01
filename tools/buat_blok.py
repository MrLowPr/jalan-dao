#!/usr/bin/env python3
"""Blok khusus struktur: satu daftar untuk kode Java, tekstur, model, tag, dan nama.

Blok-blok ini tidak punya resep dan tidak menjatuhkan apa pun saat dihancurkan.
Jalankan dari akar repo: python3 tools/buat_blok.py
"""
import json
import pathlib
import random

ROOT = pathlib.Path(__file__).resolve().parent.parent
RES = ROOT / "src/main/resources"
ASSETS = RES / "assets/jalandao"
JAVA = ROOT / "src/main/java/com/mrlowpr/jalandao/registry/StructureBlocks.java"

# id: (jenis, corak, warna, nama Indonesia, nama Inggris, blok bawaan yang digantikan, bahan)
BLOCKS = {}


def add(bid, kind, style, color, ind, eng, replaces=(), mat="stone"):
    BLOCKS[bid] = dict(kind=kind, style=style, color=color, id_name=ind, en_name=eng, replaces=replaces, mat=mat)


# batu dan dinding
add("dao_bricks", "cube", "brick", (138, 146, 150), "Bata Dao", "Dao Bricks", ["stone_bricks"])
add("cracked_dao_bricks", "cube", "cracked", (130, 137, 142), "Bata Dao Retak", "Cracked Dao Bricks", ["cracked_stone_bricks"])
add("mossy_dao_bricks", "cube", "mossy", (128, 140, 132), "Bata Dao Berlumut", "Mossy Dao Bricks", ["mossy_stone_bricks"])
add("carved_dao_stone", "cube", "carved", (142, 150, 156), "Batu Dao Berukir", "Carved Dao Stone", ["chiseled_stone_bricks"])
add("dao_brick_stairs", "stairs:dao_bricks", "brick", None, "Tangga Bata Dao", "Dao Brick Stairs", ["stone_brick_stairs"])
add("dao_brick_wall", "wall:dao_bricks", "brick", None, "Tembok Bata Dao", "Dao Brick Wall", ["stone_brick_wall"])
add("polished_dao_stone", "cube", "smooth", (150, 156, 164), "Batu Dao Halus", "Polished Dao Stone", ["polished_andesite"])
add("courtyard_stone", "cube", "smooth", (176, 178, 172), "Lantai Pelataran", "Courtyard Stone", ["smooth_stone"])
add("courtyard_slab", "slab:courtyard_stone", "smooth", None, "Lempeng Pelataran", "Courtyard Slab", ["smooth_stone_slab"])
add("cloud_wall", "cube", "plaster", (226, 224, 214), "Dinding Awan Putih", "White Cloud Wall", ["calcite"])
add("jade_slate", "cube", "carved", (190, 226, 208), "Giok Putih", "White Jade", ["smooth_quartz"])
add("night_bricks", "cube", "brick", (58, 58, 72), "Bata Malam", "Night Bricks", ["deepslate_bricks"])
add("cracked_night_bricks", "cube", "cracked", (54, 54, 66), "Bata Malam Retak", "Cracked Night Bricks", ["cracked_deepslate_bricks"])
add("night_tiles", "cube", "checker", (50, 50, 64), "Ubin Malam", "Night Tiles", ["deepslate_tiles"])
add("night_stone", "cube", "smooth", (66, 64, 80), "Batu Malam", "Night Stone", ["polished_deepslate"])
add("carved_night_stone", "cube", "carved", (70, 66, 88), "Batu Malam Berukir", "Carved Night Stone", ["chiseled_deepslate"])
add("seal_obsidian", "glow10", "cracked", (52, 24, 84), "Obsidian Segel", "Sealing Obsidian", ["crying_obsidian"])
add("sun_bricks", "cube", "brick", (216, 188, 128), "Bata Matahari", "Sun Bricks", ["smooth_sandstone"])
add("sun_pillar", "cube", "grooved", (206, 176, 116), "Tiang Matahari", "Sun Pillar", ["cut_sandstone"])
add("carved_sun_stone", "cube", "carved", (222, 192, 122), "Batu Matahari Berukir", "Carved Sun Stone", ["chiseled_sandstone"])
add("marsh_bricks", "cube", "brick", (124, 100, 80), "Bata Rawa", "Marsh Bricks", ["mud_bricks"])
add("marsh_earth", "cube", "carved", (112, 88, 70), "Tanah Rawa Berukir", "Carved Marsh Earth", ["packed_mud"])
add("alchemy_floor", "cube", "checker", (148, 80, 62), "Lantai Alkimia", "Alchemy Floor", ["bricks"])
add("gilded_plaque", "cube", "carved", (222, 176, 52), "Plakat Emas Sekte", "Gilded Sect Plaque", ["gold_block"], "metal")
add("foundation_stone", "cube", "cracked", (104, 104, 108), "Batu Fondasi", "Foundation Stone", ["stone"])
add("foundation_earth", "cube", "plaster", (110, 82, 58), "Tanah Fondasi", "Foundation Earth", ["dirt"], "soil")
add("spirit_soil", "soil", "soil", (86, 150, 108), "Tanah Spirit", "Spirit Soil", ["grass_block"], "soil")

# genteng atap: blok, tangga, lempeng
ROOFS = [
    ("jade_tile", (38, 112, 104), "Genteng Giok", "Jade Roof Tile", ["dark_prismarine"]),
    ("crimson_tile", (150, 46, 40), "Genteng Merah", "Crimson Roof Tile", ["mangrove"]),
    ("blossom_tile", (206, 124, 146), "Genteng Persik", "Blossom Roof Tile", ["cherry"]),
    ("night_tile", (44, 46, 68), "Genteng Malam", "Night Roof Tile", ["deepslate_tile"]),
    ("sun_tile", (196, 148, 66), "Genteng Matahari", "Sun Roof Tile", ["sandstone"]),
    ("marsh_tile", (100, 92, 62), "Genteng Rawa", "Marsh Roof Tile", ["mud_brick"]),
]
for bid, color, ind, eng, names in ROOFS:
    base = names[0]
    add(bid, "cube", "roof", color, ind, eng, names + (["mud_bricks_roof"] if base == "mud_brick" else []))
    add(bid + "_stairs", "stairs:" + bid, "roof", None, "Tangga " + ind, eng + " Stairs", [base + "_stairs"])
    add(bid + "_slab", "slab:" + bid, "roof", None, "Lempeng " + ind, eng + " Slab", [base + "_slab"])

# kayu
for bid, color, ind, eng, old, style in [
    ("crimson_planks", (146, 62, 52), "Papan Merah", "Crimson Planks", "mangrove_planks", "planks"),
    ("blossom_planks", (222, 164, 158), "Papan Persik", "Blossom Planks", "cherry_planks", "planks"),
    ("pine_planks", (110, 80, 52), "Papan Pinus Salju", "Snow Pine Planks", "spruce_planks", "planks"),
    ("bamboo_floor", (196, 180, 92), "Papan Bambu Spirit", "Spirit Bamboo Planks", "bamboo_planks", "planks"),
    ("bamboo_weave", (184, 164, 78), "Anyaman Bambu Spirit", "Spirit Bamboo Weave", "bamboo_mosaic", "checker"),
]:
    add(bid, "cube", style, color, ind, eng, [old], "wood")
for bid, color, ind, eng, old in [
    ("crimson_pillar", (164, 44, 36), "Pilar Merah", "Crimson Pillar", "stripped_mangrove_log"),
    ("blossom_pillar", (216, 148, 150), "Pilar Persik", "Blossom Pillar", "stripped_cherry_wood"),
    ("blossom_trunk", (74, 44, 52), "Batang Persik Spirit", "Spirit Blossom Trunk", "cherry_log"),
    ("pine_pillar", (72, 52, 36), "Pilar Pinus Salju", "Snow Pine Pillar", "spruce_log"),
    ("bamboo_pillar", (132, 160, 70), "Pilar Bambu Spirit", "Spirit Bamboo Pillar", "bamboo_block"),
    ("mangrove_pillar", (96, 70, 46), "Pilar Rawa", "Marsh Pillar", "mangrove_log"),
    ("oak_pillar", (170, 134, 80), "Pilar Kayu Leluhur", "Ancestral Wood Pillar", "stripped_oak_log"),
]:
    add(bid, "pillar", "grooved", color, ind, eng, [old], "wood")
add("crimson_fence", "fence:crimson_planks", "planks", None, "Pagar Merah", "Crimson Fence", ["mangrove_fence"], "wood")

# hiasan dan perabot
add("dao_lantern", "lantern15", "lantern", (250, 190, 80), "Lentera Dao", "Dao Lantern", ["lantern"], "metal")
add("soul_dao_lantern", "lantern10", "lantern", (96, 220, 226), "Lentera Arwah", "Soul Dao Lantern", ["soul_lantern"], "metal")
add("spirit_leaves", "leaves", "leaves", (232, 158, 190), "Daun Persik Spirit", "Spirit Blossom Leaves", ["cherry_leaves"], "plant")
add("ancient_web", "web", "web", (214, 214, 222), "Jaring Kuno", "Ancient Web", ["cobweb"], "plant")
add("spirit_crystal", "cluster", "crystal", (126, 208, 240), "Kristal Spirit", "Spirit Crystal", ["amethyst_cluster"])
add("scroll_shelf", "column", "shelf", (128, 90, 56), "Rak Gulungan", "Scroll Shelf", ["bookshelf"], "wood")
add("alchemy_furnace", "column", "furnace", (140, 108, 62), "Tungku Alkimia Kuno", "Ancient Alchemy Furnace",
    ["cauldron", "water_cauldron", "brewing_stand"], "metal")
add("quest_board", "cube", "board", (140, 96, 56), "Papan Quest", "Quest Board", [], "wood")
add("dao_chest", "chest", "chest", (132, 66, 44), "Peti Dao", "Dao Chest", ["chest"], "wood")

# blok bawaan -> blok khusus, dipakai buat_struktur.py (air, udara, dan spawner tetap bawaan)
REPLACE = {"minecraft:" + old: "jalandao:" + bid for bid, b in BLOCKS.items() for old in b["replaces"]}


# ---------- tekstur ----------
def shade(c, d):
    return tuple(max(0, min(255, v + d)) for v in c[:3]) + (255,)


def texture(style, color, part="side", seed=0):
    from PIL import Image
    rnd = random.Random(seed)
    img = Image.new("RGBA", (16, 16))

    def px(x, y, d=0, c=None):
        img.putpixel((x, y), shade(c or color, d + rnd.randint(-6, 6)))

    for x in range(16):
        for y in range(16):
            edge = x in (0, 15) or y in (0, 15)
            if style in ("brick", "cracked", "mossy"):
                row = y // 4
                seam = y % 4 == 3 or (x + (4 if row % 2 else 0)) % 8 == 7
                px(x, y, -34 if seam else 14 if y % 4 == 0 else 0)
            elif style == "roof":
                # sisik genteng melengkung, berbaris selang-seling
                row, shift = y // 4, (y // 4 % 2) * 4
                u = (x + shift) % 8
                curve = (0, 1, 2, 2, 2, 2, 1, 0)[u]
                dy = y % 4
                px(x, y, -40 if dy == curve + 1 or (u == 0 and dy < 2) else 28 if dy == curve else 0)
            elif style == "planks":
                px(x, y, -36 if y % 5 == 4 or (x == (y // 5 * 7 + 3) % 16) else (8 if (x * 3 + y) % 11 == 0 else 0))
            elif style == "grooved":
                if part == "end":
                    ring = max(abs(x - 7.5), abs(y - 7.5))
                    px(x, y, -30 if edge else 22 if int(ring) % 3 == 0 else 34)
                elif y in (1, 14):
                    px(x, y, 0, (214, 170, 66))  # gelang emas
                else:
                    px(x, y, (-24, -8, 10, 18, 8, -8)[x % 6])
            elif style == "smooth":
                px(x, y, -30 if edge else 16 if x == 1 or y == 1 else 0)
            elif style == "plaster":
                px(x, y, rnd.choice((0, 0, 0, -12, 8)))
            elif style == "checker":
                px(x, y, -40 if x % 8 == 7 or y % 8 == 7 else (14 if (x // 8 + y // 8) % 2 else -8))
            elif style == "carved":
                d = max(abs(x - 7.5), abs(y - 7.5))
                ring = abs((x - 7.5) ** 2 + (y - 7.5) ** 2 - 20) < 6
                px(x, y, -36 if edge or int(d) == 6 else 34 if ring or (x in (7, 8) and 5 <= y <= 10) else 0)
            elif style == "soil":
                if part == "top":
                    px(x, y, rnd.choice((0, 10, -12, 24)))
                elif part == "bottom" or y > 3 + (x * 5 % 3):
                    px(x, y, rnd.choice((0, -10, 8)), (108, 82, 60))
                else:
                    px(x, y, rnd.choice((0, -10, 12)))
            elif style == "leaves":
                if rnd.random() > 0.18:
                    px(x, y, rnd.choice((-46, -18, 0, 20, 44)))
            elif style == "web":
                if x == y or x + y == 15 or x in (7, 8) and y % 2 == 0 or int(((x - 7.5) ** 2 + (y - 7.5) ** 2) ** .5) in (3, 6):
                    px(x, y)
            elif style == "crystal":
                for cx, top, w in ((8, 1, 2), (3, 7, 1), (12, 5, 1)):
                    if abs(x - cx) <= min(w, (y - top) // 2) and y >= top:
                        px(x, y, 60 if x < cx else -10)
            elif style == "lantern":
                frame = x % 5 == 0 or y % 7 == 0
                px(x, y, 0 if not frame else 0, (86, 62, 44) if frame else color)
            elif style == "shelf":
                if part != "side":
                    px(x, y, -30 if edge else 0)
                elif y % 5 == 0 or edge:
                    px(x, y, -20)
                else:
                    scroll = ((226, 214, 178), (170, 60, 52), (222, 208, 170), (66, 110, 130))[(x // 3 + y // 5) % 4]
                    px(x, y, -30 if x % 3 == 0 else 0, scroll)
            elif style == "board":
                paper = any(x0 <= x <= x0 + 4 and y0 <= y <= y0 + 5 for x0, y0 in ((2, 2), (9, 3), (5, 9)))
                if paper:
                    px(x, y, -40 if y % 2 == 0 and x % 5 else 0, (226, 214, 178))
                else:
                    px(x, y, -34 if edge else (8 if y % 5 == 0 else -6))
            elif style == "furnace":
                if part == "top":
                    r = (x - 7.5) ** 2 + (y - 7.5) ** 2
                    px(x, y, 0, (70, 220, 190) if r < 12 else (60, 46, 30) if r < 24 else color)
                elif part == "side" and 5 <= x <= 10 and 8 <= y <= 12:
                    px(x, y, 0, (250, 140, 40) if y > 9 else (60, 30, 20))
                else:
                    px(x, y, 30 if y in (2, 14) else -30 if edge else 0)
            elif style == "chest":
                band = x in (2, 3, 12, 13) or y in (0, 15)
                c = (214, 170, 66) if band else color
                if part == "front" and 6 <= x <= 9 and 5 <= y <= 10:
                    c = (190, 232, 214) if 7 <= x <= 8 and 6 <= y <= 9 else (214, 170, 66)
                px(x, y, -26 if y == 4 and part != "top" else 0, c)
    return img


# ---------- model ----------
def write(path, data):
    path.parent.mkdir(parents=True, exist_ok=True)
    path.write_text(json.dumps(data, indent=2, ensure_ascii=False) + "\n")


def tex_name(bid):
    """Tangga, lempeng, pagar, dan tembok memakai tekstur blok induknya."""
    kind = BLOCKS[bid]["kind"]
    return kind.split(":")[1] if ":" in kind else bid


def assets():
    tex_dir = ASSETS / "textures/block"
    for i, (bid, b) in enumerate(BLOCKS.items()):
        kind = b["kind"].split(":")[0]
        if ":" not in b["kind"]:
            parts = {"pillar": ["side", "end"], "soil": ["side", "top", "bottom"], "column": ["side", "top"],
                     "chest": ["side", "top", "front"]}.get(kind, ["side"])
            for part in parts:
                suffix = "" if part == "side" else "_" + part
                texture(b["style"], b["color"], part, 100 + i).save(tex_dir / (bid + suffix + ".png"))
        t = "jalandao:block/" + tex_name(bid)
        m = "jalandao:block/" + bid
        models = {}
        state = {"variants": {"": {"model": m}}}
        item = {"parent": m}
        three = {"bottom": t, "top": t, "side": t}
        if kind in ("cube", "glow10"):
            models[""] = {"parent": "minecraft:block/cube_all", "textures": {"all": t}}
        elif kind == "pillar":
            models[""] = {"parent": "minecraft:block/cube_column", "textures": {"side": t, "end": t + "_end"}}
            state = {"variants": {"axis=y": {"model": m}, "axis=x": {"model": m, "x": 90, "y": 90},
                                  "axis=z": {"model": m, "x": 90}}}
        elif kind == "soil":
            models[""] = {"parent": "minecraft:block/cube_bottom_top",
                          "textures": {"side": t, "top": t + "_top", "bottom": t + "_bottom"}}
        elif kind == "column":
            models[""] = {"parent": "minecraft:block/cube_column", "textures": {"side": t, "end": t + "_top"}}
        elif kind == "chest":
            models[""] = {"parent": "minecraft:block/orientable",
                          "textures": {"side": t, "top": t + "_top", "front": t + "_front"}}
            state = {"variants": {f"facing={f}": {"model": m, "y": y} for f, y in
                                  (("north", 0), ("east", 90), ("south", 180), ("west", 270))}}
        elif kind == "slab":
            models[""] = {"parent": "minecraft:block/slab", "textures": three}
            models["_top"] = {"parent": "minecraft:block/slab_top", "textures": three}
            state = {"variants": {"type=bottom": {"model": m}, "type=top": {"model": m + "_top"},
                                  "type=double": {"model": t}}}
        elif kind == "stairs":
            models[""] = {"parent": "minecraft:block/stairs", "textures": three}
            models["_inner"] = {"parent": "minecraft:block/inner_stairs", "textures": three}
            models["_outer"] = {"parent": "minecraft:block/outer_stairs", "textures": three}
            variants = {}
            for facing, base in (("east", 0), ("south", 90), ("west", 180), ("north", 270)):
                for half in ("bottom", "top"):
                    for shape in ("straight", "inner_left", "inner_right", "outer_left", "outer_right"):
                        turn = base
                        if half == "bottom" and shape.endswith("left"):
                            turn -= 90
                        if half == "top" and shape.endswith("right"):
                            turn += 90
                        v = {"model": m + ("" if shape == "straight" else "_" + shape.split("_")[0])}
                        if half == "top":
                            v["x"] = 180
                        if turn % 360:
                            v["y"] = turn % 360
                        if "x" in v or "y" in v:
                            v["uvlock"] = True
                        variants[f"facing={facing},half={half},shape={shape}"] = v
            state = {"variants": variants}
        elif kind == "fence":
            models["_post"] = {"parent": "minecraft:block/fence_post", "textures": {"texture": t}}
            models["_side"] = {"parent": "minecraft:block/fence_side", "textures": {"texture": t}}
            models["_inventory"] = {"parent": "minecraft:block/fence_inventory", "textures": {"texture": t}}
            parts = [{"apply": {"model": m + "_post"}}]
            for side, y in (("north", 0), ("east", 90), ("south", 180), ("west", 270)):
                parts.append({"when": {side: "true"}, "apply": {"model": m + "_side", "y": y, "uvlock": True}})
            state = {"multipart": parts}
            item = {"parent": m + "_inventory"}
        elif kind == "wall":
            for suffix, parent in (("_post", "template_wall_post"), ("_side", "template_wall_side"),
                                   ("_tall", "template_wall_side_tall"), ("_inventory", "wall_inventory")):
                models[suffix] = {"parent": "minecraft:block/" + parent, "textures": {"wall": t}}
            parts = [{"when": {"up": "true"}, "apply": {"model": m + "_post"}}]
            for height, suffix in (("low", "_side"), ("tall", "_tall")):
                for side, y in (("north", 0), ("east", 90), ("south", 180), ("west", 270)):
                    parts.append({"when": {side: height}, "apply": {"model": m + suffix, "y": y, "uvlock": True}})
            state = {"multipart": parts}
            item = {"parent": m + "_inventory"}
        elif kind.startswith("lantern"):
            models[""] = {"parent": "minecraft:block/template_lantern", "render_type": "minecraft:cutout",
                          "textures": {"lantern": t}}
            models["_hanging"] = {"parent": "minecraft:block/template_hanging_lantern", "render_type": "minecraft:cutout",
                                  "textures": {"lantern": t}}
            state = {"variants": {"hanging=false": {"model": m}, "hanging=true": {"model": m + "_hanging"}}}
        elif kind == "leaves":
            models[""] = {"parent": "minecraft:block/leaves", "render_type": "minecraft:cutout_mipped",
                          "textures": {"all": t}}
        elif kind in ("web", "cluster"):
            models[""] = {"parent": "minecraft:block/cross", "render_type": "minecraft:cutout", "textures": {"cross": t}}
            item = {"parent": "minecraft:item/generated", "textures": {"layer0": t}}
            if kind == "cluster":
                turns = {"up": {}, "down": {"x": 180}, "north": {"x": 90}, "south": {"x": 90, "y": 180},
                         "east": {"x": 90, "y": 90}, "west": {"x": 90, "y": 270}}
                state = {"variants": {f"facing={f}": {"model": m, **r} for f, r in turns.items()}}
        else:
            raise ValueError(kind)
        for suffix, model in models.items():
            write(ASSETS / f"models/block/{bid}{suffix}.json", model)
        write(ASSETS / f"models/item/{bid}.json", item)
        write(ASSETS / f"blockstates/{bid}.json", state)


def tags_and_names():
    def tag(name, ids):
        # digabung dengan isi lama (bijih batu spirit, urat spirit), jangan ditimpa
        path = RES / f"data/minecraft/tags/{name}.json"
        values = json.loads(path.read_text())["values"] if path.exists() else []
        values += [v for v in ("jalandao:" + i for i in ids) if v not in values]
        write(path, {"replace": False, "values": values})

    by = lambda *mats: [i for i, b in BLOCKS.items() if b["mat"] in mats]
    tag("blocks/mineable/pickaxe", by("stone", "metal"))
    tag("blocks/mineable/axe", by("wood"))
    tag("blocks/mineable/shovel", by("soil"))
    # supaya pagar dan tembok menyambung, dan rumput spirit bisa tumbuh di tanah spirit
    tag("blocks/wooden_fences", [i for i, b in BLOCKS.items() if b["kind"].startswith("fence")])
    tag("blocks/walls", [i for i, b in BLOCKS.items() if b["kind"].startswith("wall")])
    tag("blocks/dirt", ["spirit_soil"])
    for name, key in (("id_id", "id_name"), ("en_us", "en_name")):
        path = ASSETS / f"lang/{name}.json"
        data = json.loads(path.read_text())
        for bid, b in BLOCKS.items():
            data["block.jalandao." + bid] = b[key]
        data["container.jalandao.dao_chest"] = BLOCKS["dao_chest"][key]
        write(path, data)


# ---------- Java ----------
def java():
    hardness = {"stone": ("4.0f", "8.0f", "STONE"), "metal": ("4.0f", "8.0f", "METAL"), "wood": ("3.0f", "5.0f", "WOOD"),
                "soil": ("1.0f", "1.0f", "GRAVEL"), "plant": ("0.5f", "0.5f", "GRASS")}
    lines = []
    for bid, b in BLOCKS.items():
        kind, _, parent = b["kind"].partition(":")
        strength, blast, sound = hardness[b["mat"]]
        p = f"props({strength}, {blast}, SoundType.{sound})"
        if kind in ("cube", "column", "soil"):
            make = f"new Block({p})"
        elif kind == "glow10":
            make = f"new Block({p}.lightLevel(s -> 10))"
        elif kind == "pillar":
            make = f"new RotatedPillarBlock({p})"
        elif kind == "slab":
            make = f"new SlabBlock({p})"
        elif kind == "stairs":
            make = f"new StairBlock(() -> {parent.upper()}.get().defaultBlockState(), {p})"
        elif kind == "fence":
            make = f"new FenceBlock({p})"
        elif kind == "wall":
            make = f"new WallBlock({p})"
        elif kind.startswith("lantern"):
            make = f"new LanternBlock({p}.noOcclusion().lightLevel(s -> {kind[7:]}))"
        elif kind == "leaves":
            make = (f"new LeavesBlock({p}.noOcclusion().isSuffocating((s, l, x) -> false)"
                    ".isViewBlocking((s, l, x) -> false))")
        elif kind == "web":
            make = f"new WebBlock({p}.noCollission())"
        elif kind == "cluster":
            make = f"new AmethystClusterBlock(7, 3, {p}.noOcclusion().lightLevel(s -> 5))"
        elif kind == "chest":
            make = f"new DaoChestBlock({p})"
        lines.append(f'    public static final RegistryObject<Block> {bid.upper()} = add("{bid}", () -> {make});')
    JAVA.write_text('''package com.mrlowpr.jalandao.registry;

import com.mrlowpr.jalandao.block.DaoChestBlock;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraftforge.registries.RegistryObject;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;

/**
 * Blok khusus bangunan Jalan Dao. DIBUAT OLEH tools/buat_blok.py, jangan diubah dengan tangan.
 * Tidak ada resep, dan tidak menjatuhkan apa pun saat dihancurkan.
 */
public final class StructureBlocks {
    public static final List<RegistryObject<Block>> ALL = new ArrayList<>();

''' + "\n".join(lines) + '''

    private StructureBlocks() {}

    private static BlockBehaviour.Properties props(float strength, float blast, SoundType sound) {
        return BlockBehaviour.Properties.of().strength(strength, blast).sound(sound).noLootTable();
    }

    private static RegistryObject<Block> add(String name, Supplier<Block> supplier) {
        RegistryObject<Block> block = ModContent.block(name, supplier);
        ALL.add(block);
        return block;
    }

    /** Memuat kelas ini supaya semua blok ikut terdaftar. */
    static void load() {}
}
''')


if __name__ == "__main__":
    assets()
    tags_and_names()
    java()
    print(len(BLOCKS), "blok khusus")
