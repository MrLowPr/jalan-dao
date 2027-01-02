#!/usr/bin/env python3
"""Membuat file struktur (.nbt) Jalan Dao. Jalankan dari akar repo: python3 tools/buat_struktur.py"""
import gzip
import pathlib
import random
import struct
import sys

sys.path.insert(0, str(pathlib.Path(__file__).resolve().parent))
sys.dont_write_bytecode = True
from buat_blok import REPLACE  # noqa: E402

OUT = pathlib.Path(__file__).resolve().parent.parent / "src/main/resources/data/jalandao/structures"


# ---------- penulis NBT ----------
def _str(s):
    b = s.encode()
    return struct.pack(">H", len(b)) + b


def _payload(v):
    """(id tag, isi) untuk nilai Python: int, float (double), str, list, dict."""
    if isinstance(v, bool):
        return 1, struct.pack(">b", v)
    if isinstance(v, int):
        return 3, struct.pack(">i", v)
    if isinstance(v, float):
        return 6, struct.pack(">d", v)
    if isinstance(v, str):
        return 8, _str(v)
    if isinstance(v, list):
        items = [_payload(x) for x in v]
        kind = items[0][0] if items else 0
        return 9, bytes([kind]) + struct.pack(">i", len(items)) + b"".join(p for _, p in items)
    out = b""
    for key, val in v.items():
        kind, data = _payload(val)
        out += bytes([kind]) + _str(key) + data
    return 10, out + b"\0"


# hanya ini yang tetap bawaan: udara, air, dan spawner makam
KEEP = {"minecraft:air", "minecraft:water", "minecraft:spawner"}


