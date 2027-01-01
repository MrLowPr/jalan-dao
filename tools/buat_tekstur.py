#!/usr/bin/env python3
"""Membuat tekstur bos, segel, jimat, dan pusaka. Jalankan dari akar repo: python3 tools/buat_tekstur.py"""
import math
import pathlib
import random

from PIL import Image, ImageDraw

ASSETS = pathlib.Path(__file__).resolve().parent.parent / "src/main/resources/assets/jalandao/textures"
rnd = random.Random(5)


def shade(color, amount):
    return tuple(max(0, min(255, c + amount)) for c in color[:3]) + (255,)


def noisy(color, spread=10):
    return shade(color, rnd.randint(-spread, spread))


def faces(u, v, w, h, d):
    """Tata letak UV kotak Minecraft: nama sisi -> (x, y, lebar, tinggi)."""
    return {
        "top": (u + d, v, w, d), "bottom": (u + d + w, v, w, d),
        "right": (u, v + d, d, h), "front": (u + d, v + d, w, h),
        "left": (u + d + w, v + d, d, h), "back": (u + d + w + d, v + d, w, h),
    }


def box(img, u, v, w, h, d, paint):
    for face, (x0, y0, fw, fh) in faces(u, v, w, h, d).items():
        for x in range(fw):
            for y in range(fh):
                color = paint(face, x, y, fw, fh)
                if color:
                    img.putpixel((x0 + x, y0 + y), color)


def save(img, path):
    out = ASSETS / path
    out.parent.mkdir(parents=True, exist_ok=True)
    img.save(out)
    print(path, img.size)


