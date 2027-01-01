#!/usr/bin/env python3
"""
Menggambar (lewat kode, orisinal) pengganti tekstur bawaan yang paling sering terlihat, plus nama baru.
Tekstur diletakkan di assets/minecraft sehingga menimpa milik game selama mod terpasang.
"""
import json
import pathlib
import random

from PIL import Image, ImageDraw

ASSETS = pathlib.Path(__file__).resolve().parent.parent / "src/main/resources/assets/minecraft"
TEX = ASSETS / "textures"


def put(path, img):
    target = TEX / path
    target.parent.mkdir(parents=True, exist_ok=True)
    img.save(target)


def noise(base, spread, seed, size=(16, 16)):
    rnd = random.Random(seed)
    img = Image.new("RGBA", size)
    for x in range(size[0]):
        for y in range(size[1]):
            v = rnd.randint(-spread, spread)
            img.putpixel((x, y), tuple(max(0, min(255, c + v)) for c in base) + (255,))
    return img


def strokes(img, color, count, length, seed, dx=1, dy=0):
    """Goresan kuas pendek, ciri gambar tinta."""
    rnd = random.Random(seed)
    w, h = img.size
    for _ in range(count):
        x, y = rnd.randrange(w), rnd.randrange(h)
        for i in range(rnd.randint(1, length)):
            img.putpixel(((x + i * dx) % w, (y + i * dy) % h), color + (255,))
    return img


