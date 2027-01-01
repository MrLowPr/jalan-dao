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
                                          "SpawnData": {"entity": {"id": "minecraft:" + mob}}})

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
    b = Build(11, 10, 11)
    b.fill(1, 0, 1, 9, 0, 9, "stone_bricks")
    b.air(0, 1, 0, 10, 9, 10)
    b.fill(3, 0, 3, 7, 0, 7, "polished_andesite")
    b.set(5, 0, 5, "chiseled_stone_bricks")
    for x in (2, 8):
        for z in (2, 8):
            b.fill(x, 1, z, x, 4, z, "stripped_mangrove_log", axis="y")
    for i in range(2, 9):
        for x, z, axis in ((i, 2, "x"), (i, 8, "x"), (2, i, "z"), (8, i, "z")):
            b.set(x, 5, z, "stripped_mangrove_log", axis=axis)
    b.roof(0, 0, 10, 10, 6, layers=4)
    for x in (3, 7):
        b.lantern(x, 4, 2, hanging=True)
        b.lantern(x, 4, 8, hanging=True)
        b.set(x, 5, 2, "stripped_mangrove_log", axis="x")
    for i in range(3, 8):
        b.set(i, 1, 8, "mangrove_fence")
        if i != 5:
            b.set(2, 1, i, "mangrove_fence")
            b.set(8, 1, i, "mangrove_fence")
    b.mat(5, 1, 5)
    b.chest(4, 1, 7, "paviliun")
    b.set(3, 1, 3, "jalandao:quest_board")
    b.set(7, 1, 7, "jalandao:alchemy_furnace")
    for x, z in ((1, 1), (9, 1), (1, 9), (9, 9)):
        b.set(x, 0, z, "grass_block", snowy=False)
        b.set(x, 1, z, "jalandao:spirit_grass")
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
    b.spawner(3, 1, 17, "skeleton")
    b.spawner(9, 1, 13, "zombie")
    b.chest(6, 1, 19, "makam")
    b.set(6, 1, 12, "jalandao:seal_remnant", dormant=False)
    b.chest(2, 1, 19, "makam_kecil")
    b.chest(10, 1, 19, "makam_kecil")
    for x, y, z in ((2, 5, 10), (10, 5, 10), (2, 5, 19), (10, 5, 19), (6, 5, 12), (4, 4, 19), (10, 4, 16)):
        b.set(x, y, z, "cobweb")
    b.save("makam_kuno")


