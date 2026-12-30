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