# ---------- Harimau Giok ----------
def tiger():
    jade, pale, dark, gold = (74, 168, 122), (196, 232, 206), (24, 74, 58), (240, 205, 80)

    def fur(face, x, y, fw, fh):
        if face == "bottom":
            return noisy(pale, 8)
        stripe = (y if face == "top" else x) % 6 in (0, 1) and (face != "top" or (x + y // 6) % 5 != 0)
        if face in ("right", "left", "front", "back") and y > fh - 4:
            return noisy(pale, 8)
        return noisy(dark if stripe else jade, 8)

    img = Image.new("RGBA", (128, 64))
    box(img, 0, 0, 14, 12, 24, fur)
    box(img, 78, 0, 12, 10, 10, fur)
    box(img, 78, 22, 6, 4, 4, lambda f, x, y, fw, fh: noisy(pale, 6))
    box(img, 100, 22, 3, 3, 2, lambda f, x, y, fw, fh: noisy(dark if f != "front" or y == 0 else pale, 6))
    box(img, 0, 38, 5, 12, 5, lambda f, x, y, fw, fh: noisy(pale, 8) if f == "bottom" or (y > 8 and f != "top")
        else noisy(dark if y % 4 == 1 else jade, 8))
    box(img, 24, 38, 3, 3, 14, lambda f, x, y, fw, fh: noisy(dark if (x if f in ("right", "left") else y) % 4 < 2 else jade, 8))
    d = ImageDraw.Draw(img)
    # hidung dan taring di moncong
    d.rectangle([84, 26, 87, 27], fill=(90, 40, 50, 255))
    d.point([(83, 29), (88, 29)], fill=(255, 255, 255, 255))
    # tanda raja di dahi
    for line in ([91, 10, 96, 10], [92, 12, 95, 12], [93, 10, 94, 13]):
        d.rectangle(line, fill=gold + (255,))
    eyes = Image.new("RGBA", (128, 64))
    for target in (img, eyes):
        t = ImageDraw.Draw(target)
        for x in (89, 97):
            t.rectangle([x, 14, x + 1, 15], fill=(255, 224, 60, 255))
    save(img, "entity/jade_tiger.png")
    save(eyes, "entity/jade_tiger_eyes.png")


# ---------- bos berbentuk manusia ----------
def humanoid(name, skin, robe, trim, hair, eye, extra=None):
    img = Image.new("RGBA", (64, 64))

    def head(face, x, y, fw, fh):
        if face == "top" or y < 2 or face == "back" or (face in ("left", "right") and y < 5):
            return noisy(hair, 6)
        return noisy(skin, 5)

    def cloth(face, x, y, fw, fh):
        if face in ("front", "back") and (abs(x - (fw - 1) / 2) < 1 and face == "front"):
            return noisy(trim, 8)
        if 7 <= y <= 8 and face not in ("top", "bottom"):
            return noisy(trim, 8)
        return noisy(robe, 9)

    def arm(face, x, y, fw, fh):
        if face == "bottom" or (y >= 10 and face != "top"):
            return noisy(skin, 5)
        return noisy(trim if y == 8 else robe, 8)

    box(img, 0, 0, 8, 8, 8, head)
    box(img, 16, 16, 8, 12, 4, cloth)
    box(img, 40, 16, 4, 12, 4, arm)
    box(img, 0, 16, 4, 12, 4, lambda f, x, y, fw, fh: noisy(shade(robe, -25), 6))
    box(img, 0, 32, 9, 11, 5, lambda f, x, y, fw, fh: noisy(trim, 8) if (y >= fh - 2 and f not in ("top", "bottom"))
        or (f == "front" and abs(x - 4) < 1) else noisy(robe if x % 3 else shade(robe, -14), 7))
    # tudung atau rambut panjang (lapisan luar kepala)
    box(img, 32, 0, 8, 8, 8, lambda f, x, y, fw, fh: None if f == "bottom" or (f == "front" and y > 1 and 0 < x < 7)
        else noisy(hair, 8))
    eyes = Image.new("RGBA", (64, 64))
    for target in (img, eyes):
        t = ImageDraw.Draw(target)
        t.rectangle([9, 12, 10, 12], fill=eye)
        t.rectangle([13, 12, 14, 12], fill=eye)
    if extra:
        extra(img, ImageDraw.Draw(img))
    save(img, "entity/%s.png" % name)
    save(eyes, "entity/%s_eyes.png" % name)


def remnant():
    def beard(img, d):
        d.rectangle([10, 14, 13, 15], fill=(214, 218, 224, 255))

    humanoid("tomb_remnant", skin=(150, 176, 180), robe=(54, 70, 112), trim=(150, 210, 220),
             hair=(190, 200, 210), eye=(120, 250, 255, 255), extra=beard)


def demon():
    def horns_and_mark(img, d):
        d.line([(12, 9), (12, 11)], fill=(235, 30, 40, 255))
        box(img, 32, 32, 2, 5, 2, lambda f, x, y, fw, fh: noisy((230, 214, 196) if y > 1 else (120, 20, 20), 6))
        d.rectangle([11, 14, 12, 14], fill=(90, 10, 14, 255))

    humanoid("blood_elder", skin=(214, 190, 180), robe=(112, 18, 28), trim=(24, 14, 18),
             hair=(30, 22, 28), eye=(255, 40, 40, 255), extra=horns_and_mark)


# ---------- segel ----------
def seal(name, color):
    for suffix, glow in (("", color), ("_dormant", (92, 92, 100))):
        img = Image.new("RGBA", (16, 16))
        for x in range(16):
            for y in range(16):
                edge = x in (0, 15) or y in (0, 15)
                img.putpixel((x, y), noisy((34, 34, 42) if edge else (62, 62, 72), 7))
        for x in range(16):
            for y in range(16):
                r = math.hypot(x - 7.5, y - 7.5)
                if 4.6 <= r <= 5.8 or (r < 4.6 and (x in (7, 8) or y in (7, 8))) or r < 1.8:
                    img.putpixel((x, y), noisy(glow, 14))
        for x, y in ((2, 2), (13, 2), (2, 13), (13, 13)):
            img.putpixel((x, y), shade(glow, 30))
        save(img, "block/%s%s.png" % (name, suffix))


# ---------- barang ----------
def talisman(name, ink):
    img = Image.new("RGBA", (16, 16))
    d = ImageDraw.Draw(img)
    d.rectangle([4, 1, 11, 14], fill=(232, 204, 116, 255), outline=(150, 112, 44, 255))
    d.line([(6, 3), (9, 3)], fill=ink)
    d.line([(7, 3), (7, 12)], fill=ink)
    d.line([(6, 6), (9, 6), (9, 8), (6, 8), (6, 10), (9, 10)], fill=ink)
    d.point([(9, 12), (6, 12)], fill=ink)
    save(img, "item/%s.png" % name)


def jade_claw():
    img = Image.new("RGBA", (16, 16))
    d = ImageDraw.Draw(img)
    d.line([(1, 14), (5, 10)], fill=(110, 76, 44, 255), width=2)
    d.line([(4, 8), (8, 12)], fill=(228, 190, 70, 255), width=2)
    for pts in ([(5, 9), (8, 4), (13, 1)], [(6, 10), (10, 7), (15, 4)], [(5, 8), (5, 4), (8, 1)]):
        d.line(pts, fill=(80, 200, 140, 255))
        d.point(pts[-1], fill=(220, 255, 232, 255))
    save(img, "item/jade_claw.png")


def soul_sword():
    img = Image.new("RGBA", (16, 16))
    d = ImageDraw.Draw(img)
    d.line([(1, 14), (4, 11)], fill=(40, 48, 90, 255), width=2)
    d.line([(2, 9), (7, 14)], fill=(150, 210, 220, 255), width=2)
    d.line([(5, 10), (14, 1)], fill=(120, 226, 240, 255), width=3)
    d.line([(5, 10), (14, 1)], fill=(236, 255, 255, 255))
    save(img, "item/soul_sword.png")


def blood_pearl():
    img = Image.new("RGBA", (16, 16))
    for x in range(16):
        for y in range(16):
            r = math.hypot(x - 7.5, y - 7.5)
            if r <= 5.8:
                light = max(0, 4 - math.hypot(x - 5.5, y - 5.5))
                img.putpixel((x, y), shade((150, 14, 30), int(light * 34 - max(0, r - 4) * 30)))
    img.putpixel((5, 5), (255, 214, 214, 255))
    save(img, "item/blood_pearl.png")


# ---------- 20 NPC ----------
def gold_coin():
    """Koin emas bulat dengan lubang persegi."""
    img = Image.new("RGBA", (16, 16), (0, 0, 0, 0))
    d = ImageDraw.Draw(img)
    d.ellipse((1, 1, 14, 14), fill=(232, 188, 52, 255), outline=(132, 92, 18, 255))
    d.ellipse((3, 3, 12, 12), outline=(255, 226, 120, 255))
    d.rectangle((6, 6, 9, 9), fill=(0, 0, 0, 0), outline=(132, 92, 18, 255))
    save(img, "item/gold_coin.png")


def npc(name, robe, trim, hair, skin=(226, 186, 152), eye=(40, 30, 30), pattern="sash", beard=None, veil=None,
        mark=None, female=False, straw=(206, 172, 92), metal=(236, 196, 80)):
    img = Image.new("RGBA", (64, 96))

    def head(face, x, y, fw, fh):
        side = face in ("left", "right") and (y < (6 if female else 4))
        if face == "top" or y < 2 or face == "back" or side:
            return noisy(hair, 6)
        return noisy(skin, 4)

    def cloth(face, x, y, fw, fh):
        if face not in ("top", "bottom"):
            if pattern == "cross" and face == "front" and abs(x - y // 2 - 1) < 1:
                return noisy(trim, 6)
            if pattern == "stripe" and face in ("front", "back") and x in (1, fw - 2):
                return noisy(trim, 6)
            if pattern == "vest" and face == "front" and 2 <= x <= fw - 3:
                return noisy(shade(trim, 30), 6)
            if pattern == "patch" and face == "front" and ((x < 3 and 3 < y < 6) or (x > 4 and 9 < y < 12)):
                return noisy(trim, 6)
            if 8 <= y <= 9:
                return noisy(trim, 6)
        return noisy(robe, 8)

    def arm(face, x, y, fw, fh):
        if face == "bottom" or (y >= 10 and face != "top"):
            return noisy(skin, 4)
        return noisy(trim if y in (8, 9) else robe, 8)

    box(img, 0, 0, 8, 8, 8, head)
    box(img, 16, 16, 8, 12, 4, cloth)
    box(img, 40, 16, 4, 12, 4, arm)
    box(img, 0, 16, 4, 12, 4, lambda f, x, y, fw, fh: noisy((52, 40, 34), 6) if y >= 10 or f == "bottom"
        else noisy(shade(robe, -30), 6))
    box(img, 0, 32, 9, 11, 5, lambda f, x, y, fw, fh: noisy(trim, 6) if (y >= fh - 2 and f not in ("top", "bottom"))
        or (f == "front" and abs(x - 4) < 1) else noisy(robe if x % 3 else shade(robe, -14), 6))
    # rambut di lapisan luar kepala
    box(img, 32, 0, 8, 8, 8, lambda f, x, y, fw, fh: None if f == "bottom" or (f == "front" and (y > 1 and 0 < x < 7))
        or (f == "front" and y > 3) else noisy(hair, 8))
    # aksesori
    box(img, 0, 62, 12, 1, 12, lambda f, x, y, fw, fh: noisy(straw if (x + y) % 3 else shade(straw, -30), 6))
    box(img, 0, 76, 6, 3, 6, lambda f, x, y, fw, fh: noisy(trim if y == fh - 1 and f not in ("top", "bottom") else straw, 6))
    box(img, 0, 48, 4, 3, 4, lambda f, x, y, fw, fh: noisy(metal if y == fh - 1 and f not in ("top", "bottom") else hair, 6))
    box(img, 28, 32, 8, 2, 8, lambda f, x, y, fw, fh: None if f in ("top", "bottom") else
        noisy(metal, 10) if (y == 1 or x % 3 == 0) else None)
    box(img, 16, 48, 8, 10, 1, lambda f, x, y, fw, fh: noisy(hair, 9))
    box(img, 34, 48, 8, 8, 4, lambda f, x, y, fw, fh: noisy((96, 62, 36) if x % 4 else (140, 100, 60), 8))
    box(img, 58, 42, 1, 18, 2, lambda f, x, y, fw, fh: noisy(metal, 8) if y in (5, 6) else
        noisy((70, 40, 30), 6) if y < 5 else noisy((196, 208, 220), 8))
    box(img, 50, 62, 2, 5, 2, lambda f, x, y, fw, fh: noisy((226, 210, 190) if y > 1 else (110, 16, 18), 5))

    d = ImageDraw.Draw(img)
    d.rectangle([9, 12, 10, 12], fill=(250, 250, 250, 255))
    d.rectangle([13, 12, 14, 12], fill=(250, 250, 250, 255))
    d.point([(10, 12), (13, 12)], fill=eye + (255,))
    d.rectangle([9, 11, 10, 11], fill=hair + (255,))
    d.rectangle([13, 11, 14, 11], fill=hair + (255,))
    d.rectangle([11, 14, 12, 14], fill=((176, 80, 84) if female else (150, 96, 80)) + (255,))
    if beard:
        d.rectangle([10, 14, 13, 15], fill=beard + (255,))
        d.rectangle([11, 14, 12, 14], fill=(130, 80, 70, 255))
    if veil:
        d.rectangle([8, 13, 15, 15], fill=veil + (255,))
    if mark:
        d.line([(11, 9), (12, 10)], fill=mark + (255,))
    save(img, "entity/npc/%s.png" % name)


def npcs():
    black, brown, grey, white = (30, 24, 26), (84, 54, 34), (150, 150, 156), (232, 234, 240)
    npc("petani", (150, 118, 78), (96, 74, 46), black, skin=(204, 156, 112), pattern="patch")
    npc("pemburu", (92, 84, 52), (60, 40, 26), brown, skin=(196, 148, 108), pattern="vest", beard=brown)
    npc("murid_luar", (168, 176, 184), (86, 100, 116), black)
    npc("murid_dalam", (70, 120, 176), (232, 236, 244), black, pattern="cross")
    npc("pemetik_herba", (96, 150, 82), (222, 208, 150), brown, female=True, pattern="vest")
    npc("pengembara", (128, 108, 92), (60, 52, 48), black, pattern="cross", beard=(70, 56, 50))
    npc("bandit", (74, 58, 50), (150, 40, 34), black, skin=(188, 138, 100), pattern="patch", veil=(120, 34, 30))
    npc("tabib", (228, 224, 206), (70, 134, 96), grey, pattern="cross", beard=grey)
    npc("pedagang", (150, 72, 140), (226, 178, 70), brown, pattern="vest", beard=brown)
    npc("pendekar", (232, 236, 244), (48, 92, 150), black, pattern="stripe")
    npc("iblis", (62, 30, 74), (196, 40, 60), (70, 18, 24), skin=(206, 190, 196), eye=(220, 30, 40),
        pattern="cross", mark=(220, 30, 40))
    npc("penjaga", (140, 44, 40), (206, 164, 70), black, pattern="stripe", metal=(190, 196, 208))
    npc("tetua", (40, 90, 96), (220, 190, 100), white, pattern="cross", beard=white)
    npc("pandai_artefak", (100, 72, 56), (220, 120, 40), (120, 40, 20), skin=(198, 146, 110), pattern="vest",
        beard=(120, 40, 20))
    npc("peri_teratai", (244, 176, 204), (250, 240, 244), (56, 36, 46), skin=(244, 214, 196), female=True,
        mark=(230, 60, 130))
    npc("pembunuh", (26, 26, 34), (80, 84, 100), black, pattern="stripe", veil=(20, 20, 28), eye=(120, 90, 200))
    npc("ketua_sekte", (236, 196, 72), (150, 30, 30), grey, pattern="cross", beard=grey, mark=(190, 30, 30))
    npc("pertapa", (170, 160, 130), (110, 130, 90), white, beard=white, pattern="patch", straw=(150, 156, 96))
    npc("raja_iblis", (40, 8, 14), (214, 30, 40), white, skin=(214, 204, 214), eye=(255, 30, 30),
        pattern="stripe", mark=(255, 40, 40), metal=(200, 40, 60))
    npc("leluhur", (246, 246, 252), (232, 200, 90), white, eye=(60, 190, 230), pattern="cross", beard=white,
        mark=(240, 200, 60))
    npc("orakel", (52, 44, 110), (190, 230, 255), (214, 220, 244), eye=(120, 240, 255), female=True,
        pattern="cross", mark=(150, 240, 255))
    npc("pedagang_gerobak", (120, 96, 66), (196, 168, 120), (52, 40, 30), straw=(200, 170, 100))


if __name__ == "__main__":
    tiger()
    remnant()
    demon()
    seal("seal_tiger", (90, 220, 130))
    seal("seal_remnant", (90, 190, 240))
    seal("seal_demon", (230, 60, 60))
    talisman("talisman_tiger", (40, 130, 70, 255))
    talisman("talisman_remnant", (40, 80, 170, 255))
    talisman("talisman_demon", (170, 24, 24, 255))
    jade_claw()
    soul_sword()
    blood_pearl()
    gold_coin()
    npcs()