# ---------- 4. Halaman Sekte ----------
def sekte(taman=False):
    b = Build(33, 17, 33)
    b.fill(0, 0, 0, 32, 0, 32, "grass_block", snowy=False)
    b.air(0, 1, 0, 32, 16, 32)
    b.fill(3, 0, 3, 29, 0, 19, "smooth_stone")
    b.fill(14, 0, 0, 18, 0, 19, "polished_andesite")
    b.fill(10, 0, 8, 22, 0, 14, "polished_andesite")
    b.fill(15, 0, 10, 17, 0, 12, "chiseled_stone_bricks")

    # tembok keliling
    for i in range(33):
        for x, z in ((i, 0), (i, 32), (0, i), (32, i)):
            b.fill(x, 1, z, x, 3, z, "calcite")
            b.set(x, 0, z, "stone_bricks")
            b.set(x, 4, z, "dark_prismarine_slab", type="bottom", waterlogged=False)
    for i in range(0, 33, 8):
        for x, z in ((i, 0), (i, 32), (0, i), (32, i)):
            b.fill(x, 1, z, x, 4, z, "stripped_mangrove_log", axis="y")
            b.lantern(x, 5, z)

    # gerbang (paifang)
    b.air(13, 1, 0, 19, 8, 0)
    for x in (12, 20):
        b.fill(x, 1, 0, x, 7, 0, "stripped_mangrove_log", axis="y")
    b.fill(12, 6, 0, 20, 6, 0, "stripped_mangrove_log", axis="x")
    b.fill(15, 7, 0, 17, 7, 0, "gold_block")
    b.roof(10, 0, 22, 2, 8, layers=2)
    b.lantern(14, 5, 0, hanging=True)
    b.lantern(18, 5, 0, hanging=True)

    # aula utama di belakang, lantainya dinaikkan satu blok
    b.fill(7, 1, 20, 25, 1, 30, "stone_bricks")
    b.fill(8, 1, 21, 24, 1, 29, "mangrove_planks")
    for x in range(14, 19):
        b.set(x, 1, 19, "stone_brick_stairs", facing="south", half="bottom", shape="straight", waterlogged=False)
    for x in (8, 12, 20, 24):
        for z in (21, 29):
            b.fill(x, 2, z, x, 7, z, "stripped_mangrove_log", axis="y")
    for x in range(8, 25):
        b.fill(x, 2, 30, x, 6, 30, "calcite")
        b.set(x, 7, 21, "stripped_mangrove_log", axis="x")
        b.set(x, 7, 29, "stripped_mangrove_log", axis="x")
    for z in range(22, 29):
        for x in (8, 24):
            b.fill(x, 2, z, x, 3, z, "calcite")
            b.set(x, 7, z, "stripped_mangrove_log", axis="z")
    b.roof(6, 19, 26, 31, 8, layers=3)
    b.fill(11, 11, 23, 21, 11, 27, "mangrove_planks")
    b.roof(10, 22, 22, 28, 12)
    for x in (10, 14, 18, 22):
        b.lantern(x, 6, 21, hanging=True)
        b.set(x, 7, 21, "stripped_mangrove_log", axis="x")
    b.set(16, 2, 28, "jalandao:spirit_vein_core")
    for x, z in ((16, 26), (13, 24), (19, 24), (13, 27), (19, 27)):
        b.mat(x, 2, z)
    b.chest(10, 2, 29, "sekte_pusaka", facing="north")
    b.chest(22, 2, 29, "sekte", facing="north")
    b.fill(15, 2, 29, 17, 2, 29, "bookshelf")

    # sudut alkimia (barat)
    b.fill(3, 0, 3, 9, 0, 7, "bricks")
    for x in (3, 9):
        for z in (3, 7):
            b.fill(x, 1, z, x, 3, z, "stripped_mangrove_log", axis="y")
    b.roof(2, 2, 10, 8, 4)
    b.set(5, 1, 4, "water_cauldron", level=3)
    b.set(7, 1, 4, "cauldron")
    b.set(6, 1, 4, "brewing_stand", has_bottle_0=False, has_bottle_1=False, has_bottle_2=False)
    b.chest(4, 1, 6, "sekte")

    # kebun herba (timur)
    b.fill(23, 0, 3, 29, 0, 8, "grass_block", snowy=False)
    for x in range(23, 30):
        b.set(x, 0, 5, "water", level=0)
        for z in (3, 4, 6, 7):
            if (x + z) % 2 == 0:
                b.set(x, 1, z, "jalandao:spirit_grass")

    for x, z in ((5, 13), (27, 13), (3, 24), (29, 24)):
        b.cherry_tree(x, 1, z)
    for x, z in ((12, 5), (20, 5), (12, 17), (20, 17)):
        b.set(x, 1, z, "stone_brick_wall", up=True, north="none", south="none", east="none", west="none",
              waterlogged=False)
        b.lantern(x, 2, z)
    b.set(16, 1, 11, "jalandao:seal_demon", dormant=False)
    b.set(11, 1, 2, "jalandao:quest_board")
    murid = ((7, 12), (25, 12), (9, 17), (23, 16), (23, 10))
    if taman:
        halaman_sejuk(b)
        murid = ((12, 9), (20, 9), (9, 18), (23, 18), (20, 15))
    for x, y, z, kind in ((13, 1, 2, "penjaga"), (19, 1, 2, "penjaga"), (murid[0][0], 1, murid[0][1], "murid_luar"),
                          (murid[1][0], 1, murid[1][1], "murid_luar"), (murid[2][0], 1, murid[2][1], "murid_luar"),
                          (murid[3][0], 1, murid[3][1], "murid_dalam"), (murid[4][0], 1, murid[4][1], "murid_dalam"),
                          (12, 2, 25, "tetua"), (20, 2, 25, "ketua_sekte"), (6, 1, 5, "tabib")):
        b.npc(x, y, z, kind)
    b.save("sekte_sejuk" if taman else "sekte")


def halaman_sejuk(b):
    """Pelataran taman untuk sekte Central Plains: rumput, kolam kembar, jalan batu, dan pohon rindang."""
    # lantai batu diganti rumput, sisakan jalan utama dan pelataran segel
    b.fill(1, 0, 1, 31, 0, 18, "grass_block", snowy=False)
    b.fill(3, 0, 3, 9, 0, 7, "bricks")
    b.fill(14, 0, 0, 18, 0, 19, "smooth_stone")
    b.fill(13, 0, 9, 19, 0, 13, "polished_andesite")
    b.fill(15, 0, 10, 17, 0, 12, "chiseled_stone_bricks")
    for x in range(23, 30):
        b.set(x, 0, 5, "water", level=0)
    # pohon lama berdiri di tempat kolam: dihapus dulu
    for x0 in (3, 25):
        b.air(x0, 1, 11, x0 + 4, 8, 15)

    # kolam kembar berbingkai giok
    for x1, x2 in ((3, 11), (21, 29)):
        b.fill(x1, 0, 10, x2, 0, 16, "smooth_quartz")
        b.fill(x1 + 1, 0, 11, x2 - 1, 0, 15, "water", level=0)
        # batu pijakan melintasi kolam
        for x in range(x1 + 1, x2, 2):
            b.set(x, 0, 13, "smooth_quartz")

    # tiang lentera di sepanjang jalan
    for z in (3, 7, 16):
        for x in (13, 19):
            b.set(x, 1, z, "stone_brick_wall", up=True, north="none", south="none", east="none", west="none",
                  waterlogged=False)
            b.lantern(x, 2, z)

    # rumpun rumput spirit
    rng = random.Random(8)
    for x in range(2, 31):
        for z in range(2, 19):
            if b.get((x, 0, z)) == "minecraft:grass_block" and b.get((x, 1, z)) == "minecraft:air" and rng.random() < 0.18:
                b.set(x, 1, z, "jalandao:spirit_grass")

    # pohon rindang di sudut dan tepi tembok
    for x, z in ((11, 6), (21, 6), (3, 19), (29, 19), (3, 27), (29, 27), (3, 22), (29, 22)):
        b.cherry_tree(x, 1, z)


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