def blocks():
    dirt = strokes(noise((124, 92, 70), 9, 1), (96, 68, 56), 14, 3, 2)
    put("block/dirt.png", dirt)
    top = strokes(noise((158, 158, 158), 12, 3), (190, 190, 190), 22, 3, 4, 1, 1)
    put("block/grass_block_top.png", top)
    side = dirt.copy()
    overlay = Image.new("RGBA", (16, 16), (0, 0, 0, 0))
    rnd = random.Random(5)
    for x in range(16):
        drop = rnd.choice([2, 3, 3, 4, 5])
        for y in range(drop):
            g = 150 + rnd.randint(-18, 30)
            overlay.putpixel((x, y), (g, g, g, 255))
            side.putpixel((x, y), (70 + rnd.randint(-8, 8), 140 + rnd.randint(-10, 14), 108, 255))
    put("block/grass_block_side.png", side)
    put("block/grass_block_side_overlay.png", overlay)

    stone = strokes(strokes(noise((118, 128, 134), 6, 6), (98, 108, 118), 9, 6, 7), (146, 156, 158), 6, 4, 8)
    put("block/stone.png", stone)
    cobble = noise((112, 122, 128), 8, 9)
    d = ImageDraw.Draw(cobble)
    for x, y, r in ((3, 3, 3), (11, 2, 3), (7, 8, 4), (1, 11, 3), (13, 10, 3), (8, 15, 3)):
        d.ellipse([x - r, y - r, x + r, y + r], outline=(70, 80, 90, 255))
    put("block/cobblestone.png", cobble)
    put("block/sand.png", strokes(noise((218, 198, 150), 6, 10), (196, 172, 126), 10, 5, 11))
    put("block/gravel.png", strokes(noise((128, 124, 124), 22, 12), (84, 84, 92), 18, 2, 13))
    deep = strokes(noise((62, 66, 80), 6, 14), (44, 48, 62), 16, 5, 15, 0, 1)
    put("block/deepslate.png", deep)
    put("block/deepslate_top.png", strokes(noise((66, 70, 84), 7, 16), (46, 50, 64), 12, 4, 17, 1, 1))

    logs = {"oak": ((96, 64, 58), (196, 150, 118)), "birch": ((206, 204, 192), (214, 188, 150)),
            "spruce": ((58, 48, 58), (150, 112, 96))}
    for i, (wood, (bark, core)) in enumerate(logs.items()):
        dark = tuple(c * 2 // 3 for c in bark)
        put(f"block/{wood}_log.png", strokes(noise(bark, 7, 20 + i), dark, 14, 7, 30 + i, 0, 1))
        ring = noise(bark, 6, 40 + i)
        d = ImageDraw.Draw(ring)
        d.rectangle([2, 2, 13, 13], fill=core + (255,))
        for k in (4, 6):
            d.ellipse([k, k, 15 - k, 15 - k], outline=dark + (255,))
        put(f"block/{wood}_log_top.png", ring)
    planks = strokes(noise((168, 106, 84), 6, 50), (140, 84, 70), 20, 6, 51)
    d = ImageDraw.Draw(planks)
    for y in (3, 7, 11, 15):
        d.line([(0, y), (15, y)], fill=(104, 62, 56, 255))
    put("block/oak_planks.png", planks)

    for i, wood in enumerate(("oak", "birch", "spruce")):
        leaf = Image.new("RGBA", (16, 16), (0, 0, 0, 0))
        rnd = random.Random(60 + i)
        d = ImageDraw.Draw(leaf)
        for _ in range(34):
            x, y, g = rnd.randrange(16), rnd.randrange(16), rnd.randint(110, 205)
            d.ellipse([x - 2, y - 1, x + 2, y + 1], fill=(g, g, g, 255))
            d.point((x, y), fill=(g - 45, g - 45, g - 45, 255))
        put(f"block/{wood}_leaves.png", leaf)
    grass = Image.new("RGBA", (16, 16), (0, 0, 0, 0))
    d = ImageDraw.Draw(grass)
    rnd = random.Random(70)
    for x in range(1, 16, 2):
        g = rnd.randint(140, 205)
        d.line([(x, 15), (x + rnd.randint(-3, 3), rnd.randint(3, 10))], fill=(g, g, g, 255))
    put("block/grass.png", grass)


def box(d, u, v, w, h, depth, color, seed):
    """Mewarnai enam sisi satu kotak model sesuai tata letak UV."""
    rnd = random.Random(seed)
    for x, y, fw, fh, shade in ((u + depth, v, w, depth, 14), (u + depth + w, v, w, depth, -22),
                                (u, v + depth, depth, h, -10), (u + depth, v + depth, w, h, 0),
                                (u + depth + w, v + depth, depth, h, -10), (u + 2 * depth + w, v + depth, w, h, -16)):
        for px in range(x, x + fw):
            for py in range(y, y + fh):
                n = rnd.randint(-6, 6) + shade
                d.point((px, py), fill=tuple(max(0, min(255, c + n)) for c in color) + (255,))


def mobs():
    # jiangshi: mayat hidup berjubah pejabat dengan kertas jimat di dahi
    img = Image.new("RGBA", (64, 64), (0, 0, 0, 0))
    d = ImageDraw.Draw(img)
    skin, robe, trim = (150, 186, 160), (36, 44, 84), (178, 142, 52)
    box(d, 0, 0, 8, 8, 8, skin, 1)
    box(d, 16, 16, 8, 12, 4, robe, 2)
    box(d, 40, 16, 4, 12, 4, robe, 3)
    box(d, 0, 16, 4, 12, 4, (28, 30, 48), 4)
    d.rectangle([8, 8, 15, 9], fill=(20, 22, 34, 255))          # topi
    d.rectangle([9, 11, 10, 12], fill=(30, 30, 36, 255))
    d.rectangle([13, 11, 14, 12], fill=(30, 30, 36, 255))
    d.line([(10, 14), (13, 14)], fill=(70, 30, 36, 255))
    d.rectangle([11, 8, 12, 13], fill=(232, 208, 96, 255))      # jimat
    d.line([(11, 9), (12, 12)], fill=(170, 30, 30, 255))
    d.line([(23, 20), (23, 31)], fill=trim + (255,))
    d.rectangle([20, 27, 27, 27], fill=trim + (255,))
    d.rectangle([44, 30, 47, 31], fill=skin + (255,))
    put("entity/zombie/zombie.png", img)

    img = Image.new("RGBA", (64, 32), (0, 0, 0, 0))
    d = ImageDraw.Draw(img)
    bone, glow = (82, 84, 100), (80, 232, 208, 255)
    box(d, 0, 0, 8, 8, 8, bone, 5)
    box(d, 16, 16, 8, 12, 4, bone, 6)
    box(d, 40, 16, 2, 12, 2, bone, 7)
    box(d, 0, 16, 2, 12, 2, bone, 8)
    d.rectangle([9, 11, 10, 12], fill=glow)
    d.rectangle([13, 11, 14, 12], fill=glow)
    d.line([(10, 14), (13, 14)], fill=(20, 20, 28, 255))
    for y in (22, 24, 26):
        d.line([(21, y), (26, y)], fill=(30, 30, 44, 255))
    put("entity/skeleton/skeleton.png", img)

    img = Image.new("RGBA", (64, 32), (0, 0, 0, 0))
    d = ImageDraw.Draw(img)
    jade = (96, 150, 176)
    box(d, 0, 0, 8, 8, 8, jade, 9)
    box(d, 16, 16, 8, 12, 4, jade, 10)
    box(d, 0, 16, 4, 6, 4, (62, 104, 130), 11)
    for x, y in ((9, 10), (13, 10)):
        d.rectangle([x, y, x + 1, y + 1], fill=(255, 214, 96, 255))
    d.line([(10, 14), (11, 13), (12, 13), (13, 14)], fill=(24, 36, 52, 255))
    rnd = random.Random(12)
    for _ in range(26):
        x, y = rnd.randrange(20, 28), rnd.randrange(20, 32)
        d.point((x, y), fill=(190, 232, 236, 255))
    put("entity/creeper/creeper.png", img)

    img = Image.new("RGBA", (64, 32), (0, 0, 0, 0))
    d = ImageDraw.Draw(img)
    shade = (48, 40, 70)
    box(d, 32, 4, 8, 8, 8, shade, 13)
    box(d, 0, 0, 6, 6, 6, shade, 14)
    box(d, 0, 12, 10, 8, 12, (56, 44, 82), 15)
    box(d, 18, 0, 16, 2, 2, (36, 30, 54), 16)
    d.line([(14, 24), (21, 24)], fill=(150, 110, 220, 255))
    d.line([(17, 20), (17, 31)], fill=(150, 110, 220, 255))
    put("entity/spider/spider.png", img)
    eyes = Image.new("RGBA", (64, 32), (0, 0, 0, 0))
    d = ImageDraw.Draw(eyes)
    for x, y in ((41, 14), (45, 14), (42, 16), (44, 16)):
        d.point((x, y), fill=(190, 130, 255, 255))
        d.point((x + 1, y), fill=(190, 130, 255, 255))
    put("entity/spider_eyes.png", eyes)


def items():
    swords = {"wooden": (170, 120, 80), "stone": (130, 140, 150), "golden": (238, 196, 82),
              "iron": (206, 216, 226), "diamond": (120, 226, 224), "netherite": (112, 88, 128)}
    for name, blade in swords.items():
        img = Image.new("RGBA", (16, 16), (0, 0, 0, 0))
        d = ImageDraw.Draw(img)
        dark = tuple(c * 3 // 5 for c in blade) + (255,)
        # jian: bilah lurus ramping, pelindung giok, rumbai merah
        d.line([(5, 10), (14, 1)], fill=blade + (255,))
        d.line([(5, 9), (13, 1)], fill=dark)
        d.line([(6, 10), (14, 2)], fill=dark)
        d.line([(3, 8), (7, 12)], fill=(72, 168, 132, 255), width=1)
        d.line([(4, 11), (2, 13)], fill=(86, 52, 40, 255), width=1)
        d.point((1, 14), fill=(201, 162, 39, 255))
        d.line([(1, 15), (3, 15)], fill=(190, 40, 48, 255))
        put(f"item/{name}_sword.png", img)
    bun = Image.new("RGBA", (16, 16), (0, 0, 0, 0))
    d = ImageDraw.Draw(bun)
    d.ellipse([2, 4, 13, 14], fill=(240, 232, 214, 255), outline=(176, 156, 128, 255))
    for x in (5, 7, 9):
        d.line([(x, 6), (8, 4)], fill=(176, 156, 128, 255))
    put("item/bread.png", bun)
    peach = Image.new("RGBA", (16, 16), (0, 0, 0, 0))
    d = ImageDraw.Draw(peach)
    d.polygon([(8, 2), (13, 6), (13, 11), (8, 14), (3, 11), (3, 6)], fill=(244, 150, 150, 255), outline=(182, 70, 96, 255))
    d.line([(8, 4), (7, 12)], fill=(214, 98, 118, 255))
    d.ellipse([8, 0, 13, 3], fill=(88, 156, 96, 255))
    put("item/apple.png", peach)


def widgets():
    """Bilah barang dan tombol: tata letak mengikuti widgets.png 1.20.1, gambarnya baru."""
    img = Image.new("RGBA", (256, 256), (0, 0, 0, 0))
    d = ImageDraw.Draw(img)
    gold, jade_dark = (201, 162, 39, 255), (12, 20, 24, 235)
    d.rectangle([0, 0, 181, 21], fill=jade_dark, outline=gold)
    for i in range(9):
        d.rectangle([2 + i * 20, 2, 19 + i * 20, 19], fill=(30, 52, 56, 200), outline=(90, 120, 110, 255))
    d.rectangle([0, 22, 23, 45], outline=(244, 214, 122, 255))
    d.rectangle([1, 23, 22, 44], outline=(244, 214, 122, 255))
    for x in (24, 53):
        d.rectangle([x, 23, x + 21, 44], fill=jade_dark, outline=gold)

    def button(y, fill, edge, w=200, x=0):
        d.rectangle([x, y, x + w - 1, y + 19], fill=(8, 12, 16, 255))
        d.rectangle([x + 1, y + 1, x + w - 2, y + 18], fill=fill, outline=edge)
        d.line([(x + 3, y + 3), (x + w - 4, y + 3)], fill=tuple(min(255, c + 18) for c in fill[:3]) + (255,))

    button(46, (42, 48, 52, 255), (74, 82, 86, 255))
    button(66, (28, 70, 72, 255), (142, 118, 52, 255))
    button(86, (44, 108, 104, 255), (244, 214, 122, 255))
    # ikon bahasa (bola) dan gembok
    for y, edge in ((106, (142, 118, 52, 255)), (126, (244, 214, 122, 255))):
        button(y, (28, 70, 72, 255), edge, w=20)
        d.ellipse([4, y + 4, 15, y + 15], outline=(220, 236, 226, 255))
        d.line([(4, y + 10), (15, y + 10)], fill=(220, 236, 226, 255))
        d.line([(10, y + 4), (10, y + 15)], fill=(220, 236, 226, 255))
    for column, locked in ((0, True), (20, False)):
        for row, edge in enumerate(((142, 118, 52, 255), (244, 214, 122, 255), (74, 82, 86, 255))):
            y = 146 + row * 20
            button(y, (28, 70, 72, 255), edge, w=20, x=column)
            d.rectangle([column + 6, y + 9, column + 13, y + 15], fill=(220, 236, 226, 255))
            d.arc([column + 7, y + 3, column + 12, y + 12], 180, 360 if locked else 300, fill=(220, 236, 226, 255))
    put("gui/widgets.png", img)


def names():
    entries = {
        "entity.minecraft.zombie": ("Jiangshi", "Jiangshi"),
        "entity.minecraft.husk": ("Jiangshi Gurun", "Desert Jiangshi"),
        "entity.minecraft.drowned": ("Jiangshi Air", "Drowned Jiangshi"),
        "entity.minecraft.skeleton": ("Arwah Tulang", "Bone Wraith"),
        "entity.minecraft.creeper": ("Roh Ledak", "Bursting Spirit"),
        "entity.minecraft.spider": ("Laba Bayangan", "Shadow Spider"),
        "item.minecraft.iron_sword": ("Jian Besi", "Iron Jian"),
        "item.minecraft.diamond_sword": ("Jian Kristal", "Crystal Jian"),
        "item.minecraft.stone_sword": ("Jian Batu", "Stone Jian"),
        "item.minecraft.wooden_sword": ("Jian Kayu", "Wooden Jian"),
        "item.minecraft.golden_sword": ("Jian Emas", "Golden Jian"),
        "item.minecraft.netherite_sword": ("Jian Baja Hitam", "Black Steel Jian"),
        "item.minecraft.bread": ("Bakpao", "Steamed Bun"),
        "item.minecraft.apple": ("Persik Spirit", "Spirit Peach"),
    }
    (ASSETS / "lang").mkdir(parents=True, exist_ok=True)
    for i, code in enumerate(("id_id", "en_us")):
        (ASSETS / f"lang/{code}.json").write_text(json.dumps({k: v[i] for k, v in entries.items()}, indent=2) + "\n")


if __name__ == "__main__":
    blocks()
    mobs()
    items()
    widgets()
    names()