# ---------- pembangun ----------
class Build:
    def __init__(self, sx, sy, sz):
        self.size = (sx, sy, sz)
        self.blocks = {}
        self.entities = []

    def npc(self, x, y, z, kind):
        """NPC yang berdiri di atas lantai pada blok (x, y, z)."""
        self.entities.append({"pos": [x + 0.5, float(y), z + 0.5], "blockPos": [x, y, z],
                              "nbt": {"id": "jalandao:cultivator", "Kind": kind}})

    def set(self, x, y, z, name, nbt=None, **props):
        sx, sy, sz = self.size
        assert 0 <= x < sx and 0 <= y < sy and 0 <= z < sz, (x, y, z, name)
        if ":" not in name:
            name = "minecraft:" + name
        self.blocks[(x, y, z)] = (name, {k: str(v).lower() for k, v in props.items()}, nbt)

    def get(self, pos):
        return self.blocks.get(pos, (None, {}, None))[0]

    def fill(self, x1, y1, z1, x2, y2, z2, name, **props):
        for x in range(x1, x2 + 1):
            for y in range(y1, y2 + 1):
                for z in range(z1, z2 + 1):
                    self.set(x, y, z, name, **props)

    def air(self, x1, y1, z1, x2, y2, z2):
        self.fill(x1, y1, z1, x2, y2, z2, "air")

    def chest(self, x, y, z, loot, facing="north"):
        self.set(x, y, z, "chest", nbt={"id": "jalandao:dao_chest", "LootTable": "jalandao:chests/" + loot},
                 facing=facing, type="single", waterlogged=False)

    def spawner(self, x, y, z, mob):
        self.set(x, y, z, "spawner", nbt={"id": "minecraft:mob_spawner",
                                          "SpawnData": {"entity": {"id": mob}}})

    def mat(self, x, y, z):
        self.set(x, y, z, "jalandao:meditation_mat")

    def lantern(self, x, y, z, hanging=False, soul=False):
        self.set(x, y, z, "soul_lantern" if soul else "lantern", hanging=hanging, waterlogged=False)

    def leaves(self, x, y, z):
        if (x, y, z) not in self.blocks or self.get((x, y, z)) == "minecraft:air":
            self.set(x, y, z, "cherry_leaves", persistent=True, distance=1, waterlogged=False)

    def cherry_tree(self, x, y, z):
        for dy in range(4):
            self.set(x, y + dy, z, "cherry_log", axis="y")
        for dy, r in ((2, 2), (3, 2), (4, 1)):
            for dx in range(-r, r + 1):
                for dz in range(-r, r + 1):
                    if abs(dx) + abs(dz) <= r + (r > 1):
                        self.leaves(x + dx, y + dy, z + dz)

    def roof(self, x1, z1, x2, z2, y, tiles="dark_prismarine", layers=None):
        """Atap bertingkat: tiap lapis anak tangga mengecil satu blok, sudut bawahnya melengkung ke atas."""
        layer = 0
        while x1 <= x2 and z1 <= z2 and (layers is None or layer < layers):
            yy = y + layer
            last = x2 - x1 < 2 or z2 - z1 < 2 or (layers is not None and layer == layers - 1)
            if last:
                self.fill(x1, yy, z1, x2, yy, z2, tiles + "_slab", type="bottom", waterlogged=False)
                break
            stairs = dict(half="bottom", shape="straight", waterlogged=False)
            for x in range(x1 + 1, x2):
                self.set(x, yy, z1, tiles + "_stairs", facing="south", **stairs)
                self.set(x, yy, z2, tiles + "_stairs", facing="north", **stairs)
            for z in range(z1 + 1, z2):
                self.set(x1, yy, z, tiles + "_stairs", facing="east", **stairs)
                self.set(x2, yy, z, tiles + "_stairs", facing="west", **stairs)
            for x in (x1, x2):
                for z in (z1, z2):
                    self.set(x, yy, z, tiles + "s" if tiles.endswith("brick") else tiles)
                    if layer == 0:
                        self.set(x, yy + 1, z, tiles + "_slab", type="bottom", waterlogged=False)
            x1, z1, x2, z2, layer = x1 + 1, z1 + 1, x2 - 1, z2 - 1, layer + 1

    def connect(self):
        """Jigsaw menaruh blok apa adanya, jadi sambungan pagar harus dihitung di sini."""
        sides = {"north": (0, 0, -1), "south": (0, 0, 1), "west": (-1, 0, 0), "east": (1, 0, 0)}
        for pos, (name, props, nbt) in list(self.blocks.items()):
            if not name.endswith("_fence"):
                continue
            for side, d in sides.items():
                other = self.get(tuple(a + b for a, b in zip(pos, d)))
                solid = other is not None and not any(k in other for k in
                                                      ("air", "lantern", "slab", "stairs", "mat", "grass_", "leaves"))
                props[side] = "true" if solid else "false"
            props["waterlogged"] = "false"

    def balik(self):
        """Mencerminkan utara-selatan, termasuk arah hadap blok dan NPC."""
        last = self.size[2] - 1
        swap = {"north": "south", "south": "north"}
        flipped = {}
        for (x, y, z), (name, props, nbt) in self.blocks.items():
            props = dict(props)
            if "facing" in props:
                props["facing"] = swap.get(props["facing"], props["facing"])
            if "north" in props:
                props["north"], props["south"] = props["south"], props["north"]
            flipped[(x, y, last - z)] = (name, props, nbt)
        self.blocks = flipped
        for npc in self.entities:
            npc["pos"][2] = last + 1 - npc["pos"][2]
            npc["blockPos"][2] = last - npc["blockPos"][2]

    def save(self, name):
        self.connect()
        palette, index, blocks = [], {}, []
        for pos in sorted(self.blocks, key=lambda p: (p[1], p[2], p[0])):
            block, props, nbt = self.blocks[pos]
            # semua blok bangunan bawaan diganti blok khusus Jalan Dao
            block = REPLACE.get(block, block)
            assert block.startswith("jalandao:") or block in KEEP, "blok bawaan tanpa pengganti: " + block
            key = (block, tuple(sorted(props.items())))
            if key not in index:
                index[key] = len(palette)
                entry = {"Name": block}
                if props:
                    entry["Properties"] = dict(sorted(props.items()))
                palette.append(entry)
            item = {"state": index[key], "pos": list(pos)}
            if nbt:
                item["nbt"] = nbt
            blocks.append(item)
        root = {"DataVersion": 3465, "size": list(self.size), "palette": palette, "blocks": blocks, "entities": self.entities}
        kind, data = _payload(root)
        OUT.mkdir(parents=True, exist_ok=True)
        (OUT / (name + ".nbt")).write_bytes(gzip.compress(bytes([kind]) + _str("") + data, mtime=0))
        print(name, self.size, len(blocks), "blok")


