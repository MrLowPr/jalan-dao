#!/usr/bin/env python3
"""Membuat gambar antarmuka orisinal (digambar lewat kode) untuk menu dan layar memuat."""
import math
import pathlib
import random

from PIL import Image, ImageDraw

ROOT = pathlib.Path(__file__).resolve().parent.parent / "src/main/resources/assets"
W, H = 640, 360


def gradient(top, bottom):
    img = Image.new("RGB", (W, H))
    d = ImageDraw.Draw(img)
    for y in range(H):
        t = y / (H - 1)
        d.line([(0, y), (W, y)], fill=tuple(int(a + (b - a) * t) for a, b in zip(top, bottom)))
    return img


def ridge(d, rnd, base, rough, color):
    points = [(0, H)]
    y = base
    for x in range(0, W + 16, 16):
        y = max(base - rough * 3, min(base + rough * 2, y + rnd.randint(-rough, rough)))
        points.append((x, y))
    points.append((W, H))
    d.polygon(points, fill=color)


def pagoda(d, x, y, s, color):
    for i in range(3):
        w = (26 - i * 6) * s
        top = y - i * 14 * s
        d.rectangle([x - w * 0.55, top - 10 * s, x + w * 0.55, top], fill=color)
        d.polygon([(x - w, top - 9 * s), (x - w * 0.6, top - 14 * s), (x + w * 0.6, top - 14 * s), (x + w, top - 9 * s)], fill=color)
    d.line([(x, y - 42 * s), (x, y - 52 * s)], fill=color, width=max(1, int(2 * s)))


def island(d, rnd, x, y, r, rock, grass):
    under = [(x - r, y)]
    for i in range(1, 8):
        t = i / 8
        depth = math.sin(t * math.pi) * r * 0.9 + rnd.randint(-4, 4)
        under.append((x - r + 2 * r * t, y + depth))
    under.append((x + r, y))
    d.polygon(under, fill=rock)
    d.ellipse([x - r, y - r * 0.18, x + r, y + r * 0.18], fill=grass)


def scenery(top, bottom, seed, islands):
    rnd = random.Random(seed)
    img = gradient(top, bottom)
    d = ImageDraw.Draw(img)
    for _ in range(140):
        d.point((rnd.randrange(W), rnd.randrange(H // 2)), fill=(225, 232, 240))
    d.ellipse([486, 36, 556, 106], fill=(236, 226, 190))
    ridge(d, rnd, 250, 14, (44, 78, 92))
    ridge(d, rnd, 290, 12, (28, 56, 66))
    for x, y, r in islands:
        island(d, rnd, x, y, r, (26, 40, 48), (64, 120, 96))
        pagoda(d, x, y - 2, r / 60, (14, 24, 30))
    ridge(d, rnd, 334, 9, (12, 30, 36))
    return img


def taiji():
    s = 512
    img = Image.new("RGBA", (s, s), (0, 0, 0, 0))
    d = ImageDraw.Draw(img)
    light, dark = (238, 228, 196, 255), (22, 46, 54, 255)
    d.ellipse([0, 0, s - 1, s - 1], fill=light)
    d.pieslice([0, 0, s - 1, s - 1], 90, 270, fill=dark)
    d.ellipse([s / 4, 0, s * 3 / 4, s / 2], fill=dark)
    d.ellipse([s / 4, s / 2, s * 3 / 4, s], fill=light)
    d.ellipse([s * 7 / 16, s * 3 / 16, s * 9 / 16, s * 5 / 16], fill=light)
    d.ellipse([s * 7 / 16, s * 11 / 16, s * 9 / 16, s * 13 / 16], fill=dark)
    d.ellipse([2, 2, s - 3, s - 3], outline=(201, 162, 39, 255), width=10)
    return img.resize((128, 128), Image.LANCZOS)


def stone():
    """Latar menu pengaturan: batu giok gelap, pengganti tekstur tanah bawaan."""
    rnd = random.Random(5)
    img = Image.new("RGB", (16, 16))
    for x in range(16):
        for y in range(16):
            v = rnd.randint(-7, 7)
            img.putpixel((x, y), (44 + v, 70 + v, 72 + v))
    return img


def main():
    gui = ROOT / "jalandao/textures/gui"
    gui.mkdir(parents=True, exist_ok=True)
    scenery((20, 28, 62), (116, 150, 160), 11, [(104, 196, 62), (548, 214, 48), (452, 158, 24)]).save(gui / "menu_bg.png")
    scenery((8, 14, 34), (40, 76, 92), 29, [(80, 150, 36), (570, 172, 40)]).save(gui / "loading_bg.png")
    taiji().save(gui / "taiji.png")
    vanilla = ROOT / "minecraft/textures/gui"
    vanilla.mkdir(parents=True, exist_ok=True)
    stone().save(vanilla / "options_background.png")
    # layar Buat Dunia memakai latar terpisah
    stone().save(vanilla / "light_dirt_background.png")


if __name__ == "__main__":
    main()