# ---------- 1. Paviliun Meditasi ----------
def paviliun():
    """Ting segi delapan beratap susun dua: terbuka tanpa dinding, di atas lantai batu berpagar."""
    b = Build(11, 13, 11)

    def segi8(dx, dz, r):
        return max(abs(dx), abs(dz)) <= r and abs(dx) + abs(dz) <= r + r // 2

    def atap(r, y):
        for dx in range(-r, r + 1):
            for dz in range(-r, r + 1):
                if not segi8(dx, dz, r) or segi8(dx, dz, r - 1):
                    continue
                if abs(dx) == abs(dz) or not segi8(dx, dz, r) or (abs(dx) + abs(dz) == r + r // 2 and min(abs(dx), abs(dz)) > 0):
                    b.set(5 + dx, y, 5 + dz, "dark_prismarine")
                else:
                    facing = ("south" if dz < 0 else "north") if abs(dz) >= abs(dx) else ("east" if dx < 0 else "west")
                    b.set(5 + dx, y, 5 + dz, "dark_prismarine_stairs", facing=facing, half="bottom",
                          shape="straight", waterlogged=False)

    b.air(0, 1, 0, 10, 12, 10)
    for dx in range(-5, 6):
        for dz in range(-5, 6):
            if segi8(dx, dz, 5):
                b.set(5 + dx, 0, 5 + dz, "stone_bricks" if not segi8(dx, dz, 3) else "polished_andesite")
    b.set(5, 0, 5, "chiseled_stone_bricks")
    tiang = [(9, 3), (9, 7), (1, 3), (1, 7), (3, 1), (7, 1), (3, 9), (7, 9)]
    for x, z in tiang:
        b.fill(x, 1, z, x, 4, z, "stripped_mangrove_log", axis="y")
    # pagar rendah di sisi-sisinya, satu sisi dibiarkan terbuka sebagai pintu masuk
    for i in range(4, 7):
        b.set(i, 1, 9, "mangrove_fence")
        b.set(1, 1, i, "mangrove_fence")
        b.set(9, 1, i, "mangrove_fence")
    for x, z in ((2, 2), (8, 2), (2, 8), (8, 8)):
        b.set(x, 1, z, "mangrove_fence")
    atap(5, 5)
    atap(4, 6)
    # leher di antara dua atap: atap atas sengaja lebih kecil supaya susunannya terlihat
    for x, z in ((3, 3), (7, 3), (3, 7), (7, 7)):
        b.fill(x, 6, z, x, 8, z, "stripped_mangrove_log", axis="y")
    atap(3, 9)
    atap(2, 10)
    b.fill(4, 10, 4, 6, 10, 6, "dark_prismarine")
    b.fill(4, 11, 4, 6, 11, 6, "dark_prismarine_slab", type="bottom", waterlogged=False)
    b.set(5, 11, 5, "dark_prismarine")
    b.set(5, 12, 5, "gold_block")
    for x, z in ((5, 1), (5, 9), (1, 5), (9, 5)):
        b.lantern(x, 4, z, hanging=True)
        b.set(x, 5, z, "dark_prismarine")
    b.mat(5, 1, 5)
    b.chest(4, 1, 7, "paviliun")
    b.set(3, 1, 3, "jalandao:quest_board")
    b.set(7, 1, 7, "jalandao:alchemy_furnace")
    b.npc(7, 1, 4, "pengembara")
    b.save("paviliun")

# ---------- 2. Altar Urat Spirit ----------
def altar():
    b = Build(13, 9, 13)
    rnd = random.Random(11)
    for x in range(13):
        for z in range(13):
            r2 = (x - 6) ** 2 + (z - 6) ** 2
            if r2 <= 38:
                b.set(x, 0, z, rnd.choice(["deepslate_bricks", "deepslate_bricks", "cracked_deepslate_bricks",
                                           "deepslate_tiles"]))
                b.air(x, 1, z, x, 8, z)
    for i, (x, z) in enumerate(((6, 1), (10, 2), (11, 6), (10, 10), (6, 11), (2, 10), (1, 6), (2, 2))):
        h = 4 if i % 2 else 5
        b.fill(x, 1, z, x, h - 1, z, "polished_deepslate")
        b.set(x, 2, z, "jalandao:deepslate_spirit_stone_ore")
        b.set(x, h, z, "chiseled_deepslate")
        b.lantern(x, h + 1, z, soul=True)
    # inti urat di tengah, dikelilingi empat matras
    b.fill(5, 0, 5, 7, 0, 7, "crying_obsidian")
    b.set(6, 1, 6, "jalandao:spirit_vein_core")
    for x, z in ((6, 4), (6, 8), (4, 6), (8, 6)):
        b.mat(x, 1, z)
    for x, z in ((4, 4), (8, 4), (4, 8), (8, 8)):
        b.set(x, 1, z, "amethyst_cluster", facing="up", waterlogged=False)
    b.chest(6, 1, 9, "altar")
    b.set(6, 1, 3, "jalandao:seal_tiger", dormant=False)
    b.npc(9, 1, 9, "pertapa")
    b.save("altar_urat")


# ---------- 3. Makam Kultivator Kuno ----------
def makam():
    # lapis y=8 sejajar permukaan tanah; ruang makam 8 blok di bawahnya
    b = Build(13, 13, 21)
    rnd = random.Random(23)

    def bata():
        return rnd.choice(["stone_bricks", "stone_bricks", "mossy_stone_bricks", "cracked_stone_bricks"])

    def kotak(x1, y1, z1, x2, y2, z2):
        for x in range(x1, x2 + 1):
            for y in range(y1, y2 + 1):
                for z in range(z1, z2 + 1):
                    b.set(x, y, z, bata())

    kotak(1, 0, 9, 11, 6, 20)
    b.air(2, 1, 10, 10, 5, 19)
    # lorong tangga turun dari permukaan
    for k in range(1, 9):
        y = 9 - k
        kotak(4, max(0, y - 1), k, 8, min(8, y + 4), k)
        b.air(5, y + 1, k, 7, y + 3, k)
        for x in (5, 6, 7):
            b.set(x, y, k, "stone_brick_stairs", facing="north", half="bottom", shape="straight", waterlogged=False)
    b.air(5, 1, 9, 7, 3, 9)
    # gerbang penanda di permukaan
    kotak(4, 8, 0, 8, 8, 0)
    for x in (4, 8):
        b.fill(x, 9, 0, x, 11, 0, "polished_andesite")
    for x in range(3, 10):
        b.set(x, 12, 0, "deepslate_tile_slab", type="bottom", waterlogged=False)
    b.air(5, 9, 0, 7, 11, 0)
    b.lantern(5, 11, 0, hanging=True, soul=True)
    b.lantern(7, 11, 0, hanging=True, soul=True)
    # isi ruang makam
    for x in (3, 9):
        for z in (11, 15, 18):
            b.fill(x, 1, z, x, 5, z, "chiseled_stone_bricks")
            if z != 18:
                b.lantern(x, 5, z + 1, hanging=True, soul=True)
    b.fill(5, 1, 15, 7, 1, 17, "smooth_quartz")
    b.fill(5, 2, 15, 7, 2, 17, "smooth_stone_slab", type="bottom", waterlogged=False)
    b.spawner(3, 1, 17, "jalandao:duwu_mang")
    b.spawner(9, 1, 13, "jalandao:fenglan")
    b.chest(6, 1, 19, "makam")
    b.set(6, 1, 12, "jalandao:seal_remnant", dormant=False)
    b.chest(2, 1, 19, "makam_kecil")
    b.chest(10, 1, 19, "makam_kecil")
    for x, y, z in ((2, 5, 10), (10, 5, 10), (2, 5, 19), (10, 5, 19), (6, 5, 12), (4, 4, 19), (10, 4, 16)):
        b.set(x, y, z, "cobweb")
    b.save("makam_kuno")


# ---------- 4. Halaman Sekte ----------
def balai(b, x1, z1, x2, z2, y, dinding=True, lapis=3):
    """Balai berlantai satu: umpak, tiang merah tiap empat blok, dinding belakang dan samping, atap genteng."""
    b.fill(x1, y, z1, x2, y, z2, "stone_bricks")
    b.fill(x1 + 1, y, z1 + 1, x2 - 1, y, z2 - 1, "mangrove_planks")
    xs = sorted(set(range(x1 + 1, x2, 4)) | {x2 - 1})
    for x in xs:
        for z in (z1 + 1, z2 - 1):
            b.fill(x, y + 1, z, x, y + 5, z, "stripped_mangrove_log", axis="y")
    if dinding:
        for x in range(x1 + 1, x2):
            if x not in xs:
                b.fill(x, y + 1, z2 - 1, x, y + 4, z2 - 1, "calcite")
        for z in range(z1 + 2, z2 - 1):
            for x in (x1 + 1, x2 - 1):
                b.fill(x, y + 1, z, x, y + 2, z, "calcite")
    for x in range(x1 + 1, x2):
        for z in (z1 + 1, z2 - 1):
            b.set(x, y + 5, z, "stripped_mangrove_log", axis="x")
    for z in range(z1 + 2, z2 - 1):
        for x in (x1 + 1, x2 - 1):
            b.set(x, y + 5, z, "stripped_mangrove_log", axis="z")
    b.roof(x1, z1, x2, z2, y + 6, layers=lapis)
    for x in xs:
        b.lantern(x, y + 4, z1, hanging=True)
        b.set(x, y + 5, z1, "stripped_mangrove_log", axis="x")


def menara(b, cx, cz, lonceng):
    """Menara lonceng (timur) atau menara genderang (barat), dua tingkat."""
    b.fill(cx - 3, 0, cz - 3, cx + 3, 0, cz + 3, "stone_bricks")
    for x in (cx - 2, cx + 2):
        for z in (cz - 2, cz + 2):
            b.fill(x, 1, z, x, 9, z, "stripped_mangrove_log", axis="y")
    b.roof(cx - 3, cz - 3, cx + 3, cz + 3, 5, layers=1)
    b.fill(cx - 2, 5, cz - 2, cx + 2, 5, cz + 2, "mangrove_planks")
    b.roof(cx - 3, cz - 3, cx + 3, cz + 3, 10, layers=4)
    if lonceng:
        b.fill(cx, 8, cz, cx, 9, cz, "stripped_mangrove_log", axis="y")
        b.set(cx, 7, cz, "gold_block")
    else:
        b.fill(cx - 1, 6, cz, cx + 1, 7, cz, "mangrove_planks")


def sekte(taman=False):
    """Kompleks berporos tengah: gerbang gunung, menara lonceng dan genderang, balai penjaga,
    pelataran utama dengan balai samping, aula utama, lalu paviliun kitab di belakang."""
    b = Build(49, 18, 65)
    b.fill(0, 0, 0, 48, 0, 64, "grass_block", snowy=False)
    b.air(0, 1, 0, 48, 17, 64)

    # tembok keliling, dan dua tembok dalam dengan pintu samping
    def tembok(x, z):
        b.fill(x, 1, z, x, 3, z, "calcite")
        b.set(x, 0, z, "stone_bricks")
        b.set(x, 4, z, "dark_prismarine_slab", type="bottom", waterlogged=False)
    for i in range(49):
        tembok(i, 0)
        tembok(i, 64)
    for i in range(65):
        tembok(0, i)
        tembok(48, i)
    for x in range(1, 48):
        if x not in (6, 7, 8, 40, 41, 42) and not 16 <= x <= 32:
            tembok(x, 19)
        if x not in (5, 6, 7, 41, 42, 43) and not 12 <= x <= 36:
            tembok(x, 40)
    for x in (0, 16, 32, 48):
        for z in (0, 19, 40, 64):
            b.fill(x, 1, z, x, 4, z, "stripped_mangrove_log", axis="y")
            b.lantern(x, 5, z)

    # jalan poros
    b.fill(22, 0, 0, 26, 0, 53, "polished_andesite")

    # 1. gerbang gunung dan pelataran depan
    b.air(20, 1, 0, 28, 8, 0)
    for x in (19, 29):
        b.fill(x, 1, 0, x, 7, 0, "stripped_mangrove_log", axis="y")
    b.fill(19, 6, 0, 29, 6, 0, "stripped_mangrove_log", axis="x")
    b.fill(23, 7, 0, 25, 7, 0, "gold_block")
    b.roof(17, 0, 31, 2, 8, layers=2)
    for x in (21, 27):
        b.lantern(x, 5, 0, hanging=True)
    menara(b, 8, 9, lonceng=False)
    menara(b, 40, 9, lonceng=True)
    for z in (5, 10, 14):
        for x in (20, 28):
            b.set(x, 1, z, "stone_brick_wall", up=True, north="none", south="none", east="none", west="none",
                  waterlogged=False)
            b.lantern(x, 2, z)
    b.set(18, 1, 3, "jalandao:quest_board")

    # 2. balai penjaga: bisa dilewati lewat tengah
    balai(b, 16, 16, 32, 23, 0, dinding=False)
    b.fill(22, 0, 16, 26, 0, 23, "polished_andesite")
    for x in (18, 30):
        b.fill(x, 1, 19, x, 1, 20, "chiseled_stone_bricks")

    # 3. pelataran utama
    b.fill(15, 0, 25, 33, 0, 39, "smooth_stone")
    b.fill(22, 0, 24, 26, 0, 40, "polished_andesite")
    b.fill(23, 0, 29, 25, 0, 31, "chiseled_stone_bricks")
    b.set(24, 1, 30, "jalandao:seal_demon", dormant=False)
    b.set(24, 1, 36, "cauldron")
    if taman:
        b.fill(15, 0, 25, 21, 0, 39, "grass_block", snowy=False)
        b.fill(27, 0, 25, 33, 0, 39, "grass_block", snowy=False)
        for x1 in (15, 28):
            b.fill(x1, 0, 27, x1 + 5, 0, 36, "smooth_quartz")
            b.fill(x1 + 1, 0, 28, x1 + 4, 0, 35, "water", level=0)
            for x in (x1 + 1, x1 + 3):
                b.set(x, 0, 32, "smooth_quartz")
        rng = random.Random(8)
        for x in range(14, 35):
            for z in range(24, 40):
                if b.get((x, 0, z)) == "minecraft:grass_block" and rng.random() < 0.3:
                    b.set(x, 1, z, "jalandao:spirit_grass")
    else:
        # lapangan latihan: tonggak kayu berjajar
        for x in (17, 20, 28, 31):
            for z in (28, 32, 36):
                b.fill(x, 1, z, x, 2, z, "stripped_oak_log", axis="y")

    # balai alkimia (barat) dan asrama murid (timur)
    balai(b, 2, 25, 12, 37, 0, lapis=4)
    for z in (28, 31, 34):
        b.set(4, 1, z, "jalandao:alchemy_furnace")
    b.chest(4, 1, 35, "sekte")
    balai(b, 36, 25, 46, 37, 0, lapis=4)
    for z in (28, 31, 34):
        for x in (40, 43):
            b.mat(x, 1, z)

    # 4. aula utama, beratap susun dua
    balai(b, 12, 42, 36, 53, 1)
    for x in range(22, 27):
        b.set(x, 1, 41, "stone_brick_stairs", facing="south", half="bottom", shape="straight", waterlogged=False)
    b.fill(22, 2, 52, 26, 5, 52, "calcite")
    b.fill(17, 10, 45, 31, 11, 50, "mangrove_planks")
    b.roof(15, 43, 33, 52, 12, layers=5)
    b.set(24, 2, 51, "jalandao:spirit_vein_core")
    for x, z in ((24, 49), (19, 46), (29, 46), (19, 49), (29, 49)):
        b.mat(x, 2, z)
    # pintu belakang aula ke bagian kitab
    b.air(14, 2, 52, 16, 4, 52)

    # 5. paviliun kitab di belakang, dua tingkat
    balai(b, 16, 54, 32, 63, 0, lapis=1)
    b.fill(18, 6, 56, 30, 6, 61, "mangrove_planks")
    for x in (18, 24, 30):
        for z in (56, 61):
            b.fill(x, 7, z, x, 9, z, "stripped_mangrove_log", axis="y")
    b.roof(16, 54, 32, 63, 10, layers=4)
    b.fill(19, 1, 61, 29, 3, 61, "bookshelf")
    b.fill(20, 7, 60, 28, 8, 60, "bookshelf")
    b.chest(18, 1, 60, "sekte_pusaka", facing="north")
    b.chest(30, 1, 60, "sekte", facing="north")

    # kebun herba (barat belakang)
    b.fill(3, 0, 44, 11, 0, 60, "grass_block", snowy=False)
    b.fill(3, 0, 52, 11, 0, 52, "water", level=0)
    for x in range(3, 12):
        for z in range(44, 61):
            if z != 52 and (x + z) % 2 == 0:
                b.set(x, 1, z, "jalandao:spirit_grass")

    # kolam dan pondok meditasi (timur belakang)
    b.fill(37, 0, 44, 46, 0, 61, "smooth_quartz")
    b.fill(38, 0, 45, 45, 0, 60, "water", level=0)
    paviliun_kecil(b, 42, 52, 0, 2)
    b.fill(37, 0, 52, 39, 0, 52, "polished_andesite")
    b.mat(42, 1, 52)

    # pohon peneduh
    pohon = [(3, 3), (45, 3), (14, 12), (34, 12), (3, 22), (45, 22), (14, 62), (34, 62), (3, 62), (45, 62)]
    if taman:
        pohon += [(13, 27), (35, 27), (13, 38), (35, 38), (3, 15), (45, 15)]
    for x, z in pohon:
        b.cherry_tree(x, 1, z)

    for x, y, z, kind in ((21, 1, 2, "penjaga"), (27, 1, 2, "penjaga"), (18, 1, 10, "murid_luar"),
                          (30, 1, 10, "murid_luar"), (20, 1, 26, "murid_luar"), (28, 1, 38, "murid_dalam"),
                          (41, 1, 31, "murid_dalam"), (20, 2, 47, "tetua"), (24, 2, 47, "ketua_sekte"),
                          (6, 1, 31, "tabib")):
        b.npc(x, y, z, kind)
    # kuil Tionghoa menghadap selatan: balik supaya gerbang ada di sisi selatan
    b.balik()
    b.save("sekte_sejuk" if taman else "sekte")


# ---------- 5. Perkemahan tempat lahir ----------
# tiang, lantai, hiasan lantai, atap, fondasi
LAHIR = {
    "bamboo": ("bamboo_block", "bamboo_planks", "bamboo_mosaic", "mangrove", "dirt"),
    "peach": ("cherry_log", "cherry_planks", "stripped_cherry_wood", "cherry", "dirt"),
    "snow": ("spruce_log", "spruce_planks", "polished_andesite", "deepslate_tile", "stone"),
    "desert": ("cut_sandstone", "smooth_sandstone", "chiseled_sandstone", "sandstone", "sandstone"),
    "swamp": ("mangrove_log", "mud_bricks", "packed_mud", "mud_brick", "dirt"),
    "plains": ("stripped_oak_log", "stone_bricks", "chiseled_stone_bricks", "dark_prismarine", "dirt"),
}


def lahir(nama, tiang, lantai, hias, atap, fondasi):
    """Lapis 0 di bawah tanah (peti harta), lapis 1 lantai."""
    b = Build(9, 8, 9)
    b.fill(0, 0, 0, 8, 0, 8, fondasi)
    b.fill(0, 1, 0, 8, 1, 8, lantai)
    b.air(0, 2, 0, 8, 7, 8)
    for x, z in ((1, 1), (7, 1), (1, 7), (7, 7)):
        if tiang.endswith(("log", "block")):
            b.fill(x, 2, z, x, 4, z, tiang, axis="y")
        else:
            b.fill(x, 2, z, x, 4, z, tiang)
    b.roof(0, 0, 8, 8, 5, tiles=atap, layers=3)
    for x in (2, 6):
        b.lantern(x, 4, 1, hanging=True)
        b.set(x, 5, 1, lantai)
    b.mat(4, 2, 4)
    b.set(1, 2, 4, "jalandao:quest_board")
    b.set(7, 2, 4, "jalandao:alchemy_furnace")
    b.chest(4, 2, 7, "lahir/" + nama)
    # harta tersembunyi: satu ubin lantai yang coraknya berbeda
    b.set(2, 1, 6, hias)
    b.chest(2, 0, 6, "harta/" + nama)
    b.save("lahir_" + nama)


# ---------- pulau melayang ----------
def pulau(b, cx, cz, radius, top, seed):
    """Daratan berbentuk kerucut terbalik; permukaannya pada lapis `top`."""
    rnd = random.Random(seed)
    for x in range(b.size[0]):
        for z in range(b.size[2]):
            d = ((x - cx) ** 2 + (z - cz) ** 2) ** 0.5 + rnd.uniform(-0.7, 0.7)
            if d > radius:
                continue
            depth = int((1 - d / radius) ** 0.7 * (top - 1)) + rnd.randint(0, 1)
            depth = max(1, min(top, depth))
            b.set(x, top, z, "grass_block", snowy=False)
            for k in range(1, depth + 1):
                b.set(x, top - k, z, "dirt" if k <= 2 else "stone")
            if d < radius - 2 and rnd.random() < 0.05:
                b.set(x, top + 1, z, "jalandao:spirit_grass")


def paviliun_kecil(b, cx, cz, y, half):
    b.fill(cx - half, y, cz - half, cx + half, y, cz + half, "polished_andesite")
    for x in (cx - half, cx + half):
        for z in (cz - half, cz + half):
            b.fill(x, y + 1, z, x, y + 4, z, "stripped_mangrove_log", axis="y")
    b.air(cx - half + 1, y + 1, cz - half + 1, cx + half - 1, y + 4, cz + half - 1)
    b.roof(cx - half - 1, cz - half - 1, cx + half + 1, cz + half + 1, y + 5, layers=4)
    for x in (cx - half + 1, cx + half - 1):
        b.lantern(x, y + 4, cz - half, hanging=True)
        b.set(x, y + 5, cz - half, "stripped_mangrove_log", axis="x")


def pulau_sekte():
    b = Build(39, 30, 39)
    top = 17
    pulau(b, 19, 19, 19, top, 71)
    paviliun_kecil(b, 19, 24, top, 6)
    for z in range(3, 18):
        for x in (18, 19, 20):
            b.set(x, top, z, "smooth_stone")
    for z in (5, 11, 17):
        for x in (16, 22):
            b.fill(x, top + 1, z, x, top + 3, z, "chiseled_stone_bricks")
            b.lantern(x, top + 4, z)
    b.cherry_tree(8, top + 1, 15)
    b.cherry_tree(30, top + 1, 13)
    b.cherry_tree(9, top + 1, 28)
    b.mat(19, top + 1, 27)
    b.chest(16, top + 1, 28, "sekte_pusaka")
    b.chest(22, top + 1, 28, "sekte")
    b.npc(19, top + 1, 25, "ketua_sekte")
    b.npc(16, top + 1, 22, "tetua")
    b.npc(22, top + 1, 22, "murid_dalam")
    b.npc(17, top + 1, 7, "penjaga")
    b.npc(21, top + 1, 7, "penjaga")
    b.npc(12, top + 1, 18, "pendekar")
    b.npc(27, top + 1, 18, "murid_dalam")
    b.save("pulau_sekte")


def pulau_roh():
    b = Build(27, 24, 27)
    top = 13
    pulau(b, 13, 13, 13, top, 5)
    # mata air roh di tengah, berbingkai giok
    b.fill(10, top, 10, 16, top, 16, "smooth_quartz")
    b.fill(11, top, 11, 15, top, 15, "water")
    b.set(13, top, 13, "jalandao:spirit_vein_core")
    b.air(10, top + 1, 10, 16, top + 5, 16)
    for x, z in ((8, 8), (18, 8), (8, 18), (18, 18)):
        b.fill(x, top + 1, z, x, top + 5, z, "chiseled_stone_bricks")
        b.lantern(x, top + 6, z, soul=True)
    for x, z in ((13, 9), (13, 17), (9, 13), (17, 13)):
        b.mat(x, top + 1, z)
    b.cherry_tree(6, top + 1, 14)
    b.chest(13, top + 1, 20, "altar")
    b.npc(13, top + 1, 19, "pertapa")
    b.npc(20, top + 1, 13, "peri_teratai")
    b.save("pulau_roh")


def pulau_kecil():
    b = Build(15, 16, 15)
    top = 8
    pulau(b, 7, 7, 7, top, 12)
    b.cherry_tree(7, top + 1, 7)
    b.mat(7, top + 1, 4)
    b.chest(9, top + 1, 7, "makam_kecil")
    b.npc(4, top + 1, 7, "pemetik_herba")
    b.save("pulau_kecil")


if __name__ == "__main__":
    for nama, bahan in LAHIR.items():
        lahir(nama, *bahan)
    paviliun()
    altar()
    makam()
    sekte()
    sekte(taman=True)
    pulau_sekte()
    pulau_roh()
    pulau_kecil()
